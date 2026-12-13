# M32 archive staging review

Base eeb93c8541a807292ac58302a610743a405f7521. Implementation ad5ca9b45d373489084d90355daae06265cade31.

## Local evidence

- `python3 -B scripts/staging/test_stage.py -v` passed 10/10. Simulated API, public download and upload boundaries cover a lost response after partial upload, retry and repeat, conflicting POST, predecessor drift, original and existing asset mismatches, wrong public and local bytes, moved draft, input binding and incomplete verify-only mode.
- `python3 -B scripts/test_delivery.py` passed 10/10 with synthetic reconstruction fixtures.
- actionlint 1.7.7, bash -n on run blocks, dispatch-only trigger assertion, actual dispatch input validation in check mode, local size and SHA-256 comparison of all three prepared assets, and git diff --check passed.
- No live runner, upload, public replay of staged files, device test or promotion. Runner permissions, public CDN propagation and SDK availability remain unverified. A conflict, incomplete upload or stale public read fails closed. Inspect inventory before a separately authorized retry. No cleanup or overwrite is automatic. Concurrency coordinates cooperating workflows only. GitHub has no transactional multi-asset upload or lock against external changes.

## Registration proposal requiring separate approval

[GitHub manual dispatch requirements](https://docs.github.com/en/actions/how-tos/manage-workflow-runs/manually-run-a-workflow) require the workflow on the default branch. At inspection, main (1b20db50ba7a709e494fb3b53e5b663d196d33e2) has a push-triggered build capable of stable publication. Do not merge this branch into main or the draft.

1. Obtain independent review and explicit owner approval for registration and build safeguards. First disable the main push build under separate authorization and verify it is disabled. Block concurrent pushes. If this is unavailable, stop. Avoid relying solely on a skip marker. Require a reviewed explicit stable publication gate before re-enabling that workflow.
2. Apply only stage-archive.yml under .github/workflows and scripts/staging from the approved revision to main. Verify exact file hashes, registration, unchanged draft and no unintended runs. Keep historical repair workflows untouched. Do not move the default branch or draft.
3. Only after separate dispatch approval use main with the three exact inputs in approval.json (tag, source, predecessor). Recheck live inventory and exclusive staging access first. The trusted workflow checks out the pinned candidate separately, so its unchanged delivery.py and release-policy.json still require the exact live draft head. A moved draft stops staging. Future candidates require a reviewed approval file update.
4. Inspect IDs and public reconstruction results before considering any separate promotion. This workflow cannot promote through its defined steps. The native contents write permission is repository-wide, so protect workflow edits and dispatch access.
