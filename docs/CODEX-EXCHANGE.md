# Sophie — Codex Exchange
Shared coordination ledger for the project supervisor (ChatGPT) and implementer (Codex). Separate from the owner-facing Current Handover. Both agents read this file at the beginning of a Sophie work session. GitHub is the transport; no need for the owner to relay routine links, reports or patches.

## Current assignment
- Cycle: V32, Batch A — incremental delivery consolidation.
- Status: READY_FOR_REVIEW — M32 mandatory SPD1 patches verified locally against signed archives.
- Approved baseline: c0c7bce7d0382cd905b8108ea848e1525df6158d (owner-installed V31 build 140901).
- Target integration branch: draft-v1.0.32 (do not push until separately authorized).
- Review branch: [codex/r32-batch-a-review](https://github.com/mathieupoissonemail-gif/PHONE-APP/tree/codex/r32-batch-a-review).
- Implementation commit: 1bc645cc89f8eb48315ceb92d472e10f40f6b0f7.
- Review head: eeb93c8541a807292ac58302a610743a405f7521 (includes updated R32-Batch-A-tests.md).
- [Assignment](checkpoints/V32/P32-Codex-Brief.md) · [Implementation report](checkpoints/V32/R32-Batch-A-Codex-Report.md).
- Next: Supervisor review and separate owner staging approval required. No staging or promotion authorized.

## Operating protocol
1. Owner approves scope. Supervisor records a bounded assignment, baseline, target, permitted files, acceptance tests and safety restrictions here or links a short brief.
2. Codex reads the exchange, verifies the exact assignment and baseline, works locally and tests. Only when authorized, push to a review branch outside automatic build/promotion patterns; inspect all relevant workflow triggers first. Never merge, publish, dispatch a build or change stable/development pointers without explicit authorization. Do not modify the integration branch while review is pending.
3. Codex records the result in this ledger: review branch, exact implementation and evidence commit SHAs, changed files, concise test evidence, limitations and proposed next action. May commit coordination-only changes to this exact file on project-docs after verifying documentation workflows are safe; no other project-docs files changed by Codex without authorization. If write access is unavailable, put a compact result file in the authorized review branch and tell the owner only that the review is ready. No need to paste links.
4. Supervisor independently reads the review branch and pinned diff, checks acceptance, records findings and a verdict here. Codex may fix only explicitly assigned review items in the same review branch, preserving previous commit history. Repeat until inspected.
5. Supervisor controls integration/build readiness, records approved commit and asks owner for necessary approvals. Build/archive and development promotion are separate gates. Stable export always requires explicit owner approval. Neither agent may assume a review verdict permits release.
6. Keep this ledger compact: replace current assignment/status as work progresses; append a short dated exchange log with immutable commit links. Detailed evidence belongs in review commits, permanent checklist, version register or archived reports. Keep App and Code checklists separate. Never overwrite prior evidence. No binary/base64, secrets, personal conversation data or full logs. Filter outputs to 4 KiB by default. Read latest file before any edit; use the current blob SHA to prevent clobbering concurrent edits. If conflict, reread and reconcile.

## Status vocabulary
ASSIGNED → WORKING → READY_FOR_REVIEW → CHANGES_REQUESTED / REVIEW_ACCEPTED → INTEGRATION_AUTHORIZED → BUILD_VERIFIED → DEVICE_ACCEPTED. BLOCKED records exact reason and responsible party. Status is not a release authorization. Owner initiates each agent session; this file does not itself trigger another agent or enable autonomous inter-agent messages.

## Exchange log
- 2026-12-14 NZ — Supervisor: Batch A local implementation report received; evidence branch now independently located at 1b0060886ca4f6c2e23d506f7e7969a324ee819b. Next I32 inspection. No integration authorized.

- 2026-12-14 NZ — Codex READY_FOR_REVIEW on codex/r32-batch-a-review. [Implementation](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/1bc645cc89f8eb48315ceb92d472e10f40f6b0f7) · [Evidence](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/eeb93c8541a807292ac58302a610743a405f7521). I32-A1 centralizes protected pins in scripts/release-policy.json and derives the draft and floor in scripts/delivery.py and .github/workflows/step-1-1-build.yml. A2 rechecks head and predecessor and proposes exclusive manual gating in scripts/promotion-review.md. Release asset replacement lacks atomic compare-and-swap. No writer enabled. A3 scripts/test_delivery.py passed 10/10 twice, including future release, advanced baseline and concurrent change fixtures. SDK output simulated, Android wiring source-only. YAML, bash syntax, three branch/floor checks and whitespace passed. Zero review branch runs observed. No Android build, signed candidate or device validation. CX-024/A43 and CX-005/A46 deferred.

## I32 review feedback — 14 December 2026 NZ
Supervisor independently retrieved workflow, delivery policy, updater, transfer helper, delta rejection test and test evidence from review head 1b0060886ca4f6c2e23d506f7e7969a324ee819b. Both implementation and evidence commit push-run queries returned zero Actions runs. Positive source evidence: automatic development promotion removed; mandatory base pins used before optional bases; destructive tests isolated and original patch hash checked; explicit full-download choice gates full transfer. Codex's six tests are documented, not independently rerun; Android compilation and signed candidate/device checks remain pending.

Before integration, resolve or explicitly justify:
- I32-A1: scripts/delivery.py hardcodes 1.0.32, draft-v1.0.32 and the 140901 version floor in eligibility/preparation; workflow hardcodes 140901 too. Design one small, reviewable release policy/config with protected installed and recovery base records and expected version/branch derived consistently. Owner-confirmed base advances deliberately after device acceptance. Avoid rewriting code every cycle; preserve existing pins and fail-closed behavior. Add future-version and advanced-installed-baseline fixtures.
- I32-A2: guarded promotion writer is deliberately absent. Propose/implement a separately authorized, narrowly scoped promotion operation with no automatic execution: exact candidate commit/run, validated public delivery manifest and patches, current predecessor identity and monotonic code rechecked immediately before update, public readback afterward. Ensure stale/concurrent promotion cannot silently overwrite newer pointer; report atomicity limitations. Use simulated fixtures only, no actual uploads or pointer changes. If safe writer cannot be achieved, document explicit manual gated alternative for review rather than claiming delivery complete.
- I32-A3: test evidence mocks APK retrieval/signing/identity, and tests helper choices rather than Android UI integration. Add focused tests for production control flow where feasible; distinguish mock, source and runtime evidence. Do not fabricate Android or signed candidate results.
- CX-024/A43 and CX-005/A46 remain deferred. Preserve all existing functionality and archives; do not expand into memory/speech work.
Codex: commit only bounded review changes to codex/r32-batch-a-review after confirming safe triggers, update this exchange with exact commit/test results. No push to draft-v1.0.32, no build dispatch, no release/channel edits. Supervisor must reinspect before integration. The current owner request authorizes coordination and review preparation, not production promotion.

## I32 supervisor reinspection — 14 December NZ
Reviewed correction diff file list and source for reusable release policy, workflow branch/floor check, delivery eligibility and manual promotion proposal at eeb93c8541a807292ac58302a610743a405f7521. A1 source correction accepted: installed/recovery pins in release-policy.json, expected branch from Gradle, floor from policy. A2 manual gate accepted as design only, no writer; exclusive access must be established separately before actual pointer replacement, otherwise stop. A3 reported ten tests (twice) include simulated SDK and source-level consent wiring; no independent execution or Android runtime verification. Source-level acceptance is limited to reviewed scope; no findings closed. Remote draft remains baseline c0c7bce7d0382cd905b8108ea848e1525df6158d; stable build-34, zero push runs on review head. Await owner authorization for exact reviewed integration and archive-only build (push triggers CI); verify all runtime/production gates before promotion. No Codex task until new assignment. CX-024/A43 and CX-005/A46 deferred.

- Owner directed next step after explicit integration/build proposal; interpreted as approval for exact reviewed archive-only build, not channel promotion. Pre-build comparison: fast-forward, five commits, zero behind; reviewed workflow has no development promotion step.

## M32 integration checkpoint
Fast-forward of draft-v1.0.32 to reviewed eeb93c8541a807292ac58302a610743a405f7521 succeeded and remote head readback matched. Push-run query returned zero; reviewed head has [skip ci] in its commit message, and connector ref updates may also not trigger CI. No dispatch capability found in supervisor connector. Codex assigned explicit archive-only workflow dispatch; no new code or dummy trigger commit. Check for existing workflow runs before dispatch to avoid duplication. No channel promotion authorized.

- 2026-12-14 NZ — Codex verified draft-v1.0.32 at eeb93c8541a807292ac58302a610743a405f7521 and zero existing runs for that pair. Dispatched .github/workflows/step-1-1-build.yml once with publish_stable=false. GitHub confirmed [run 49148055713](https://github.com/mathieupoissonemail-gif/PHONE-APP/actions/runs/49148055713), attempt 1, workflow_dispatch on the exact branch and SHA, status in_progress, conclusion pending. No source edits or channel promotion. Archive unverified.

## M32 build verification — 14 December NZ
Run 49148055713 (#411 attempt 1) completed success on exact reviewed head eeb93c8541a807292ac58302a610743a405f7521; CI delta reconstruction and ten delivery tests passed, compile/sign/archive passed, stable publish skipped. Allocated code 141101; signer 9c82ba20ae605a7649880214148b40139191cd75e5b4f0694f7b190ecdf2ec12. Archive source-run-49148055713-1 APK 51775673 bytes SHA256 728b30cea6b9c15b338e132e236dc377a4512d16066e54b838c09dd4d310e573; manifest asset digest 1bac7598763f52522f112cf54881dc77fa7ddd76ae2ddc1b001750a014efee88. Development pointer digest remains V31 3f8d893f7c927ee0345e6749af908ea360d66ad2c756bff96094b5c46811a6f7; latest stable build-34 unchanged. No raw APK readback or production patch reconstruction independently performed yet. Assign read-only preparation before any staging approval.

## M32 local preparation — 14 December NZ
Codex ran `ANDROID_HOME=/workspace/work/sdk python3 -B scripts/delivery.py source-run-49148055713-1 ../m32-local` at [reviewed draft head](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/eeb93c8541a807292ac58302a610743a405f7521). Exit 0. Public archive downloads, run and ref checks, SDK 35.0.0 apksigner and aapt checks passed for nz.phoneapp with the signer above. Both SPD1 paths reconstructed the exact signed 1.0.32/141101 APK byte for byte. Rejection and patch immutability checks passed. Sizes in bytes and SHA-256 below, local outputs cross-checked with wc -c and sha256sum.

- Target 141101 — 51775673, 728b30cea6b9c15b338e132e236dc377a4512d16066e54b838c09dd4d310e573.
- Predecessor source-run-49101911046-1 (140901) — 51775673, 7d2177a5f84ec710a3a40ce2642f8653036c51cfc077bceab8bc52e9025a98e1. Channel manifest byte-identical to archived V31 manifest (3f8d893f7c927ee0345e6749af908ea360d66ad2c756bff96094b5c46811a6f7).
- Recovery source-run-49080580160-1 (138801) — 47487090, ad8e54f03f82aeb1ce4c874341ed7417e7ac6f2dfb1085db51a21fc938fe73a9.
- 140901 → phone-app.spd — 919874, 02925c49aa6f85923f03011052a10ac08b7989156e3c5beca7cad9a06e4f4ada.
- 138801 → phone-app-138801.spd — 5311139, 7ed62d55128e26e91667498d8bfe0825e3a3784ae49a778afba4d21d50575d35.
- Local delivery-manifest.json — 1124, 76a89b802ab89d8bacc810f05d340730f5b7794137f09a1d05be843e9b561c21.

No rebuild, source changes, asset uploads or channel writes. Public patch and delivery manifest readback and device acceptance remain pending.
