# Codex R32 — Batch A: permanent incremental delivery
14 December 2026 NZ. Owner-directed continuation of P32; first batch only. No remote changes until independent inspection.

## Baseline
Repository: mathieupoissonemail-gif/PHONE-APP. Target branch: draft-v1.0.32. Verified base c0c7bce7d0382cd905b8108ea848e1525df6158d; V31 build 140901 installed and incremental accepted. Protect archives source-run-49101911046-1 (140901) and source-run-49080580160-1 (138801). Stable build-34 must remain unchanged.

Read relevant sections of [P32 plan](../../P32-Plan.md), [original audit](../../audits/Sophie-Independent-Audit-1.0.31-140901.md) CX-001–007, CX-024 and CX-032, and matching original A IDs in [Code Checklist](../../Checklist-Code.md). Keep App and Code checklists independent. No full history dump.

## Mandatory execution safety
The baseline workflow .github/workflows/step-1-1-build.yml triggers on pushes to draft-v1.0.* and automatically refreshes the development pointer on a successful push (lines 182–183). Therefore implement in a local checkout/worktree or local-only commits based on draft-v1.0.32. Do not push, open a remote PR, dispatch a build, upload releases, alter channel pointers, change branch protections or modify project-docs. Return a reviewable diff/local commit and tests to the primary assistant; remote integration requires separate review. If your environment cannot return an inspectable diff without pushing, stop and report the limitation. No stable release or device installation. No secrets or personal data.

## Scope
1. Pin mandatory confirmed installed 140901 and approved recovery 138801 explicitly using archived tag, APK hash, code and signer; retain optional recent bases only within old updater limits. Fail closed if a mandatory archive or patch is unavailable.
2. Keep existing SPD1 and signing/identity controls. Separate signing/archive from promotion; verify predecessor and monotonically increasing code, version/branch/run compatibility against installed V31 updater. Do not allow a routine implementation push to advertise an unreviewed candidate. Propose safe explicit promotion and archived-candidate revalidation without rebuilding.
3. Generate required patches first, isolate destructive tests on copies, verify actual patch bytes reconstruct exact target. Verify public download and manifest before readiness. Keep signed archive history and stable unchanged. Propose safe retirement of historical repair workflows after replacement passes; do not modify project-docs.
4. Remove silent full-APK fallback in development updater. Provide actionable reason, retry/cancel, separate explicit full-download consent with size. Count transfer bytes/retries locally without personal content. Preserve cancellation, integrity, installation and recovery.
5. Address build-code continuity and pinned external dependency digests only where independently verified; no unverified digest or new framework. Defer uncertain dependency changes. Add focused tests to existing tooling; keep changes minimal and consolidate rather than layering new workarounds.

## Verification and deliverables
Exercise fixtures for required bases beyond recent window, missing archive/predecessor, older rerun, corrupted/truncated patch, wrong signer/hash/version, immutable test inputs, old updater schema, explicit fallback consent, retry/cancel. Tests may run locally without publishing or triggering CI. Do not claim device tests or production artifact validation not performed. Provide compact report: exact baseline, local commit/diff (reviewable), files and scope/CX–A mapping, test commands/results, residual risks, proposed promotion staging and any blocker. Preserve offline AI, voice, subtitles, wake/interruption, Standard theme/gallery, memory, models and settings. Do not implement memory/privacy, speech or resource optimization in this batch. Stop after Batch A.
