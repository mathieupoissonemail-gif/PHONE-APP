"""Add only reviewed assets to an existing signed prerelease."""
import hashlib
import http.client
import json
import os
from pathlib import Path
import re
import subprocess
import sys

REPO = "mathieupoissonemail-gif/PHONE-APP"
PLAN = json.loads(Path(__file__).with_name("approval.json").read_text())
MANIFEST = "delivery-manifest.json"


def require(condition, message):
    if not condition:
        raise ValueError(message)


def check(env):
    require((env["TAG"], env["SOURCE"], env["PREDECESSOR"]) ==
            (PLAN["tag"], PLAN["source"], PLAN["predecessor"]), "Dispatch differs from approval")
    require(re.fullmatch(r"source-run-\d+-\d+", PLAN["tag"]) and
            re.fullmatch("[0-9a-f]{40}", PLAN["source"]), "Invalid approval")
    names = set(PLAN["outputs"]) - {MANIFEST, "phone-app.spd"}
    require(len(PLAN["outputs"]) == 3 and len(names) == 1 and
            re.fullmatch(r"phone-app-\d+\.spd", names.pop()), "Unexpected output names")


def api(path):
    return json.loads(subprocess.check_output(
        ["gh", "api", "-H", "Cache-Control: no-cache", f"repos/{REPO}/{path}"]))


def public(tag, name, limit):
    return subprocess.check_output(["curl", "--proto", "=https", "-fsSL", "--max-time", "120",
                                    "--max-filesize", str(limit),
                                    f"https://github.com/{REPO}/releases/download/{tag}/{name}"])


def upload(name, data):
    # Fixed host and release ID. Never follow redirects or replace assets.
    conn = http.client.HTTPSConnection("uploads.github.com", timeout=120)
    try:
        conn.request("POST", f"/repos/{REPO}/releases/{PLAN['release']}/assets?name={name}",
                     data, {"Authorization": "Bearer " + os.environ["GH_TOKEN"],
                            "User-Agent": "Sophie-archive", "Content-Type": "application/octet-stream"})
        response = conn.getresponse()
        require(response.status == 201, f"Upload stopped: HTTP {response.status}")
        require(json.load(response)["name"] == name, "Unexpected upload receipt")
    finally:
        conn.close()


def inventory():
    tag = PLAN["tag"]
    require(api("branches/main")["commit"]["sha"] == os.environ["GITHUB_SHA"], "Staging policy moved")
    release = api("releases/tags/" + tag)
    require(release["id"] == PLAN["release"] and release["tag_name"] == tag and
            release["prerelease"] and not release["draft"], "Wrong archive")
    assets = {a["name"]: a for a in release["assets"]}
    require(len(assets) == len(release["assets"]) and
            set(assets) <= set(PLAN["originals"]) | set(PLAN["outputs"]), "Unexpected assets")
    for name, (asset_id, digest) in PLAN["originals"].items():
        a = assets[name]
        require(a["id"] == asset_id and a["digest"] == "sha256:" + digest, "Original changed")
    present = {}
    for name, (size, digest) in PLAN["outputs"].items():
        if name in assets:
            a = assets[name]
            require(a["size"] == size and a["digest"] == "sha256:" + digest and
                    hashlib.sha256(public(tag, name, size)).hexdigest() == digest,
                    "Existing asset mismatch: " + name)
            present[name] = a["id"]
    require(api("git/ref/tags/" + tag)["object"]["sha"] == PLAN["source"] and
            api("branches/" + PLAN["draft"])["commit"]["sha"] == PLAN["source"], "Source moved")
    channel = api("releases/tags/development-channel")
    pointers = [a["digest"] for a in channel["assets"] if a["name"] == "build-manifest.json"]
    require(pointers == ["sha256:" + PLAN["predecessor"]] and
            hashlib.sha256(public("development-channel", "build-manifest.json", 16384)).hexdigest()
            == PLAN["predecessor"], "Predecessor changed")
    return present


def stage(folder, verify_only):
    files = {}
    for name, (size, digest) in PLAN["outputs"].items():
        data = (folder/name).read_bytes()
        require(len(data) == size and hashlib.sha256(data).hexdigest() == digest,
                "Unapproved bytes: " + name)
        files[name] = data
    present = inventory()
    if not verify_only:
        for name in sorted(files, key=lambda n: n == MANIFEST):
            if name not in present:
                upload(name, files[name])
                previous = present
                present = inventory()
                require(previous.items() <= present.items() and name in present, "Inventory changed")
    require(present.keys() == files.keys(), "Incomplete archive")
    for name, asset_id in present.items():
        print(name, asset_id, *PLAN["outputs"][name])


if __name__ == "__main__":
    check(os.environ)
    mode, = sys.argv[1:]
    require(mode in ("check", "upload", "verify"), "Unknown mode")
    if mode != "check":
        stage(Path(os.environ["RUNNER_TEMP"]) / "prepared", mode == "verify")
