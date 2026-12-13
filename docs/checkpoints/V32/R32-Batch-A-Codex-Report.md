**R32 Batch A implemented locally and ready for independent inspection.**

No push, remote PR, build dispatch, release upload, channel change or device installation occurred. Stable `build-34` and `project-docs` remain untouched.

### Reviewable commit

| Item | Value |
|---|---|
| Branch | `draft-v1.0.32` |
| Baseline | `c0c7bce7d0382cd905b8108ea848e1525df6158d` |
| Local commit | `c415b2a49a17c890acc5133104509d558b445cef` |
| Changes | 8 files, 360 insertions, 122 deletions |
| Working tree | Clean |

Inspect the complete diff with:

```bash
cd /workspace/work/app
git show c415b2a
```

### Implementation

| Findings | Changes |
|---|---|
| CX-001, CX-003 | Pinned mandatory 140901 and 138801 archives, hashes, versions and signer. Required SPD1 reconstruction precedes optional coverage. |
| CX-002, CX-007 | Removed silent full-download fallback. Added failure reasons, retry, cancel, explicit full-download consent with size and local transfer accounting. |
| CX-004, CX-006 / A44 | Added predecessor, build-code, run, branch and identity verification. Removed automatic development promotion. |
| CX-005 / A46 | Preserved historical workflows pending replacement acceptance. |
| CX-024 / A43 | Deferred dependency digest changes pending independent verification. |
| CX-032 | Added deterministic delivery and consent tests. Isolated destructive patch tests from original assets. |

Changes are confined to the build workflow, Gradle version, development updater and delivery/testing scripts.

### Verification

**All six local tests passed.**

```bash
python3 -B scripts/test_delivery.py
git diff HEAD^ HEAD --check
```

Workflow YAML parsing and shell syntax checks also passed. Both mandatory archive manifests were retrieved publicly and matched their configured pins. The development manifest reported build 140901.

### Promotion proposal

1. Independently inspect the local commit.
2. After separate authorization, build and archive the signed candidate without advertising it.
3. Prepare mandatory patches using `scripts/delivery.py`.
4. Stage approved assets and revalidate their public bytes using `--public`, without rebuilding.
5. Authorize a separate, guarded pointer update after successful verification.
6. Retire historical repair workflows only after replacement acceptance.

**Remaining limitations:** Android compilation, actual signed APK reconstruction, production candidate verification and device acceptance remain unperformed. The promotion writer is intentionally absent pending independent review. The new consent behavior becomes available once R32 is installed.

Batch A stops here. All unrelated application functionality was left unchanged.
