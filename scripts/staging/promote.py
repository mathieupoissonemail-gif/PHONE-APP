"""Single-attempt development promotion from the reviewed candidate checkout."""
import hashlib
import http.client
import json
import os
from pathlib import Path
import subprocess
import sys
import time

sys.path.insert(0, str(Path(__file__).resolve().parent))
import stage as s

DEV = s.PLAN["development"]
CHANNEL = "development-channel"
NAME = "build-manifest.json"
SIZE, DIGEST = s.PLAN["outputs"][s.MANIFEST]
BACKUP = f"previous-{DEV['previous_asset']}.json"


def asset_bytes(asset_id):
    return subprocess.check_output(["gh", "api", "-H", "Accept: application/octet-stream",
                                    "-H", "Cache-Control: no-cache",
                                    f"repos/{s.REPO}/releases/assets/{asset_id}"])


def pointer(asset_id, digest):
    release = s.api("releases/tags/" + CHANNEL)
    s.require(release["id"] == DEV["release"] and release["tag_name"] == CHANNEL
              and release["prerelease"] and not release["draft"], "Wrong development release")
    assets = release["assets"]
    current, = [a for a in assets if a["name"] == NAME]
    s.require(current["id"] == asset_id and current["digest"] == "sha256:" + digest,
              "Development asset changed")
    if asset_id == DEV["previous_asset"]:
        s.require(all(a["name"] != BACKUP for a in assets), "Backup conflict")
    else:
        backup, = [a for a in assets if a["name"] == BACKUP]
        s.require(backup["id"] == DEV["previous_asset"] and
                  backup["digest"] == "sha256:" + s.PLAN["predecessor"], "Backup changed")
    data = asset_bytes(asset_id)
    s.require(hashlib.sha256(data).hexdigest() == digest and
              s.public(CHANNEL, NAME + "?verify=" + str(time.time_ns()), 16384) == data,
              "API/public pointer mismatch")
    return data


def write_once(method, path, body, expected):
    # No redirects, retries or delete. Both requests are scoped to the pinned development IDs.
    host = "api.github.com" if method == "PATCH" else "uploads.github.com"
    conn = http.client.HTTPSConnection(host, timeout=30)
    try:
        conn.request(method, f"/repos/{s.REPO}/releases/{path}", body,
                     {"Authorization": "Bearer " + os.environ["GH_TOKEN"],
                      "User-Agent": "Sophie-development", "Content-Type": "application/json"})
        response = conn.getresponse()
        s.require(response.status == expected, f"Stop and inspect development: HTTP {response.status}")
        return json.load(response)
    finally:
        conn.close()


def preflight(delivery, data):
    s.require(len(data) == SIZE and hashlib.sha256(data).hexdigest() == DIGEST,
              "Replay differs from approval")
    for workflow in (448947935, 452196904):
        path = f"actions/workflows/{workflow}"
        s.require(s.api(path)["state"] == "disabled_manually", "Competing writer enabled")
        for status in ("queued", "in_progress", "waiting", "pending", "requested"):
            s.require(s.api(path + "/runs?status=" + status)["total_count"] == 0,
                      "Competing run")
    present = s.inventory()
    s.require(present.keys() == s.PLAN["outputs"].keys() and
              present[s.MANIFEST] == DEV["delivery_asset"] and
              asset_bytes(DEV["delivery_asset"]) == data, "Unapproved staged inventory")
    candidate = json.loads(data)
    tag = s.PLAN["tag"]
    s.require(candidate["tag"] == tag and candidate["commit"] == s.PLAN["source"],
              "Candidate identity changed")
    _, _, run_id, attempt = tag.split("-")
    run = s.api(f"actions/runs/{run_id}/attempts/{attempt}")
    head = s.api("branches/" + s.PLAN["draft"])["commit"]["sha"]
    old_id = DEV["previous_asset"]
    old = pointer(old_id, s.PLAN["predecessor"])
    delivery.eligible(candidate, json.loads(old), run, head)
    return old


def promote(delivery, data):
    s.require(os.environ["EXCLUSIVE"] == "true" and os.environ["GITHUB_RUN_ATTEMPT"] == "1"
              and os.environ["DIGEST"] == DIGEST, "Fresh exclusive authorization required")
    old = preflight(delivery, data)
    old_id = DEV["previous_asset"]
    saved = write_once("PATCH", f"assets/{old_id}", json.dumps({"name": BACKUP}).encode(), 200)
    s.require(saved["id"] == old_id and saved["name"] == BACKUP and
              saved["digest"] == "sha256:" + s.PLAN["predecessor"], "Inspect backup")
    new = write_once("POST", f"{DEV['release']}/assets?name={NAME}", data, 201)
    s.require(new["name"] == NAME and pointer(new["id"], DIGEST) == data and
              asset_bytes(old_id) == old, "Inspect replacement and backup")
    print("Verified development", new["id"], DIGEST, "backup", old_id)


if __name__ == "__main__":
    sys.path.append(str(Path.cwd() / "scripts"))
    import delivery
    promote(delivery, (Path(os.environ["RUNNER_TEMP"]) / "public" / s.MANIFEST).read_bytes())
