import hashlib
import json
from pathlib import Path
import random
import subprocess
import tempfile
import unittest
from unittest.mock import patch

import delivery as d


class Delivery(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        self.tag = "source-run-50000000000-1"
        self.data = {}
        seed = random.Random(32).randbytes(131072)
        self.target = seed[:8192] + b"changed" + seed[8192:]
        h = hashlib.sha256(seed).hexdigest()
        pins = [(t, c, v, h) for t, c, v, _ in d.REQUIRED]
        for t, c, v, digest in pins + [(self.tag, 141001, "1.0.32",
                                       hashlib.sha256(self.target).hexdigest())]:
            self.data[d.PUBLIC+t+"/build-manifest.json"] = dict(
                schema=1, status="signed", asset="phone-app.apk", packageId="nz.phoneapp",
                signingCertificateSha256=d.CERT, versionName=v, versionCode=c, tag=t,
                sha256=digest, size=len(self.target if t == self.tag else seed),
                ref="refs/heads/draft-v"+v, commit="a"*40)
        self.old = d.PUBLIC+"development-channel/build-manifest.json"
        self.data[self.old] = self.data[d.PUBLIC+pins[0][0]+"/build-manifest.json"].copy()
        self.run = dict(id=50000000000, run_attempt=1, run_number=410, status="completed",
                        conclusion="success", path=".github/workflows/step-1-1-build.yml",
                        head_sha="a"*40, head_branch="draft-v1.0.32")
        self.data[d.API+"actions/runs/50000000000/attempts/1"] = self.run
        self.data[d.API+"branches/draft-v1.0.32"] = dict(commit=dict(sha="a"*40))

        def fetch(url, limit):
            obj = self.data[url]
            return obj if isinstance(obj, bytes) else json.dumps(obj).encode()

        def apk(m, folder):
            file = folder/m["tag"]
            file.write_bytes(self.target if m["tag"] == self.tag else seed)
            return file

        for mock in (patch.object(d, "REQUIRED", pins), patch.object(d, "fetch", fetch),
                     patch.object(d, "apk", apk)):
            mock.start()
            self.addCleanup(mock.stop)

    def prepare(self):
        d.prepare(self.tag, [], self.root)

    def test_direct_pins_without_recent_listing_and_public_replay(self):
        self.prepare()
        m = json.loads((self.root/"delivery-manifest.json").read_bytes())
        self.assertEqual((m["schema"], m["delta"]["baseVersionCode"],
                          m["deltas"][0]["baseVersionCode"]), (1, 140901, 138801))
        for asset in self.root.iterdir():
            self.data[d.PUBLIC+self.tag+"/"+asset.name] = asset.read_bytes()
        other = self.root/"replay"
        other.mkdir()
        d.prepare(self.tag, [], other, True)
        self.data[d.PUBLIC+self.tag+"/delivery-manifest.json"] = b"{}"
        with self.assertRaisesRegex(ValueError, "Public manifest"):
            d.prepare(self.tag, [], other, True)

    def test_missing_predecessor(self):
        del self.data[self.old]
        with self.assertRaises(KeyError):
            self.prepare()

    def test_missing_recovery(self):
        del self.data[d.PUBLIC+d.REQUIRED[1][0]+"/build-manifest.json"]
        with self.assertRaises(KeyError):
            self.prepare()
        self.assertFalse((self.root/"delivery-manifest.json").exists())

    def test_wrong_identity(self):
        m = self.data[d.PUBLIC+d.REQUIRED[1][0]+"/build-manifest.json"]
        for field, bad in (("signingCertificateSha256", "b"*64), ("sha256", "c"*64),
                           ("versionName", "1.0.29"), ("versionCode", 138802)):
            with self.subTest(field=field), patch.dict(m, {field: bad}), self.assertRaises(ValueError):
                self.prepare()

    def test_older_rerun(self):
        m = self.data[d.PUBLIC+self.tag+"/build-manifest.json"]
        m.update(tag="source-run-50000000000-2", versionCode=140802)
        self.run.update(run_number=408, run_attempt=2)
        with self.assertRaises(ValueError):
            d.eligible(m, self.data[self.old], self.run, "a"*40)

    def test_transfer_choices(self):
        subprocess.check_call(["java", "-m", "jdk.compiler/com.sun.tools.javac.Main", "-d",
                               self.root, "app/src/main/java/nz/phoneapp/UpdateTransfer.java",
                               "scripts/UpdateTransferTest.java"])
        subprocess.check_call(["java", "-ea", "-cp", self.root, "nz.phoneapp.UpdateTransferTest"])


if __name__ == "__main__":
    unittest.main()
