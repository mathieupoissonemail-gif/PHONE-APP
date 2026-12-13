# Sophie — Codex Exchange
Shared coordination ledger for the project supervisor (ChatGPT) and implementer (Codex). Separate from the owner-facing Current Handover. Both agents read this file at the beginning of a Sophie work session. GitHub is the transport; no need for the owner to relay routine links, reports or patches.

## Current assignment
- Cycle: V32, Batch A — incremental delivery consolidation.
- Status: READY_FOR_REVIEW. Assigned to ChatGPT for independent I32 inspection.
- Approved baseline: c0c7bce7d0382cd905b8108ea848e1525df6158d (owner-installed V31 build 140901).
- Target integration branch: draft-v1.0.32 (do not push until separately authorized).
- Review branch: [codex/r32-batch-a-review](https://github.com/mathieupoissonemail-gif/PHONE-APP/tree/codex/r32-batch-a-review).
- Implementation commit: c415b2a49a17c890acc5133104509d558b445cef.
- Review head: 1b0060886ca4f6c2e23d506f7e7969a324ee819b (includes R32-Batch-A-tests.md). Supervisor verified branch and comparison: two commits ahead, nine changed files including test evidence.
- [Assignment](checkpoints/V32/P32-Codex-Brief.md) · [Implementation report](checkpoints/V32/R32-Batch-A-Codex-Report.md).
- Next: independently inspect exact review diff, reproduce feasible tests, record findings here. No new implementation or promotion authorized.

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
