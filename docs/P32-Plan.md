# P32 — consolidation planning checkpoint
14 December 2026 NZ. Planning started; scope not yet approved.

## Baseline and roles
Owner-confirmed installed Android 1.0.31, build 140901. Verified draft-v1.0.31 equals source commit c0c7bce7d0382cd905b8108ea848e1525df6158d. Created dedicated draft-v1.0.32 from that commit. Preserve signed V30/138801 and V31/140901 archives; stable release unchanged by this planning operation.
Owner approved the proposed division of responsibilities: primary assistant plans, coordinates and independently inspects; Codex implements approved batches; owner accepts scope and device results; stable export requires explicit approval.

## Proposed first implementation batch — reliable incremental updates
CX-001–007, CX-024 and relevant CX-032 regression coverage; reconcile original A IDs in Code Checklist rather than duplicating tasks. Preserve installed build 140901 as mandatory patch base and approved recovery baseline; generate and verify required patches before advertising candidate. Fail closed on missing mandatory coverage, version/branch/identity mismatch or unavailable predecessor. Isolate destructive tests from published assets. Verify public patch reconstruction and manifest; support safe revalidation without rebuilding. Require explicit consent for any full APK fallback; provide retry/cancel and meaningful transfer diagnostics. Pin external dependency digests where evidence supports a safe change; defer uncertain dependency changes for approval. Consolidate active delivery workflows without deleting historical evidence. No automatic stable promotion.

Acceptance: demonstrate required coverage despite newer builds; no silent full download; old updater compatibility; patch byte/hash and signing continuity; corruption rejection without modifying distributable assets; fail-closed pointer; unchanged working app data and features. Test on archived fixtures first; actual device acceptance follows authorized build. Codex must return diff, test evidence, open issues and regression risks for independent review.

## Later proposed batches (not authorized)
Memory and privacy CX-011,016,017,020–023; speech continuity CX-009,010,018,019; recognition CX-012–015; startup/resources CX-025–030; safe consolidation CX-008,031. Retain all original App and Code findings and defer encrypted backup unless explicitly approved. Scope and sequencing subject to owner decision.

## Gate
P is open. Do not implement, run new APK builds or publish until owner approves scope and P checkpoint is recorded. Existing automatic CI may run on implementation pushes; inspect its trigger behavior before coding. Preserve separate App and Code snapshots at P completion. Follow permanent handbook and lean-session rules.

## Live reconciliation — 14 December NZ
Both draft-v1.0.31 and draft-v1.0.32 verified identical at c0c7bce7d0382cd905b8108ea848e1525df6158d (0 ahead/behind; no changed files). The existing V32 branch is reused, not recreated. Live latest stable tag build-34. Development-channel manifest asset SHA256 3f8d893f7c927ee0345e6749af908ea360d66ad2c756bff96094b5c46811a6f7 equals archive source-run-49101911046-1 manifest metadata; signed APK digest 7d2177a5f84ec710a3a40ce2642f8653036c51cfc077bceab8bc52e9025a98e1, 51,775,673 bytes. This is metadata reconciliation, not fresh device testing. P remains open awaiting first-batch scope approval. No source modifications or new build.

## P32 handoff checkpoint — Batch A
Owner replied “Move to next task” after presentation of the first-batch proposal; interpreted as go-ahead to prepare this bounded Codex assignment. Owner dispatch of the brief initiates local implementation only. No remote integration, APK build or stable export approved. Separate snapshots verified byte-identical: [App](checkpoints/V32/P32-Checklist-App.md) (blob c4ec3d28650291e25211b23f19609d26d89190de), [Code](checkpoints/V32/P32-Checklist-Code.md) (blob 62999c7788026e996bad5bfe2f1cf63f74038fd1). The [Codex brief](checkpoints/V32/P32-Codex-Brief.md) is committed at 88c900b0c461ffdd1ef0dcc2b448f4c8650d2bfb. Automatic draft-push build and development promotion verified in canonical workflow lines 182–183; local-only implementation required until independent review and explicit integration authorization. Earlier pending planning text is historical. Permanent named stage tag not created; use exact Git commit checkpoint. No app source changes.
