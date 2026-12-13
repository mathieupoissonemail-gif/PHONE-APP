"""Read-only development archive preparation and public revalidation. Run from repo root."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile

REPO = "mathieupoissonemail-gif/PHONE-APP"
API = "https://api.github.com/repos/" + REPO + "/"
PUBLIC = "https://github.com/" + REPO + "/releases/download/"
LIMIT = 209715200
TAG = r"source-run-([1-9][0-9]*)-([1-9][0-9]?)"


def require(ok, reason):
    if not ok:
        raise ValueError(reason)


VERSION = r"1\.0\.[0-9]{1,6}(?:\.[0-9]{1,6})?"


def version_key(name):
    require(re.fullmatch(VERSION, name), "Unsupported version")
    parts = tuple(map(int, name.split(".")))
    return parts + (0,) * (4 - len(parts))


def policy(config, gradle):
    # Android versionName is the sole source for the expected draft branch.
    version, = re.findall(r'^\s*versionName\s*=\s*"([^"]+)"\s*$', gradle, re.M)
    signer = config["signer"]
    require(re.fullmatch("[a-f0-9]{64}", signer), "Invalid signer")
    bases = []
    for role in ("installed", "recovery"):
        b = config[role]
        require(re.fullmatch(TAG, b["tag"]) and type(b["code"]) is int and
                0 < b["code"] < 2100000000 and re.fullmatch("[a-f0-9]{64}", b["sha256"]),
                "Invalid protected base")
        bases.append((b["tag"], b["code"], b["version"], b["sha256"]))
    current, recovery = bases
    require(current[0] != recovery[0] and current[1] > recovery[1] and current[3] != recovery[3]
            and version_key(version) >= version_key(current[2]) >= version_key(recovery[2]),
            "Inconsistent protected bases")
    return version, signer, tuple(bases)


EXPECTED, CERT, REQUIRED = policy(json.loads(Path(__file__).with_name("release-policy.json").read_text()),
                                  Path("app/build.gradle.kts").read_text())


def branch():
    return "draft-v" + EXPECTED


def fetch(url, limit):
    data = subprocess.check_output(["curl", "-fsSL", "--proto", "=https", "--max-time",
                                    "300", "--max-filesize", str(limit), url])
    require(0 < len(data) <= limit, "Invalid download length")
    return data


def manifest(tag):
    require(tag == "development-channel" or re.fullmatch(TAG, tag), "Bad tag")
    m = json.loads(fetch(PUBLIC + tag + "/build-manifest.json", 16384))
    require(m["schema"] == 1 and m["status"] == "signed" and
            m["asset"] == "phone-app.apk" and m["packageId"] == "nz.phoneapp" and
            m["signingCertificateSha256"] == CERT and re.fullmatch(TAG, m["tag"]) and
            (tag == "development-channel" or m["tag"] == tag) and
            re.fullmatch("[a-f0-9]{64}", m["sha256"]) and
            re.fullmatch("[a-f0-9]{40}", m["commit"]) and
            re.fullmatch(VERSION, m["versionName"]) and
            m["ref"] == "refs/heads/draft-v" + m["versionName"] and
            type(m["size"]) is int and 0 < m["size"] <= LIMIT and
            type(m["versionCode"]) is int and 0 < m["versionCode"] < 2100000000,
            "Invalid archive identity")
    return m


def eligible(m, old, run, head):
    rid, attempt = map(int, re.fullmatch(TAG, m["tag"]).groups())
    require(old["versionCode"] >= REQUIRED[0][1], "Channel below installed floor")
    if old["versionCode"] == REQUIRED[0][1]:
        require((old["tag"], old["versionCode"], old["versionName"], old["sha256"])
                == REQUIRED[0], "Installed predecessor mismatch")
    require(m["versionName"] == EXPECTED and m["ref"] == "refs/heads/" + branch() and
            version_key(REQUIRED[0][2]) <= version_key(old["versionName"]) <= version_key(EXPECTED) and
            m["versionCode"] > old["versionCode"] and
            run["id"] == rid and run["run_attempt"] == attempt and
            m["versionCode"] == 100000 + 100 * run["run_number"] + attempt and
            run["status"] == "completed" and run["conclusion"] == "success" and
            run["path"] == ".github/workflows/step-1-1-build.yml" and
            run["head_sha"] == head == m["commit"] and
            "refs/heads/" + run["head_branch"] == m["ref"], "Ineligible run or predecessor")


def apk(m, folder):
    file = folder / (m["tag"] + ".apk")
    data = fetch(PUBLIC + m["tag"] + "/phone-app.apk", m["size"])
    require(len(data) == m["size"] and hashlib.sha256(data).hexdigest() == m["sha256"],
            "APK hash or length mismatch")
    file.write_bytes(data)
    sdk = Path(os.environ["ANDROID_HOME"]) / "build-tools/35.0.0"
    certs = subprocess.check_output([sdk/"apksigner", "verify", "--print-certs", file], text=True)
    require(re.findall(r"^Signer #\d+ certificate SHA-256 digest: (\S+)", certs, re.M) == [CERT],
            "Wrong APK signer")
    info = subprocess.check_output([sdk/"aapt", "dump", "badging", file], text=True)
    require(info.startswith("package: name='nz.phoneapp' versionCode='%d' versionName='%s'"
                            % (m["versionCode"], m["versionName"])), "Wrong embedded identity")
    return file


def patch(base, target, output, classes, public_url):
    if public_url:
        output.write_bytes(fetch(public_url + output.name, target.stat().st_size - 1))
    else:
        subprocess.check_call(["python3", "scripts/create-apk-delta.py", base, target, output])
    require(0 < output.stat().st_size < target.stat().st_size, "Unusable patch")
    subprocess.check_call(["java", "-cp", classes, "nz.phoneapp.ApkDeltaTest",
                           base, target, output, classes/"result.apk"])
    return dict(asset=output.name, format="SPD1", size=output.stat().st_size,
                sha256=hashlib.sha256(output.read_bytes()).hexdigest())


def prepare(tag, recent, folder, public=False):
    m = manifest(tag)
    old = manifest("development-channel")
    archived = manifest(old["tag"])
    require(all(old[k] == v for k, v in archived.items() if k not in ("delta", "deltas")),
            "Predecessor differs from archive")
    rid, attempt = re.fullmatch(TAG, tag).groups()
    run = json.loads(fetch(API + f"actions/runs/{rid}/attempts/{attempt}", 65536))
    head = json.loads(fetch(API + "branches/" + branch(), 65536))
    eligible(m, old, run, head["commit"]["sha"])
    url = PUBLIC + tag + "/" if public else None
    require(len(recent) <= 6, "Too many optional bases")
    with tempfile.TemporaryDirectory() as tmp:
        classes = Path(tmp)
        subprocess.check_call(["java", "-m", "jdk.compiler/com.sun.tools.javac.Main", "-d",
                               classes, "app/src/main/java/nz/phoneapp/ApkDelta.java",
                               "scripts/ApkDeltaTest.java"])
        target = apk(m, classes)
        patches = []
        seen = set()
        optional = [(t, None, None, None) for t in recent]
        for base_tag, code, version, digest in [*REQUIRED, *optional]:
            b = manifest(base_tag)
            number = b["versionCode"]
            if code is not None:
                require((number, b["versionName"], b["sha256"]) == (code, version, digest),
                        "Protected base mismatch")
            require(number < m["versionCode"] and number not in seen, "Invalid base code")
            seen.add(number)
            name = "phone-app.spd" if not patches else f"phone-app-{number}.spd"
            d = patch(apk(b, classes), target, folder/name, classes, url)
            patches.append(dict(d, baseVersionCode=number, baseSha256=b["sha256"]))
    m.update(delta=patches[0], deltas=patches[1:])
    data = json.dumps(m, sort_keys=True, indent=2).encode() + b"\n"
    require(len(data) <= 16384, "Manifest exceeds V31 limit")
    if public:
        require(fetch(url + "delivery-manifest.json", 16384) == data, "Public manifest mismatch")
    final_head = json.loads(fetch(API + "branches/" + branch(), 65536))
    current = manifest("development-channel")
    require(current == old, "Channel changed during verification")
    eligible(m, current, run, final_head["commit"]["sha"])
    (folder/"delivery-manifest.json").write_bytes(data)
    print("Predecessor", old["tag"], "manifest SHA256", hashlib.sha256(data).hexdigest())


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("tag")
    parser.add_argument("output", type=Path)
    parser.add_argument("--recent", action="append", default=[])
    parser.add_argument("--public", action="store_true", help="Verify already staged assets")
    args = parser.parse_args()
    require(re.fullmatch(TAG, args.tag), "Expected archived candidate tag")
    args.output.mkdir()
    prepare(args.tag, args.recent, args.output, args.public)
