"""Offline tests for promotion boundaries. No release requests."""
import hashlib
import json
import os
import unittest
from unittest.mock import Mock, patch

import promote as p


def digest(data):
    return hashlib.sha256(data).hexdigest()


class Promotion(unittest.TestCase):
    def setUp(self):
        self.old = b'{"versionCode":140901}'
        self.data = json.dumps(dict(versionCode=141101, tag=p.s.PLAN["tag"],
                                    commit=p.s.PLAN["source"])).encode()
        self.assets = {p.DEV["previous_asset"]: self.old, p.DEV["delivery_asset"]: self.data}
        self.current = dict(name=p.NAME, id=p.DEV["previous_asset"], digest="sha256:"+digest(self.old))
        self.channel = dict(tag_name=p.CHANNEL, id=p.DEV["release"], draft=False,
                            prerelease=True, assets=[self.current])
        self.present = dict.fromkeys(p.s.PLAN["outputs"], 1)
        self.present[p.s.MANIFEST] = p.DEV["delivery_asset"]
        self.delivery = Mock()
        self.calls = []
        self.disabled = True
        self.busy = False
        self.public = self.old
        self.timeout = False
        self.stale = False
        for m in (patch.dict(os.environ, EXCLUSIVE="true", GITHUB_RUN_ATTEMPT="1",
                             DIGEST=digest(self.data)),
                  patch.dict(p.s.PLAN, predecessor=digest(self.old)),
                  patch.object(p, "SIZE", len(self.data)), patch.object(p, "DIGEST", digest(self.data)),
                  patch.object(p.s, "inventory", return_value=self.present),
                  patch.object(p.s, "api", self.api), patch.object(p, "asset_bytes", self.assets.get),
                  patch.object(p.s, "public", lambda *_: self.public),
                  patch.object(p, "write_once", self.write)):
            m.start()
            self.addCleanup(m.stop)

    def api(self, path):
        if path.startswith("actions/workflows/"):
            return dict(state="disabled_manually" if self.disabled else "active",
                        total_count=int(self.busy))
        if path.startswith("branches/"):
            return dict(commit=dict(sha=p.s.PLAN["source"]))
        if path.startswith("actions/runs/"):
            return {"status": "completed"}
        self.assertEqual(path, "releases/tags/development-channel")
        return self.channel

    def write(self, method, path, data, status):
        self.delivery.eligible.assert_called_once()
        self.calls.append(method)
        if method == "PATCH":
            self.assertEqual(path, f"assets/{p.DEV['previous_asset']}")
            self.current.update(json.loads(data))
            return self.current
        self.assertEqual(path, f"{p.DEV['release']}/assets?name=build-manifest.json")
        if self.timeout:
            raise TimeoutError()
        new = dict(name=p.NAME, id=99, digest="sha256:"+digest(data))
        self.channel["assets"].append(new)
        self.assets[99] = data
        if not self.stale:
            self.public = data
        return new

    def reject(self):
        with self.assertRaises(ValueError):
            p.promote(self.delivery, self.data)
        self.assertFalse(self.calls)

    def test_success(self):
        p.promote(self.delivery, self.data)
        self.assertEqual(self.calls, ["PATCH", "POST"])
        self.assertEqual(self.current["name"], p.BACKUP)
        self.assertEqual(self.assets[99], self.data)

    def test_no_confirmation_or_rerun(self):
        for env in (dict(EXCLUSIVE="false"), dict(GITHUB_RUN_ATTEMPT="2"), dict(DIGEST="other")):
            with patch.dict(os.environ, env):
                self.reject()

    def test_enabled_or_busy_writer(self):
        self.disabled = False
        self.reject()
        self.disabled = self.busy = True
        self.reject()

    def test_wrong_release_or_asset(self):
        for obj in (self.channel, self.current):
            with patch.dict(obj, id=0):
                self.reject()
        self.present[p.s.MANIFEST] = 0
        self.reject()

    def test_changed_predecessor(self):
        self.public = b"other"
        self.reject()

    def test_changed_candidate_bytes(self):
        self.assets[p.DEV["delivery_asset"]] = b"other"
        self.reject()

    def test_ineligible_run(self):
        self.delivery.eligible.side_effect = ValueError("older code")
        self.reject()

    def test_lost_response_stops(self):
        self.timeout = True
        with self.assertRaises(TimeoutError):
            p.promote(self.delivery, self.data)
        self.assertEqual(self.calls, ["PATCH", "POST"])
        self.assertEqual(self.current["name"], p.BACKUP)

    def test_stale_readback_stops(self):
        self.stale = True
        with self.assertRaises(ValueError):
            p.promote(self.delivery, self.data)
        self.assertEqual(self.calls, ["PATCH", "POST"])


if __name__ == "__main__":
    unittest.main()
