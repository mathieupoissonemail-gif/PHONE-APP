# PHONE-APP — Master development checklist

Goal: one reliable Android AI assistant (Sophie) with a pleasant natural voice. First prove that a minimal app can update itself. Do not add AI until that gate passes.

## Status and development rules
- [ ] PENDING — not started
- [ ] IN PROGRESS — being developed
- [ ] IMPLEMENTED — code exists, verification pending
- [ ] FAILED / BLOCKED — record error and next action
- [x] VERIFIED — acceptance test passed; record evidence

Use stable step IDs in filenames where practical, code comments, commit messages and test records. Keep modules small, names descriptive and comments in plain English. Each commit should address one logical substep. Record file paths, commit SHA, date, app version, device, expected and actual results, errors and next action. Never erase failed test history. Tag known working releases; retain rollback source. Never commit secrets or private signing keys. Preserve the old Sophie repository unchanged.

## 1 — Minimal self-updating app
**Mandatory order: complete signing preflight 1.2.1–1.2.4 before distributing or installing any APK.**
- [ ] 1.1 IMPLEMENTED — Minimal Android screen: version, update status, check/update button. Build and phone verification pending.
  - [x] 1.1.1 VERIFIED (build only) — Signed release APK compiled and artifact uploaded; run 48681161593.
  - [ ] 1.1.2 Install APK on phone.
  - [ ] 1.1.3 Open app without crashing.
  - [ ] 1.1.4 Confirm installed version 0.1 is visible.
  - [ ] 1.1.5 Confirm update button is visible (disabled is expected).
  - [ ] 1.1.6 Record phone test results and mark 1.1 verified only if all pass.
- [ ] 1.2 Permanent application ID and securely backed-up signing key (priority before 1.1 phone tests).
  - [ ] 1.2.1 Confirm permanent application ID nz.phoneapp and select backed-up signing key.
  - [ ] 1.2.2 Configure repository-specific signing secrets securely.
  - [ ] 1.2.3 Signing credentials validated in CI; certificate fingerprint record still to be confirmed.
  - [ ] 1.2.4 Build signed APK and verify its certificate matches the recorded fingerprint before installation.
  - [ ] 1.2.5 Signing and APK verification passed in CI; in-place installation on phone pending.
- [ ] 1.3 Increasing versionCode and readable versionName.
- [x] 1.4 VERIFIED (CI) — Signed APK build, artifact upload and publication passed in run 48681161593.
- [ ] 1.5 Check release metadata automatically and manually.
- [ ] 1.6 Download APK, show progress, verify integrity and signing identity.
- [ ] 1.7 Request Android installation permission and user confirmation; install in place.
- [ ] 1.8 Preserve a test setting and data across updates.
- [ ] 1.9 Handle offline, interrupted download, wrong signature and failed install safely.
- [ ] 1.10 Test two consecutive updates on phone without uninstalling; record evidence.
Gate: no AI features until 1.10 passes.

## 2 — Core stability
- [ ] 2.1 Lifecycle and permission handling.
- [ ] 2.2 Crash logging and recovery; reproducible diagnostics.
- [ ] 2.3 Verify clean launch, background/resume and repeated use.

## 3 — AI brain
- [ ] 3.1 Typed conversation and reliable response delivery.
- [ ] 3.2 One-time offline GGUF model download, progress, storage and integrity checks.
- [ ] 3.3 Offline inference, cancellation and error handling.
- [ ] 3.4 Optional cloud AI and web search with secure configuration.

## 4 — Speech recognition
- [ ] 4.1 Microphone permission and audio input.
- [ ] 4.2 Offline Vosk model installation/import and transcription.
- [ ] 4.3 Handle recognition errors and repeated listening.

## 5 — Natural voice
- [ ] 5.1 Sherpa-ONNX and Piper pronunciation data.
- [ ] 5.2 Alba model and token mapping; verify license.
- [ ] 5.3 Offline audio generation and playback.
- [ ] 5.4 Streaming speech and Android fallback voice.
- [ ] 5.5 Verify every completed AI response is spoken or produces a clear error.

## 6 — Hands-free conversation
- [ ] 6.1 Hey Sophie activation and stop listening.
- [ ] 6.2 Resume listening after speech.
- [ ] 6.3 Barge-in, echo handling and cancel playback.
- [ ] 6.4 Repeated listening/thinking/speaking tests.
- [ ] 6.5 IMPLEMENTED (verification pending) — v1.0 — Automatically submit the final non-empty Vosk transcript to the brain after end-of-speech (short silence), without pressing Send. Reuse the manual send path; prevent duplicate submissions and empty requests; preserve manual Send. Test natural pauses and repeated hands-free turns on Samsung Galaxy A05.

## 7 — Memory and backup
- [ ] 7.1 Conversation history and persistent memory.
- [ ] 7.2 Export and restore history and settings; validate before replacement.
- [ ] 7.3 Verify data preservation and recovery across updates.

## 8 — Waveform dashboard
- [ ] 8.1 Select existing licensed waveform library; retain attribution.
- [ ] 8.2 Integrate and position dashboard waveform.
- [ ] 8.3 Microphone, Alba and fallback audio signals.
- [ ] 8.4 Idle, listening, thinking, speaking and warning states.
- [ ] 8.5 Offline operation, performance and phone testing.

## 8A — v1.0 clean interface (requested 2026-12-11)
- [ ] 8A.1 Main tab: avatar, conversational controls and minimal listening/thinking/speaking state only; no chat messages, logs or technical settings.
- [ ] 8A.2 Sophie settings tab: brain/GGUF, voice, speech recognition/Vosk import, model status and memory controls (including clear memory).
- [ ] 8A.3 Log tab: conversation history and diagnostic logs, separated from the main page.
- [ ] 8A.4 Remove duplicated information, redundant controls and obsolete code after checking dependencies; preserve existing working functionality.
- [ ] 8A.5 Keep layout compact, visually consistent and easy to use on Samsung Galaxy A05; test tab navigation, voice, memory and update compatibility.
- [ ] 8A.6 Keep v1.0 changes separate until v0.9.1 is verified; record acceptance tests before release.

## 8B — Development History tab (v1.0)
Present a chronological, numbered timeline beginning with permanent signing key and self-update setup, followed by each milestone and its nested substeps. Use clear status labels and expandable details. Keep original evidence and distinguish user-reported results from verified build tests.
- [ ] 8B.1 Add a separate Development History tab, distinct from conversation logs.
- [ ] 8B.2 Display the complete master checklist, including historical versions, steps, substeps and stable IDs, with expandable sections.
- [ ] 8B.3 Show recorded status, dates, commit references, test evidence, failures and next actions; distinguish verified, implemented, pending and blocked. Never infer a passed test from a commit.
- [ ] 8B.4 Bundle a read-only offline snapshot of the checklist and test history with each build; preserve earlier records and explicitly label missing evidence.
- [ ] 8B.5 Verify completeness against repository records and test navigation on Samsung Galaxy A05.

## 9 — Vehicle and navigation
- [ ] 9.1 Bluetooth audio and compatible vehicle sensor interface.
- [ ] 9.2 Vehicle readings and warnings.
- [ ] 9.3 GPS and navigation commands.

## 10 — Final release
- [ ] 10.1 Regression tests and crash checks.
- [ ] 10.2 Signed APK and update verification.
- [ ] 10.3 Full phone acceptance test and handover.

## Legacy project record
Previous project reportedly implemented voice libraries, Alba, streaming, fallback, Vosk, wake phrase, model downloader, conversation backup, signing and partial waveform. Speech interruption and several waveform signals were incomplete. User reports crashes and no spoken reply after thinking. None of those legacy implementations count as verified in this new project. Signing previously reportedly passed, but new app identity and update continuity must be verified independently.

## Test log / handover
2026-12-11: New repository established. No app code or phone tests yet.
2026-12-11 | 1.1 | 0.1 | 0193f5b9445dd6fe59b324aedd8f5f5026e890d8 | app/src/main/java/nz/phoneapp/MainActivity.java, app/build.gradle.kts, AndroidManifest.xml, root Gradle files | device not tested | expected: launch minimal screen with version and disabled update button | actual: source committed; build not run | IMPLEMENTED | next: 1.2 permanent signing, then build and phone test.
2026-12-11: User requested permanent signing before first installation. Debug build is compile-only; do not install it. Next: 1.2.1–1.2.4, then 1.1 phone tests; 1.2.5 requires a second signed build.
For each test append: step ID | date | version | commit | files | device | expected | actual | status | error | next action.

2026-12-11 | v0.9.1 | Samsung Galaxy A05 | User reports speech recognition works; automatic submission does not trigger and manual Send is required. Next: implement and verify 6.5 in v1.0.

2026-12-11 | v1.0 | Vosk port and automatic submission committed (230d066185d7a898927096bd3b295a5e91eb82d3); activity wiring and version configuration committed; compilation and phone tests pending.

2026-12-11 | v1.0 | PR #2 merged into main (2132e1deec2dd57398014cebc00dd641780ed56d). CI run 48680211663 FAILED: Brain.java line 21, final answer variable referenced before initialization; signing and publishing did not run.
2026-12-11 | v1.0 | 408534dd920f17895102f1cbf0033cc84036df61 | Brain.java | Moved clear-memory listener registration after answer/history initialization. CI run 48681161593 VERIFIED: compile, signing verification, artifact upload and publish verified update all passed. Samsung Galaxy A05 installation, automatic send, spoken replies, persistent memory and four-tab navigation remain pending. Next: update in place and record phone acceptance results. Earlier evidence gaps remain unverified.

## v1.0.2 — Diagnostics, performance and interface
- [ ] 1.1–1.4 IMPLEMENTED — Diagnostics tab, phase timings, offline benchmark and text export.
- [ ] 2.1–2.3 IMPLEMENTED — Native phase instrumentation, disable competing speculative generation, shorter speech chunks.
- [ ] 2.4 PENDING — Measure response speed and barge-in on phone.
- [ ] 3.1–3.6 IMPLEMENTED — Black and ice-blue dashboard, compact icons, animated waveform, 2:1 layout, consistent tabs.
- [ ] 4.1–4.4 IMPLEMENTED — Text entry, partial user captions, streamed AI captions, state-based waveform. Commits 1a57af0, e815fbc, 45e5ac7.
- [ ] 5.2–5.4 PENDING — Compile, verify signing, publish and test in-place update.

## v1.0.3 — Performance follow-up
- [ ] IMPLEMENTED — Limit active prompt to one recent turn (120 question and 180 answer characters); preserve existing saved history.
- [ ] PENDING — Persistent KV context reuse; requires compatibility and memory tests.
- [ ] IMPLEMENTED — Skip superseded requests, check cancellation every 32 prompt tokens, limit generated responses to 96 tokens.
- [ ] PENDING — Signed build and repeat phone diagnostics; no measured speed improvement yet.
