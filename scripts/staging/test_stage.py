"""Offline staging tests. All network boundaries are replaced."""
import hashlib
import os
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

import stage as s

post_asset = s.upload


def digest(data):
    return hashlib.sha256(data).hexdigest()


class StageTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.files = {name: name.encode() for name in s.PLAN["outputs"]}
        for name, data in self.files.items():
            (self.root/name).write_bytes(data)
        self.channel = b"previous"
        self.head = s.PLAN["source"]
        self.originals = [{"name": n, "id": i, "digest": "sha256:" + h}
                          for n, (i, h) in s.PLAN["originals"].items()]
        self.remote = {}
        self.writes = []
        outputs = {n: (len(b), digest(b)) for n, b in self.files.items()}
        for mock in (patch.dict(s.PLAN, outputs=outputs, predecessor=digest(self.channel)),
                     patch.dict(os.environ, GITHUB_SHA="policy"),
                     patch.object(s, "api", self.api), patch.object(s, "public", self.public),
                     patch.object(s, "upload", self.upload)):
            mock.start()
            self.addCleanup(mock.stop)

    def api(self, path):
        if path == "branches/main":
            return {"commit": {"sha": "policy"}}
        if path == "branches/" + s.PLAN["draft"]:
            return {"commit": {"sha": self.head}}
        if path == "git/ref/tags/" + s.PLAN["tag"]:
            return {"object": {"sha": s.PLAN["source"]}}
        if path == "releases/tags/development-channel":
            return {"assets": [dict(name="build-manifest.json", digest="sha256:"+digest(self.channel))]}
        self.assertEqual(path, "releases/tags/" + s.PLAN["tag"])
        assets = [dict(id=i, name=n, size=len(b), digest="sha256:"+digest(b))
                  for i, (n, b) in enumerate(self.remote.items(), 1)]
        return dict(id=s.PLAN["release"], tag_name=s.PLAN["tag"], draft=False,
                    prerelease=True, assets=self.originals + assets)

    def public(self, tag, name, limit):
        return self.channel if tag == "development-channel" else self.remote[name]

    def upload(self, name, data):
        self.assertNotIn(name, self.remote)
        self.assertEqual(data, self.files[name])
        self.writes.append(name)
        self.remote[name] = data

    def test_partial_upload_and_retry(self):
        def interrupted(name, data):
            self.upload(name, data)
            raise TimeoutError()
        with patch.object(s, "upload", interrupted), self.assertRaises(TimeoutError):
            s.stage(self.root, False)
        self.assertEqual(len(self.remote), 1)
        s.stage(self.root, False)
        s.stage(self.root, False)
        s.stage(self.root, True)
        self.assertEqual(len(self.writes), 3)
        self.assertEqual(self.writes[-1], s.MANIFEST)

    def test_changed_predecessor(self):
        def race(name, data):
            self.upload(name, data)
            self.channel = b"new"
        with patch.object(s, "upload", race), self.assertRaisesRegex(ValueError, "Predecessor"):
            s.stage(self.root, False)
        self.assertEqual(len(self.writes), 1)
        self.assertNotIn(s.MANIFEST, self.remote)

    def reject(self):
        with self.assertRaises(ValueError):
            s.stage(self.root, False)
        self.assertFalse(self.writes)

    def test_bad_existing_manifest(self):
        self.remote[s.MANIFEST] = b"other"
        self.reject()

    def test_bad_public_bytes(self):
        self.remote["phone-app.spd"] = self.files["phone-app.spd"]
        with patch.object(s, "public", return_value=b"corrupt"):
            self.reject()

    def test_wrong_local_manifest(self):
        (self.root/s.MANIFEST).write_bytes(b"wrong")
        self.reject()

    def test_changed_original(self):
        self.originals[0]["id"] += 1
        self.reject()

    def test_moved_draft(self):
        self.head = "other"
        self.reject()

    def test_no_writes_in_verify(self):
        with self.assertRaisesRegex(ValueError, "Incomplete"):
            s.stage(self.root, True)
        self.assertFalse(self.writes)

    def test_upload_transport_stops_on_conflict(self):
        with patch.dict(os.environ, GH_TOKEN="fixture"), patch.object(
                s.http.client, "HTTPSConnection") as connection:
            client = connection.return_value
            response = client.getresponse.return_value
            response.status = 422
            with self.assertRaisesRegex(ValueError, "HTTP 422"):
                post_asset("phone-app.spd", b"bytes")
            connection.assert_called_once_with("uploads.github.com", timeout=120)
            self.assertEqual(client.request.call_count, 1)
            self.assertEqual(client.request.call_args.args[:3], (
                "POST", f"/repos/{s.REPO}/releases/{s.PLAN['release']}/assets?name=phone-app.spd",
                b"bytes"))
            client.close.assert_called_once()

    def test_dispatch_identity(self):
        env = dict(TAG=s.PLAN["tag"], SOURCE=self.head, PREDECESSOR=digest(self.channel))
        s.check(env)
        for key in env:
            with self.assertRaises(ValueError):
                s.check({**env, key: "wrong"})


if __name__ == "__main__":
    unittest.main()
