import hashlib
import json
from pathlib import Path
import random
import subprocess
import tempfile
import unittest
from unittest.mock import patch

import delivery as d

verify_apk = d.apk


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
        pins = [("source-run-409-1", 140901, "1.0.31", h),
                ("source-run-388-1", 138801, "1.0.30", h)]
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

        for mock in (patch.object(d, "EXPECTED", "1.0.32"),
                     patch.object(d, "REQUIRED", pins), patch.object(d, "fetch", fetch),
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

    def test_future_release_and_advanced_floor(self):
        config = dict(signer=d.CERT,
                      installed=dict(tag=self.tag, code=141001, version="1.0.32", sha256="b"*64),
                      recovery=dict(tag="source-run-409-1", code=140901,
                                    version="1.0.31", sha256="c"*64))
        version, _, pins = d.policy(config, 'versionName = "1.0.33"')
        with patch.object(d, "EXPECTED", version), patch.object(d, "REQUIRED", pins):
            self.assertEqual(d.branch(), "draft-v1.0.33")
            m = dict(self.data[d.PUBLIC+self.tag+"/build-manifest.json"],
                     versionName=version, versionCode=141101, ref="refs/heads/"+d.branch(),
                     tag="source-run-501-1")
            run = dict(self.run, id=501, run_number=411, head_branch=d.branch())
            with self.assertRaisesRegex(ValueError, "floor"):
                d.eligible(m, self.data[self.old], run, "a"*40)
            old = dict(self.data[d.PUBLIC+self.tag+"/build-manifest.json"], sha256="b"*64)
            d.eligible(m, old, run, "a"*40)
            with self.assertRaises(ValueError):
                d.eligible(m, old, run, "e"*40)
        with self.assertRaises(KeyError):
            d.policy(dict(signer=d.CERT, installed=config["installed"]), 'versionName = "1.0.33"')

    def test_production_apk_checks_with_simulated_sdk(self):
        m = self.data[d.PUBLIC+self.tag+"/build-manifest.json"]
        cert = "Signer #1 certificate SHA-256 digest: " + d.CERT
        info = "package: name='nz.phoneapp' versionCode='141001' versionName='1.0.32'"
        with patch.dict(d.os.environ, ANDROID_HOME=str(self.root)), patch.object(
                d, "fetch", return_value=self.target), patch.object(subprocess, "check_output") as sdk:
            with self.assertRaisesRegex(ValueError, "hash"):
                verify_apk(dict(m, sha256="d"*64), self.root)
            sdk.assert_not_called()
            for bad in ([cert.replace(d.CERT, "e"*64)], [cert, info.replace("141001", "141002")],
                        [cert, info.replace("1.0.32", "1.0.33")], [cert, info.replace("nz.", "xx.")]):
                sdk.side_effect = bad
                with self.assertRaises(ValueError):
                    verify_apk(m, self.root)
            sdk.side_effect = [cert, info]
            self.assertEqual(verify_apk(m, self.root).read_bytes(), self.target)

    def test_channel_change_during_preparation(self):
        original = d.manifest
        def read(tag):
            m = original(tag)
            if tag == "development-channel" and (self.root/"phone-app.spd").exists():
                m["versionCode"] += 1
            return m
        with patch.object(d, "manifest", read), self.assertRaisesRegex(ValueError, "Channel changed"):
            self.prepare()
        self.assertFalse((self.root/"delivery-manifest.json").exists())

    def test_android_consent_wiring_source_only(self):
        src = Path("app/src/main/java/nz/phoneapp/DevelopmentUpdates.java").read_text()
        self.assertEqual(src.count("UpdateTransfer.Choice.FULL"), 1)
        self.assertIn('setNeutralButton("Download full APK", (d,w)->choose(m,transfer,UpdateTransfer.Choice.FULL))', src)
        self.assertIn('m.optLong("size") + " bytes', src)
        self.assertIn("if (transfer.choose(choice)) download(m,transfer)", src)
        self.assertIn("if (!transfer.full() && !tryDelta(m,file,transfer))", src)
        self.assertLess(src.index("transfer.full()&&attempt<4"), src.index('+"/phone-app.apk"'))

    def test_transfer_choices(self):
        subprocess.check_call(["java", "-m", "jdk.compiler/com.sun.tools.javac.Main", "-d",
                               self.root, "app/src/main/java/nz/phoneapp/UpdateTransfer.java",
                               "scripts/UpdateTransferTest.java"])
        subprocess.check_call(["java", "-ea", "-cp", self.root, "nz.phoneapp.UpdateTransferTest"])


if __name__ == "__main__":
    unittest.main()
