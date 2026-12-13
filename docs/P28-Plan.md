# P28 — proposed scope and complete checklist disposition

Status: **P28 planning**, source reconciliation performed, work proposal below. This is a scoped plan, **not** an implementation/pass declaration. Owner may adjust it before R28. Canonical baseline and older project notes must be preserved.

## Verified starting facts (13 December 2026, NZ)
- Dedicated branch `draft-v1.0.28` equals accepted `draft-v1.0.27` commit `966da6a613c8bf1e74e11b3273046ccbc51c4f9b`; compare had zero changes.
- Device owner confirms V27 Alba voice actually works and model was downloaded locally, though voice is extremely quiet. Device's exact installed versionCode is unknown remotely.
- Source versionName `1.0.27`, base code `39`. CI uses `100000 + run_number*100 + attempt`: V27 run 49053602997 (#309, code 130901), identical-source V28-branch run 49055213030 (#310, code 131001) succeeded; both archived. **The latter build is not a V28 functional revision.** Future V28 must set `1.0.28`, new base code (provisional `40`, subject to source/version audit), and allow a unique CI code strictly above the actual installed code and channel.
- Stable release remains `build-34` at main `1b20db50ba7a709e494fb3b53e5b663d196d33e2`. Do not merge/promote or automatically publish.
- Canonical `project-docs` contains up-to-date handover and checklists. App-branch snapshots are stale and must never replace them by wholesale merge. Reconcile indexes individually.
- App checklist has **7** original issues, all historically marked open; code checklist has **54** audit findings. A finding is not an established runtime defect. Previous V25–V27 improvements do not automatically close a row.

## Proposed V28 workstreams, in implementation order

| Workstream | Goal and source evidence | Definition of done (later device verification mandatory) | Scope status |
|---|---|---|---|
| P28-01 Alba voice output | `AlbaSophieVoice.AudioTrack` currently uses `USAGE_VOICE_COMMUNICATION`; float PCM currently clamp-only, no voice gain setting. Evaluate `USAGE_MEDIA` + speech content type; add user-adjustable persisted Alba volume, bounded gain/peak limiting and clean fallback. | Audible on phone speaker and Bluetooth media route; user can change voice level safely; no digital clipping/distortion, no new model download, repeated offline/Groq responses and safe stop/restart. | Core |
| P28-02 Conversation scrolling | `MainActivity` has TextWatcher `fullScroll` on changes but no guaranteed initial/reopen latest-message position. | Opens/reopens at newest exchange; soft keyboard and long response remain readable; preserves user's manual scrolling when reading older messages. | Core |
| P28-03 Development updater slowness | `DevelopmentUpdates` uses GitHub Releases HTTPS, 64 KiB buffer, bounded retry and HTTP Range; owner reports unusually slow download; root cause unproven. | Capture throughput, elapsed time and retry/resume diagnostics without secrets; improve avoidable bottlenecks; maintain visible %/speed, network recovery, SHA256/size/cert/package/version checks and no deletion of existing APK/data. | Core |
| P28-04 Voice / foreground stability | Earlier native SIGABRT from incompatible Alba; compatible model now speaks. Current guard does not isolate first fatal native crash. | Device repeated Alba/Android fallback tests (normal, offline, interruption, background/foreground); no unexpected activity exit. Native isolation only if supported by diagnostics, without undoing working audio. | Core regression |
| P28-05 Build/recovery safety | `A43` remote runtime archives and Alba model sources need reproducible hashes; `A44` main push workflow still publishes stable on main; archives and development pointer currently exist. | Pin vetted model/runtime hashes, bound extraction; signed archival/source tags and cert checks verified; keep older APKs; stable release requires independent explicit E approval. Do not modify main. | Safety gate |
| P28-06 Redundant code | Audit and quarantine candidate references before removing; no blind deletions or merges. | Each removal logged with source path/entry points, prior commit, restore path, compile/test results; preserve code index/quarantine index, memory, theme images, voice models, both brains. | Conditional safe cleanup |
| P28-07 V25/V26 UI regression | Previous theme preview/button/avatar changes; report not yet fully device accepted in both themes. | Verify previews, buttons, avatar, diagnostics and layout across installed themes; fix only observed regressions. | Acceptance checks |
| P28-08 End-to-end preservation | Preserve Groq online, GGUF offline, Vosk, conversation memory, installed Alba, themes, app settings, signing, archives and channel pointer. | Upgrade in place, check settings and data retention, test online/offline responses and signing/manifest. No stable E until separately approved. | Mandatory |

## Complete App checklist disposition

| Item | V28 disposition | Basis |
|---|---|---|
| APP-001 | Core repair and repeated device test | Alba audible but extremely quiet. Keep open until proven. |
| APP-002 | Core regression / native stability verification | Earlier fatal native error; current voice success alone does not prove robustness. |
| APP-003 | Verify, fix on demonstrated regression | Preview frame alignment implemented previously, complete two-theme acceptance open. |
| APP-004 | Verify, fix on demonstrated regression | Chat buttons visually improved previously; both themes/keyboard need retest. |
| APP-005 | Verify, fix on demonstrated regression | Avatar/animation changed in V25; require device confirmation. |
| APP-006 | Diagnostics acceptance and privacy review | VoiceTrace added in V27; export/security completeness unverified. |
| APP-007 | Core repair | Conversation opens at oldest message; existing change-only scroll watcher insufficient. |

## Complete Code checklist disposition

All 54 original IDs remain visible in `Checklist-Code.md`. These are planning classifications, not overwrites of original statuses. Exact implementation/testing is tracked by ID.

| Classification | Audit IDs | Treatment |
|---|---|---|
| R28 direct repairs and operational guards | A06, A07, A08, A14, A15, A35, A36, A43, A44, A45, A49, A50, A51 | Inspect, correct confirmed problems and run targeted tests; no blanket claim of fixes. |
| V28 visual/diagnostic acceptance or conditional fix | A03, A04, A10, A11, A22, A37, A52 | Verify source and test on device; only fix evidenced regressions. |
| V28 remove-or-quarantine candidates (reference scan required) | A01, A05, A09, A12, A21, A23, A29, A38, A39, A46, A48, A53 | Call-site/reference/asset scan then quarantine safely; do not delete working paths or archived records. |
| V28 safety/data investigation, corrective work only when evidenced | A02, A13, A16, A18, A19, A20, A24, A25, A28, A30, A40, A42, A47, A54 | High-impact risk review and triage; reserve intrusive redesign for separate approved scope unless a real regression blocks release. |
| Deferred redesign/performance unless regression is found | A17, A26, A27, A31, A32, A33, A34, A41 | Carry forward explicitly; fix only if directly blocking V28 acceptance. |
 
Additional current-source reconciliation:
- `A21`: old `AlbaImportController.java` is absent on V28 branch; verify related resources/references before closing historical item.
- `A23`: `DevelopmentHistory.java` lives in `quarantine/v26`; check whether any active history UI remains before marking legacy concern resolved.
- `A43`: Gradle still fetches Sherpa-ONNX 1.12.20 and eSpeak without hardcoded verified hashes. Alba compatible model download also uses a moving upstream reference. Hash pinning requires confirmed actual bytes.
- `A44`: exact main-push automatic stable publication guard is inconsistent with the owner's explicit-release-only policy; a gate is required before any future main commit.
- `A45`: current archives exist, but universal previous-build retention/independent restore remains unproven.
- `A47/A54`: user wants online Sophie memory backup; any implementation must be opt-in, private, encrypted, tested for restore and must never put personal memory/API keys into this public GitHub repository.
- `A24/A40/A42`: offline-model/native lifecycle findings are high risk. Investigate during P28; don't destabilize the currently working phone app by attempting an unbounded rewrite in R28.

## PRIME gates and tracking
1. Planning gate: preserve exact V27 SHA, status/versions, all 61 IDs, and approved V28 scope. Resolve stale app-doc snapshots by selective updates, never wholesale replace canonical documents.
2. R28 commits: one coherent change per workstream. Update `docs/Code-Index.md`, `docs/Quarantine-Index.md`, both canonical checklists, handbook, `START-HERE.md` and version register at checkpoints; record external slides location before claiming updated.
3. I28: exact diff/source inspection, validation of audio math and clipping, updater security, references, resource packaging, version identity and signing workflow.
4. M28 (when owner authorizes): build signed candidate, archive exact code and APK with digest; test on device, preserve installed models/data and all prior builds.
5. E28: **only** after separate explicit owner authorization; never silently publish stable.

Project slides: no slide/presentation source identified in the V28 branch repository tree; not claimed updated.

**P28 planning scope proposed; no R28 code changes or stable publication authorized by this document.**


### Permanent separate checklist retention rule (owner confirmed P28)
Maintain two independent living checklists: App (owner-observed device/UI behavior) and Code (source inspection, technical findings). For every version preserve separate version-specific snapshots of both, including open, completed, deferred items and evidence; retain immutable checkpoint references and never overwrite prior version snapshots. Cross-reference IDs without combining the checklists. At version close archive both separately and verify readback; historical gaps must be recorded rather than reconstructed as verified. P28 scope matrix is supplemental only, not a replacement.

## I28 source inspection result
Reviewed all 12 changed-file diffs across R28. Gradle limits confirmed present (250 MiB Sherpa, 50 MiB eSpeak archive, 150 MiB expanded); dependency hashes still absent. Media gain bounded 0–300%, soft limiter < full scale; phone loudness unverified. Scroll follow logic may disable following during layout-driven upward movement; test keyboard and reopen. Native synthesis guard can trigger after OS kill and currently requires reimport; first native crash remains possible. Update speed improvement unmeasured; digest, package, certificate and version checks retained. Draft publication gates verified in source; main workflow remains unchanged and must not be merged/pushed without authorization. No files removed. All 61 checklist IDs accounted for in preliminary reconciliation, not all independently re-audited. CI 49056833034: source checkpoint, anonymous artwork download and signing credential validation passed; compilation running, APK signing/archive not yet verified. Source inspection complete; build verification pending. No stable publication.
