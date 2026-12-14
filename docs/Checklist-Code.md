# Checklist Code

Starting V24. Inherited V23 audit below; retain IDs and evidence. Record target version, fix commit, verification and status per item. Cross-reference App reports rather than deleting duplicates. Close only after appropriate verification.

# V23 audit checklist — open findings, not repair authorization

Status: first-party source inspection complete; repair and verification pending. Preserve behavior until audit review. UNKNOWN means purpose or usage not established. Findings are hypotheses unless marked confirmed.

| ID | Priority | Source | Finding / proposed action | Status |
|---|---|---|---|---|
| A01 | High | SophieMemory / ConversationMemory | Incompatible legacy history schemas; unreferenced SophieMemory quarantined in e219328. | Done, compile pending |
| A02 | High | ConversationMemory | Fact edits/delete remove all turns to prevent stale recall; design selective invalidation without retaining deleted facts. | Open |
| A03 | Medium | ThemePreviewController | Both previews fetch even with cache; cache-first with explicit refresh/version policy. | Open |
| A04 | Medium | ThemePreviewController | Duplicate download code; consolidate preserving different dimension limits. | Open |
| A05 | Low | ThemeDownloadController | Duplicate setEnabled(true). | Confirmed |
| A06 | Medium | MainActivity | Recurring UI callbacks; inspect lifecycle cancellation and visibility gating. | Open |
| A07 | Medium | AlbaSophieVoice / AlbaModelStore | Repeated model/config disk validation in availability path; cache with import invalidation. | Open |
| A08 | Medium | AlbaSophieVoice | Interrupted tasks remain queued until worker checks epoch; examine cancellation and native synthesis limitations. | Open |
| A09 | Low | AvatarExpression | Repeated regex compilation; precompile preserving order and matching semantics. | Open |
| A10 | Medium | ThemeStore | Asset lookup repeatedly parses manifest and performs disk I/O; cache by installed theme generation. | Open |
| A11 | High | ThemePresentation | Startup bitmap decoded at full resolution on UI thread; sample to display size and measure memory. | Open |
| A12 | High | ArtworkController | Legacy downloader writes artwork-v2 but openArtwork reads theme or bundled assets only; check all readers and callers before quarantine. | UNKNOWN usage |
| A13 | Medium | ThemeStore | asset resolves file outside global manifest lock; inspect concurrent theme install/read race. | Open |
| A14 | Medium | SophieVoice | speakProgress does not chunk at platform TTS input limit unlike speak; test long responses. | Open |
| A15 | Medium | AlbaModelStore | Per-instance synchronization may not serialize independent store instances; inspect import/read race. | Open |

## Inspected file purposes
- AlbaEngine: native TTS configuration, phonemizer assets, synthesis and release.
- AlbaModelStore: voice file validation, staged import and rollback.
- AlbaTokens: convert phoneme IDs to engine token file.
- AlbaSophieVoice: synthesis queue, PCM playback, interruption and fallback.
- SophieVoice: voice interface and Android offline fallback; retain.
- AvatarExpression: prioritized keyword-based expression selection.
- ThemeStore: bounded ZIP extraction, validation, manifest, rollback and asset resolution.
- ThemeStyling: recursive view styling and tab icons.
- ThemePresentation: optional notification audio and startup splash.
- ArtworkController: artwork resolution and legacy ZIP downloader; legacy usage unknown.
- ThemePreviewController: gallery previews.
- ThemeDownloadController: ZIP download/import and gallery install.
- ConversationMemory: fact storage, direct recall and recent conversation history.

Remaining: full Brain, MainActivity, VoskInput, custom views, AlbaImportController, DiagnosticsController, DevelopmentHistory, native code, build scripts, assets and workflows. No repairs in this checklist commit.

## Detailed repair and acceptance notes
All paths below are relative to app/src/main/java/nz/phoneapp unless otherwise stated. Do not change behavior until the audit is approved.

- A01: ConversationMemory.add/onlineMessages/history use q/a fields; quarantined SophieMemory.remember/recentContext used question/answer/time. Verify upgrade retains existing q/a turns and facts; compile without archived class.
- A02: ConversationMemory.mutate removes turns on correction/deletion. Preserve unrelated history only if stale/deleted facts cannot leak back into prompts. Test correction, deletion, unrelated recall and explicit clear.
- A03/A04: ThemePreviewController.refreshClassicPreview/refreshNeonPreview always fetch; preserve 2 MiB cap, Classic 2048x4096 and Neon 2048x2048 bounds, atomic replacement and offline fallback. Test cached gallery without network.
- A05: ThemeDownloadController.downloadTheme success/error UI callback enables onlineThemeButton twice. Remove duplicate only; test both buttons restored on failure.
- A06: MainActivity recurring status/portrait/artwork callbacks. Trace lifecycle and stop work while hidden or destroyed; test recreation and background battery.
- A07/A15: AlbaSophieVoice.useAlba calls new AlbaModelStore(context).installed, which reads config JSON each time. Cache validated state with shared synchronization and invalidate after import/reload. Test valid, missing, corrupt and replaced models.
- A08: AlbaSophieVoice.enqueue/stop use epoch cancellation; queued tasks still occupy worker queue and native generate may be uninterruptible. Preserve pending counter, audio release and fallback; test rapid interruptions.
- A09: AvatarExpression.expressionFor compiles regex via String.matches each call. Preserve priority, case behavior and outputs when precompiling.
- A10/A13: ThemeStore.asset/manifest repeatedly parse disk and resolve active paths after releasing LOCK. Cache immutable manifest per install/reset/rollback generation; ensure consistent reads during replacement.
- A11: ThemePresentation.showThemeStartup decodes full bitmap on UI thread. Decode sampled to display dimensions; test large allowed images and startup animation.
- A12: ArtworkController.downloadArtwork writes artwork-v2, but openArtwork checks ThemeStore then bundled assets only. Trace MainActivity callers and all artwork-v2 references before quarantine; verify fallback and installed themes.
- A14: AndroidSophieVoice.speakProgress submits whole text unlike speak, which chunks at TextToSpeech.getMaxSpeechInputLength. Preserve global progress offsets and interruption behavior; test long answer.

## Additional findings
| ID | Priority | Source / exact function | Evidence and proposed action | Verification |
|---|---|---|---|---|
| A16 | High | VoskInput.stop/start | stop joins worker without timeout, potentially blocking UI; design asynchronous teardown without closing recognizer while worker uses it. | Repeated start/stop, stalled mic, activity destroy; no ANR or native crash. |
| A17 | Medium | VoskInput.start worker | Cloud mode allocates byte array every audio read and retains up to 60 seconds PCM; reuse conversion buffer, bound capture and measure. | Offline/online transcripts unchanged, heap and GC measured. |
| A18 | High | VoskInput.start submit/transcribe | Configured cloud key causes captured audio to be sent to Groq after nonempty local transcript. Verify UI consent and offline-only setting; never silently change policy. | Offline mode makes zero transcription requests; online mode explicitly disclosed. |
| A19 | Medium | VoskInput.install/ready/reset | Fixed staging folder, unchecked mkdir/delete/rollback results; ready checks only two files. Verify concurrency, active model replacement and recovery. | Invalid ZIP, interrupted import, repeated import, old model retained. |
| A20 | Medium | VoskInput.start listener/stop | Pending handler submit not explicitly removed by stop; session guards prevent stale result but callbacks can retain objects. | Cancel and destroy leave no pending recognition callbacks. |
| A21 | Medium | AlbaImportController.albaSelected | First selected URI stored only in controller field; recreation can lose two-file import state. | Rotate/recreate between selections; cancellation and retry work. |
| A22 | Medium | DiagnosticsController.exportDiagnostics/saveDiagnostics | Pending export held in field and output written on UI thread. Verify lifecycle, size bounds and redaction of secrets in Brain.metrics before export. | Recreate during picker; export contains no keys or personal conversation. |
| A23 | Low | DevelopmentHistory.populate | Eagerly creates views for every history line even when sections collapsed. Consider lazy rendering if measured cost warrants. | History text and expand/collapse unchanged; compare startup heap. |

### Newly inspected purposes
- VoskInput: offline model installation, microphone capture, echo/noise effects, local recognition, optional Groq Whisper refinement, cancellation and cleanup.
- AlbaImportController: two-stage document selection and worker import, then voice reload.
- DiagnosticsController: document picker export of metrics.
- DevelopmentHistory: renders bundled markdown history as collapsible sections.

Audit coverage remains incomplete; no runtime tests or repairs performed in this pass.

## Brain and drawing audit
| ID | Priority | Source / function | Evidence and proposed action | Acceptance test |
|---|---|---|---|---|
| A24 | High | Brain.selected | GGUF import checks only four magic bytes, copies without size/free-space limit, deletes old model before native validation; stage and validate before activation, guard closed activity. | Corrupt/truncated GGUF, low disk, rotation and successful replacement preserve working model. |
| A25 | High | Brain.monitorSpeech/listen/close | Hands-free polling every 200 ms while busy; recognition can restart repeatedly. Inspect lifecycle and microphone release; event-driven resume where possible. | Background, lock screen, rapid interruption, no unintended recording. |
| A26 | Medium | Brain.online/send listener | Network cancellation checked only during response reads; blocking connect/read can delay next turn on static single worker. Track and cancel active connection safely. | Interrupt slow network; next turn proceeds without waiting full timeout. |
| A27 | Medium | Brain.send listener/onChunk | Copies and decodes entire accumulated UTF-8 output on each chunk; use incremental decoder preserving split multibyte characters and speech offsets. | Unicode output exact; compare allocations and latency. |
| A28 | High | Brain.send listener / ConversationMemory.prompt | Offline prompt includes facts and current question but not recent turns; onlineMessages includes six turns. Design bounded shared context, respecting model context limit and deletion. | Offline and online follow-up recall, corrected facts and context budget. |
| A29 | Low | Brain.previewText/previewReply/previewId, acknowledgement(), speechQueued | No producer of previewReply or caller of acknowledgement visible within Brain; speechQueued assigned but not read. Search all references before quarantine; preview(text) itself is active. | No regression in live transcript or response latency; compile. |
| A30 | Medium | Brain.clearMemory listener | Confirmation says saved conversations but ConversationMemory.clear clears all facts too. Clarify scope or separate actions; refresh any open transcript. | Confirm/cancel, fact-only and history-only behavior as designed. |
| A31 | Medium | Brain.metric | Every metric rebuilds diagnostic text even when hidden; batch updates or render only when visible while retaining bounded log. | Export complete; fewer UI updates during inference. |
| A32 | Low | NeonTab.onDraw, ChatGlyph.onDraw, ChatBubble | Drawing paths/rectangles allocated per redraw; unused Button imports in non-button views. Check ChatGlyph/ChatBubble call sites before deciding duplication. | Visual snapshots and click/accessibility behavior unchanged. |
| A33 | Medium | WaveformView.onDraw | Software drawing with shadows and trigonometry at ~30 fps active and 4 fps idle; visibility checks already exist. Profile before changing; consider cached geometry and static idle. | Compare CPU/battery and visual responsiveness in all five styles. |
| A34 | Medium | Brain.monitorSpeech | Waits until voice is no longer speaking before starting automatic recognition; true hands-free barge-in behavior unclear. Do not remove manual interruption; verify intended behavior. | Test speech interruption during playback and thinking. |

A18 clarification: Brain constructor's Online brain dialog explicitly discloses sending microphone audio, messages and relevant saved memory to Groq, and offers Disable. Verify actual disable behavior and pending requests rather than assuming disclosure absent.

Reviewed purposes: Brain orchestrates model import, encrypted cloud credentials, online/offline inference, memory, speech queue, hands-free state, chat and diagnostics. NeonTab draws navigation icons; ChatGlyph and ChatBubble draw chat controls; WaveformView draws animated microphone and audio state. Exact usage of legacy preview/acknowledgement fields and overlapping chat controls remains UNKNOWN pending reference scan.

Reference for main-thread blocking assessment: https://developer.android.com/topic/performance/issues/anr . Findings remain source-based; no device profiling yet.

## Activity, native and build audit
| ID | Priority | Source / function | Evidence and proposed action | Acceptance test |
|---|---|---|---|---|
| A35 | High | MainActivity.onCreate artwork initialization/reload | Faces decoded before reload then cleared and decoded again; full-size images loaded on UI thread. Decode once, sample to display size, preserve fallback and crossfade. | Compare cold startup, heap, all expressions and theme swaps. |
| A36 | Medium | MainActivity.onCreate albaStatus/portrait/artwork Runnables; onDestroy | 1000/350/1000 ms loops continue while hidden; only finishing/destroyed checks. Move to lifecycle-aware callbacks and avoid repeated disk checks. | Background/foreground, tab switching, no callbacks after destroy. |
| A37 | Medium | MainActivity portrait runnable | Expression chosen at speaking transition from answer text which is progressively revealed; may classify incomplete answer. | Verify mechanic, serious, happy and other moods with streaming replies. |
| A38 | High | ArtworkController.downloadArtwork / MainActivity retryArt | Confirmed button calls legacy downloader; downloaded artwork-v2 is not read by openArtwork. Check remaining repository references, then repair or quarantine downloader and button together. | Classic bundled fallback, installed theme and offline artwork all work. |
| A39 | Low | MainActivity.onCreate | glyphs array appears unused; logs ScrollView created but not included in views; Brain.historyView attached to logs. Trace intended history display before removal. | Conversation history and development history remain accessible. |
| A40 | High | app/src/main/cpp/brain.cpp Java_nz_phoneapp_Brain_generate | Static model retained indefinitely; new path frees old model before validating replacement; context created each call. Evaluate memory lifecycle and safe model validation. | Low RAM, model swap failure, repeated inference and process lifecycle. |
| A41 | Medium | brain.cpp generate | Fixed 1536 input tokens, 2048 context, 96 generated tokens, four threads and greedy sampling. Document rationale; profile on Galaxy A05 before changing. | Context boundary, long answers, latency, memory and quality. |
| A42 | Medium | brain.cpp JNI callbacks | Duplicate GetObjectClass; check pending JNI exceptions after timing callbacks and allocation failures; use scoped cleanup. | Cancellation, callback exception, low-memory handling. |
| A43 | High | app/build.gradle.kts fetchSherpaRuntime/fetchEspeakData | Downloads external archives without SHA-256 pin; eSpeak extraction lacks explicit expanded-size cap. Pin verified digests and bound downloads/extraction. | Clean reproducible build, tampered archive rejected. |
| A44 | High | .github/workflows/step-1-1-build.yml | Push branch list excludes draft-v1.0.23; main push automatically publishes. Separate draft build from explicitly authorized release gate; preserve signing. | Signed draft APK produced without release; approved release only. |
| A45 | High | step-1-1-build.yml upload-artifact | No permanent archive step or explicit retention policy; artifacts can expire. Implement PRIME immutable checkpoint and durable APK/log archive. | Retrieve previous signed build and verify digest/cert. |
| A46 | Low | .github/workflows/cyberpunk-draft-check.yml, draft-ui-check.yml, step-1-2-secret-test.yml | Historical branch-specific checks and temporary secret diagnostic. Determine ongoing need before quarantine; do not alter signing secrets. | Current build and signing validation remain intact. |
| A47 | Medium | app/src/main/AndroidManifest.xml | No explicit backup policy; assess Android backup of preferences, models and encrypted credentials; design opt-in encrypted memory backup separately. | Restore memory safely without API keys or large model files. |
| A48 | Low | app/src/main/res/drawable/anime_avatar.xml | Legacy vector portrait; active use UNKNOWN. Check R.drawable references before quarantine. | All avatar fallbacks intact. |

Reviewed native/build purposes: brain.cpp JNI bridge and llama inference; CMakeLists pins llama.cpp b5046 and disables unused build targets; app Gradle sets V23/code34, ARM64, SDK/NDK and runtime/branding downloads; root Gradle pins AGP 8.7.3; settings configures repositories; gradle.properties limits build JVM/workers; manifest declares internet, mic, install permissions and receiver; four workflows cover signed build, secret diagnostic and historical compile checks.

Coverage limitation: MainActivity tool output truncated part of updater; reopen exact range before marking complete. Remaining final checks: updater, complete reference scan for UNKNOWN items, assets/README/history and any previously partial Java reads. No repairs or builds performed.

## Final source inspection and reference closure
| ID | Priority | Source / function | Evidence and proposed action | Acceptance test |
|---|---|---|---|---|
| A49 | High | MainActivity.onCreate update listener | Release metadata read into unbounded ByteArrayOutputStream; tag parsed by replace rather than strict format. Bound metadata, validate build-N and expected asset size/digest when available; retain package/signature checks. | Malformed metadata, oversized response, wrong signature, valid update. |
| A50 | Medium | MainActivity update listener / InstallReceiver | Fixed cache update.apk, no explicit deletion after failure or session copy, activity recreation may permit concurrent downloads. Extract lifecycle-safe UpdateController with unique staging, cancellation and cleanup. | Interrupted download, rotation, cancel install, retry, successful signed upgrade. |
| A51 | Medium | README.md / assets/development-history.md | Historical checklists stop well before V23; preserve historical evidence and append current version/PRIME/audit status, distinguish build from device verification. | Bundled history and handover agree with actual commits and tests. |
| A52 | Medium | MainActivity.reload / assets / ArtworkController.openArtwork | Repository contains fallback JPG and SVG but no bundled scene/face JPG set; build generates title only. Missing theme artwork falls back to banner or null. Verify Classic and Neon asset completeness and licensing before changing. | Clean offline installation and all theme/face/scene fallbacks. |
| A53 | Low | Brain.openChat / MainActivity.chatTranscript | No external openChat caller found; legacy dialog would replace shared transcript reference and clear on dismiss. Quarantine unused dialog after checking intended UI. | Existing inline composer and transcript remain functional. |
| A54 | Medium | Brain.loadGroq/saveGroq / AndroidManifest.xml | Keystore encryption is implemented; backup/restore can leave ciphertext without corresponding key. Handle invalid encrypted state explicitly and exclude credentials from backup. | Restore on another device, disable, replace key, no credential leakage. |

Reference closure: scanned active Java sources for ChatBubble, anime_avatar, sophie-banner, artwork-v2, previewReply, previewText, acknowledgement(), openChat(). ChatBubble has no external reference; anime_avatar and SVG banner have no Java reference and no manifest reference. Treat as quarantine candidates, not proof of runtime nonuse. Artwork-v2 only appears in legacy downloader; button is active but reader does not use its output. Brain previewReply has no non-null producer in scanned source; acknowledgement and openChat have no callers. ChatGlyph is active. Cyberpunk JPG is active fallback; generated R22 title is active. Retain both. Unknown historical design rationale for fixed inference settings and old workflows is explicitly recorded in A41/A46. No additional code removed.

## Audit closure
First-party source pass covers all 23 active Java classes, native bridge, CMake, Gradle configuration, manifest, four workflows, drawable XML, SVG, README and bundled history. Binary JPG role checked through call site, not visually inspected. Quarantined legacy memory previously inspected. Third-party library internals, downloaded models, remote archives, runtime behavior and device performance are outside this static source pass and remain verification work. Findings A01–A54 are the repair backlog; no claim that all are confirmed bugs. Prioritize data integrity, microphone lifecycle, signed updates and build retention before performance and cleanup. Preserve V22 baseline and V23 draft; repairs require separate incremental commits and tests. No build or publication performed during audit closure.


## M23 build checkpoint
User requested signed V23 test build. A44: V23 added to existing signed CI push branch list; main-only publication guard retained. Build result pending. A01 quarantine completed in source; compilation pending. All other findings remain open unless explicitly verified. Artwork migration: renamed Standard and Neon packages archived and byte-verified on artwork-library; single Standard ZIP assembly and app integration pending. See docs/Sophie-master-handover.md.

## P24 — updater and CI inspection (13 December 2026 NZ)
Scope: development channel only. Source inspected on draft-v1.0.24: MainActivity.java lines 350–460, step-1-1-build.yml, AndroidManifest.xml and Gradle version configuration.

| ID | Evidence | Required action | Status |
|---|---|---|---|
| A44 | Draft wildcard triggers builds; main push still automatically publishes | Separate explicit stable publication authorization; candidate channel only after successful verification | Open |
| A45 | CI tags each run/attempt and archives successful APK + SHA-256 + provenance as non-latest prerelease | Verify actual archive; add version, size, signing fingerprint and candidate eligibility metadata; retain failed logs separately | Source present; execution unverified |
| A49 | Existing updater reads latest stable release, unbounded JSON, permissive tag parsing; checks package/version/signatures | Bounded strict metadata, SHA-256 and size verification; separate stable/development discovery; explicit install | Open |
| A50 | Fixed cache update.apk; worker tied to Activity; no guaranteed cleanup | Unique temporary staging, serialized operations, lifecycle-safe UI, cleanup and Android confirmation | Open |

Existing application ID nz.phoneapp, version 1.0.24/code 35. INTERNET and REQUEST_INSTALL_PACKAGES already declared; receiver not exported. CI uses Gradle 8.9, JDK 17, Android build-tools 35.0.0, existing PKCS12 signing secrets and apksigner verification. No signing secrets changed. Multiple builds at same versionCode cannot replace each other on phone under strict increasing-code policy: allocate unique codes before offering distinct candidates. Preserve stable release and all local data. Source inspection only; no build/device tests. All other findings retained.


### R24 checkpoint — Development channel
Draft commits 36474e54 (signed manifest), 987df3f8 (UI attachment), 2d257da4 (opt-in discovery/install), 255c557f and 818931e6 (shared operation lock). Stable remains default. Candidate checks: bounded metadata, archive tag/ref, package, version, certificate, size and SHA-256; explicit Android installation. P24 archive workflow and docs workflow passed, independent download and Drive readback pending. R24 open: stable updater hardening, automatic discovery lifecycle, candidate eligibility/unique versionCode allocation, compilation and device security tests. No device verification claimed. Existing APP-001–007 and other audit findings retained. User preference: only discuss publication when approaching explicit approval.

### R24 verification checkpoint
Build runs 48972132090 and 48972220393 completed successfully (implementation and shared lock). Device tests remain pending. Both channels must preserve existing API keys, conversation memory, downloaded voices/models, themes and preferences by updating nz.phoneapp with existing signing identity; updater uses public GitHub endpoints, never AI API keys. Added panel-attach discovery refresh; latest commit not yet compiled. Remaining: robust lifecycle/network refresh, unique candidate codes and stable updater hardening.

### R24 implementation checkpoint
Connectivity refresh: 37ab5d8a/ad72c0e5. CI build numbering: 245c5981, formula 100000 + workflow run number * 100 + attempt, same workflow for stable and draft; Gradle source baseline remains 35, actual CI code differs. Older workflows/branches must not be used to allocate new installable codes; reruns of older runs may be lower and must be rejected by installed-code gate. Stable updater hardening e824338e: bounded release JSON, strict stable tag, unique temporary APK and cleanup. Development already checks SHA-256, size, package, signing certificate and version. Remaining R implementation: stable digest/size checks and candidate eligibility gate; inspect lifecycle and numbering edge cases in I. P backup readback remains open. Device/build testing belongs to M. All prior checklist items retained.

### R24 implementation completion checkpoint
Stable size/SHA-256 enforcement f83a53f1; development eligibility requires exact successful completed CI attempt, matching commit/ref/workflow, allocated code and GitHub asset digest. R implementation scope complete; I source review next (including compatibility with existing stable release digest, API response schema, numbering and lifecycle). P: documentation workflow 48972933817 succeeded; Drive search only found Sophie Artwork, no verified documentation backup; independent APK download/checksum still pending. P remains open; no claim of external backup. M owns compilation and phone retention tests.

### Storage policy correction — user instruction
GitHub is the authoritative storage for source, documentation, build archives and all theme/artwork assets. Google Drive is no longer used; remove Drive backup/readback as a PRIME gate. Existing Drive references in source/workflows are migration defects, not approved dependencies. P24 independent GitHub APK archive readback remains outstanding. Inspect and migrate legacy artwork URLs to verified GitHub assets, preserving artwork and checksums; do not claim migration complete until verified.

### P24 complete / I24 started
Independent archive readback run 48973516353 succeeded, including download, SHA-256 and size checks. P24 100%; R24 implementation complete; I24 initial review underway. Audit findings: legacy Drive artwork URLs must migrate to verified artwork-library ZIPs; candidate discovery pagination/API rate limits and exact workflow path; installer lock released before Android confirmation; stable asset URL exactness; build numbering rerun ordering. Resolve and re-review before M. No phone tests in I.

### I24 checkpoint — source inspection
Inspected workflow, Gradle, manifest, DevelopmentUpdates, stable updater, ArtworkController, ThemeDownloadController and ThemeStore. Draft corrections 9824e62 (exact workflow path and allocated code validation; detached UI guard) and 20c675e (exact stable asset URL). Found four legacy artwork references (workflow, Gradle branding, Neon and legacy artwork downloader). New pinned ZIPs have different checksums/layout; do not blindly substitute. Independent theme inspection workflow 0e01bd9 on project-docs checks SHA-256, ZIP entries and manifests. Pending results and compatible migration; installer session lock and discovery pagination/rate limit review remain. No device testing yet. I24 estimated 35%.

### I24 — authoritative artwork decision
User confirms renamed GitHub artwork packages are authoritative and take precedence over conflicting legacy names, layouts and versions. Adapt app and build references to pinned GitHub Standard-Theme.zip and Neon-Theme.zip; preserve historical archives and existing installed user data. Validate manifests, asset mapping and checksums before integration. Do not revert artwork to satisfy old code.

### I24 artwork migration checkpoint
Run 48974303216 logs confirm Standard 8 backgrounds, 12 expressions, portrait and title; Neon 20 backgrounds, 20 expressions, title/startup/preview, 5 icons and sound. Both archive digests verified. Draft commits 97c1cb95, 2a6171b0, 0b4ecbb8, 6eb82c20 migrate Gradle branding, Neon downloader, Standard downloader and workflow to pinned GitHub ZIPs. Standard uses ThemeStore transactional installation; explicit artwork download selects Standard theme. Portrait mapping updated with calm fallback. Neon is test artwork as indicated by filenames. Remaining: readback, source-wide URL scan, installer concurrency, discovery limits and compatibility review. I24 estimated 50%; no device verification.

### I24 scope correction — update system only
User directs single objective development updates. Full artwork migration preserved on deferred-v24-artwork-migration at ab49d7ee; runtime artwork changes restored on V24 (344cc91, 3c9bcab). Keep build-only GitHub artwork dependency migration to avoid legacy external build dependency; revisit runtime migration in future cycle. Update audit corrections 44116ea and b5964f1 guard outstanding Android installer sessions; bounded release pagination (3 pages) and skip superseded candidates added. Remaining readback, rate-limit handling, version ordering and retention audit. I24 estimated 65%, M not started.

### I24 discovery audit
Readback confirmed exact workflow path, attempt/code formula, digest, package identity, signer, higher version and outstanding session guard in development path. Added automatic check cooldown (60 seconds), maximum 15 workflow checks per discovery and incomplete-result message; manual check remains available. Need verify stable guard/readback and new code; bounded search is recent 90 releases, not exhaustive. I24 estimated 75%. User prefers active-stage progress only.

### I24 installation audit checkpoint
Readback confirms both paths share BUSY and pending Android session guard, verify APK digest, package, signer and version, and use in-place PackageInstaller sessions. No data clearing in update paths inspected. Found reconnect callback bypassed cooldown; corrected and added final channel/version check immediately before development session commit. Device retention test remains M24. Version allocation ordering and stale branch eligibility still require inspection. I24 estimated 85%.

### I24 outdated build eligibility
Development updater now rejects semantic version downgrades even if CI versionCode is higher, requires draft branch version to match manifest versionName, and repeats semantic check at download start. Same-version newer test builds remain eligible. Remaining stable ordering, stale same-version commit ancestry and readback; estimated I24 90%. No device testing yet.

### I24 final source inspection
Version ordering reviewed: shared workflow code 100000+run_number*100+attempt, attempt <100, monotonic for new runs; reruns of older runs cannot supersede a higher installed code. Both stable and development paths reject semantic downgrades. Development candidates must match current draft head at discovery, download start and immediately before installer commit (d7dfb493); stable semantic guard 77298b5b. Readback confirmed guards. Strict head policy means wait for newest commit to build rather than install stale candidate. Source inspection complete; I24 100%, M24 compilation and device retention tests pending. Artwork runtime migration remains deferred. No additional scope.

### M24 — update-only build
Exact draft commit 77298b5b run 48975534148 completed compile, signing v2/v3, archive successfully. V24 versionCode 118001, APK 47404881 bytes, SHA256 9de9efea0f722c6531da8aff8db5e4e16853dfe0a9fac255e33613d230b59b25. Independent V23/V24 certificate and package comparison workflow verify-v24-apk.yml queued; device installation and retention tests pending. M24 estimated 40%. Do not uninstall existing app.

### M24 compatibility verified
Independent run 48975835926 completed successfully: downloaded exact V23 and V24 APKs, verified V24 SHA256, matching signing certificate and package nz.phoneapp, versionCode 118001/versionName 1.0.24, manifest commit. User offered direct archived APK for in-place installation. M24 70%; phone update and memory retention tests pending.

### V24 phone test — user report
Development channel visible after in-place V24 installation. APP-002 remains critical: when Sophie starts responding to speech, activity leaves foreground; user must reopen it. APP-001 remains critical: Sophie mute; text interaction also appears nonfunctional. Alba suspected by user, not confirmed. Record separately from update-only scope; no voice/text fixes authorized in V24. Memory retention not yet confirmed because conversation interaction is blocked. Actual development-to-development installation still unverified. M24 remains 70%.

### M24 second development build
Triggered update-only test build at e354f3b28fe516a8e5568f6c90ad589de1597d15 on draft-v1.0.24; source versionCode 36 (CI allocates actual higher code). No functional changes. Await signed archive and user in-app discovery/install test. M24 remains 70%.

### V24 phone acceptance / V25 scope
User confirms checking and installing the second development build through the in-app channel succeeded. Update-only goal accepted on phone; M24 complete for updater functionality. Memory retention remains unconfirmed, and existing conversation/voice issues remain deferred. V25 user-defined scope strictly aesthetics: avatar visibility/appearance, title artwork, aligned theme previews, button styling, visual layout. Preserve functionality, settings and memory; no AI, speech or conversation changes. Before implementation create dedicated V25 draft from explicitly approved baseline; reconcile V24 test commit e354f3b28fe516a8e5568f6c90ad589de1597d15 and deferred artwork branch without merging unrelated changes. No V25 implementation yet.

### V25 avatar visual requirement
User specifies animated avatar positioned immediately above the conversation text input box. Include in aesthetics-only scope: visible avatar, existing expression/animation assets and consistent placement across themes; no changes to speech/AI logic. Verify on phone during M25. Animation implementation details to be decided during P25.


### P25 — planning started (13 December 2026 NZ)
Verified V24 draft head e354f3b28fe516a8e5568f6c90ad589de1597d15, successful CI run 48976587667 (run 181 attempt 1; calculated code 118101, APK manifest readback pending), user accepted in-app install. Stable main remains V23 build-34. Created draft-v1.0.25 from exact V24 head before source changes. V25 aesthetics only: P25-01 animated avatar immediately above text input, both themes and fallback (APP-005); P25-02 title branding; P25-03 equal full-interface theme previews (APP-003); P25-04 aligned chat buttons and consistent layout (APP-004); P25-05 reconcile pinned Standard/Neon assets and deferred artwork migration selectively, preserve installed data; P25-06 visual device acceptance and regression checks of existing updater, voice/chat and memory without changing their logic. Review A03/A04/A10/A11/A12/A13/A35/A38/A52 for visual relevance only; all unrelated findings remain open. No source changes or publication. P25 remains open pending full document review, source/asset mapping, exact archive readback and checkpoint tag. GitHub only storage per latest policy.


### P25 — visual specification confirmed
User confirms obsolete artwork download code must be corrected; reuse existing pinned GitHub Standard and Neon ZIPs, no new artwork. Avatar belongs to the composer/text input area, immediately above one corner (upper-left proposed default), not the conversation header. Keep existing expression-driven crossfades, preserve aspect ratio and calm fallback; avoid obscuring text, keyboard or send control. MainActivity: relocate portrait from header to composer container, preserve existing speech-state reader and listeners; use consistent accessible close/send sizing and theme styling. ThemePreviewController: equal uncropped full-interface previews, cache/offline fallback, remove obsolete preview sources only when verified replacements exist. ArtworkController and ThemeDownloadController: selectively recover deferred pinned GitHub ZIP migration, preserve transactional ThemeStore installation and installed data; no wholesale branch merge. Title: use existing approved branding at top. Acceptance: both themes, visible animated avatar above input, keyboard and small-screen layout, aligned previews and controls, offline cached artwork, existing updater and voice/text behavior unchanged. No new tasks or unrelated audit repairs without user approval. Planning source mapping reviewed; full document read and permanent checkpoint verification still pending. No app code changes yet.


### P25 planning closure / R25 entry
Approved aesthetics-only scope locked. Prior documentation checkpoint 0a4e02e77246b1164fd52f29d9de46e81cafeab0 retrieved all five files; archive run 48978017692 succeeded, artifact 16617249870 has SHA256 metadata. Archive bytes not independently unpacked. Stage marker automation added without deleting or moving existing tags. R25 begins only after stage marker verification. Existing artwork reused; upper-left composer avatar default, smooth existing expression transitions; no unrelated changes.


### R25 — implementation checkpoint (13 December 2026 NZ)
P25 immutable tag verified at bb6bc656eb5111aa2e604e5ac1dbbb9bc3e9141e. R25 draft source head bac04f0c27a45759f8ea2b832fcaf840180199b6. Implemented pinned Standard/Neon ZIP downloads, composer upper-left avatar relocation, existing animation preservation, aspect and fallback refinements, branding and control sizing, equal 1:2 portrait preview frames with center crop and missing-image fallback, manifest-based preview extraction and checksum-keyed offline cache. Removed superseded Neon build crop. Gallery entries remain explicit Standard/Neon; reusable reader supports package preview convention. Standard preview may be unavailable if archive lacks preview; fallback intentional. VersionName 1.0.25, base versionCode 37; CI effective code pending. Final scan of 32 Java/C++/XML/Gradle/workflow files found no Google Drive domain or name references. Original artwork and earlier checkpoints preserved. R25 implementation complete; I25 must inspect actual diff, resource references, package manifests, preview availability, control sizing and build configuration before Make. No publication.


### I25 — inspection checkpoint
R25 tag verified at 4b7ad5eb0fdb9b323406507027e95ee81d54676a. Compared V24 baseline with V25: five application files changed; voice, memory and updater source unchanged. Corrected animation fallback and Standard gallery installation (source head cdc63ddd755b0811f8429b5e0875abcdab5e0f39). Verified pinned ZIP central directories directly: Standard 3294931 bytes, eight backgrounds, 12 expression images plus portrait and title, no preview; Neon 441810 bytes, 20 backgrounds, 20 avatars, title/startup/branding/theme-preview.png, icons and sound. Standard missing-preview frame is accepted fallback; original ZIPs unchanged. Prior CI verified checksums; runtime readers enforce pinned hashes. Manifest contents not independently decompressed in this inspection; installation validation remains in ThemeStore and must be exercised in M25. Build config reviewed: versionName 1.0.25, base code 37, CI monotonic code, SDK35, Java17, Gradle8.9, existing permanent signing and archive workflow. No stable publication. I25 source inspection complete with noted limitations; M25 to verify exact signed candidate and device behavior.


### R25 reopened — approved visual corrections
P25 remains complete; R25 is incomplete and I25 requires repeat inspection. Preserve all existing immutable checkpoints and draft work. R25-07: expand title artwork to available width, preserve aspect ratio, remove duplicate subtitle where artwork contains it. R25-08: enumerate active theme manifest backgrounds, rotate every 10 seconds with one-second crossfade, pause while not visible/foreground, retain safe fallback and support future compatible themes. No unrelated changes. Next: implement on draft-v1.0.25, re-inspect, then M25 build and device verification. No publication authorized. Previous I25 checkpoint remains historical, not current approval.


### R25 visual corrections implemented
Commit 000a5d3a01b989b6d09e8283bc4d0e45d00b0b77 on draft-v1.0.25 implements R25-07 proportional full-width logo and existing subtitle visibility guard, and R25-08 active manifest background enumeration, sequential 10-second rotation, one-second crossfade, visibility/focus gating and bundled fallback. R25 implementation committed; readback, lifecycle/decoder review, checkpoint archival and repeat I25 inspection pending. No compilation, device test or publication claimed.


### R25 final source readback — current status
P25 complete. R25 source implementation and readback complete at exact draft head 000a5d3a01b989b6d09e8283bc4d0e45d00b0b77 (MainActivity blob 3d1161f9c698e5127e1ca1cd3c389ae4a38fd2ba). R25-07: MATCH_PARENT width, WRAP_CONTENT height, adjustViewBounds and FIT_CENTER; subtitle hidden when logo loads, fallback text retained. R25-08: active manifest background keys resolve through ArtworkController, sorted sequential cycle, 10-second target interval, 1000 ms crossfade, reset on theme reload and focus loss, bundled fallback. Timer still polls once per second; decoding occurs on UI thread; actual dimensions, smoothness, memory and battery untested. Prior P/R/I tags remain immutable; revised R checkpoint archive/tag verification pending, I25 repeat inspection pending. M25 and E25 not started. No unrelated changes or publication. Next: verify revised checkpoint archive/tag, inspect layout and lifecycle, then build only after inspection passes.


### R25 performance follow-up — open, not repair authorization
R25-PERF-01: slideshow polls every second even when hidden or unfocused; image rotation itself is gated. Inspect lifecycle cancellation and measure idle battery/CPU; consider scheduling only while visible. R25-PERF-02: background drawable decoding occurs on UI thread; measure frame drops, peak memory and battery on Galaxy A05; consider sampled off-thread decoding if warranted. Cross-reference A06/A11. Keep open until measured; no unrelated repair authorized.


### Revised I25 source inspection checkpoint
R25 closed for source scope: archive run 48981318919 succeeded; permanent tag docs-checkpoint-62823f9d80a539e45ef5e31d17c2591eaf0a3160 verified; artifact 16618689581 present (38970 bytes, not expired), archive bytes not independently extracted. I25 supplemental source inspection at 000a5d3a01b989b6d09e8283bc4d0e45d00b0b77: only MainActivity.java changed since prior I25; proportional title, theme reload, manifest resolver, sequential rotation and fallback paths reviewed. Actual title fit, subtitle artwork content, theme switching, image decoding, memory and battery remain device tests; performance follow-ups remain open. No compilation or publication yet. Revised I25 documentation archive verification pending; M25 build only after checkpoint. Earlier stage tags preserved.


### R25/I25 startup background amendment
User approved varied starting background. R25 reopened for this narrow aesthetic amendment; source committed at 3b4b0c48a97c66971795829143ef11f8db2b79e0. Select random active background on reload/start, excluding persisted previous starting key when multiple backgrounds exist; one-image theme remains valid. Sequential rotation continues from selected index. Repeat I25 readback and checkpoint required; test successive launches on device. No build or publication yet.


### Final I25 startup amendment inspection
Source diff and readback verified at 3b4b0c48a97c66971795829143ef11f8db2b79e0, MainActivity blob 532e4bccbdba5ff6a9daf8c38daab6673ecdfdd7. Only MainActivity startup selection changed; nonempty list guarded, previous key excluded when alternatives exist, selection persisted, rotation index aligned. Persistence is shared across themes and updates on artwork reload as well as launch; failed decode can retain prior artwork. Device tests remain mandatory. R25 implementation and I25 source review complete; final documentation archive/tag pending before M25. Performance concerns remain open. No build/publication yet.


R25-PERF-03 (open): failed background decode may retain prior artwork; persisted starting key currently records selection before successful decode. Test corrupt/missing image and theme reload; future improvement should persist only successful display and select another valid image on failure. No repair authorized for V25.


### V25 device retest — theme artwork recovered
User reports background rotation and correct Sophie avatar after visiting Themes; screenshot confirms desert scene and approved-style avatar. Missing/ inactive theme fallback is consistent with earlier symptoms, but exact initial cause and restart persistence remain unverified. Do not replace working artwork loader without evidence. Avatar placement, text clipping, button proportions, spacing and unwanted nighttime fallback remain open. Next R25 correction: avatar placement and conversation layout.


R25 device correction: avatar moved outside conversation, immediately above left edge, visibility follows conversation open/close; animation unchanged. Source commit 5e8906dbfbf161d3e06fd661ff7b2b5988435c00; device layout retest pending. Unwanted nighttime banner identified visually; bundled fallback filename suspected sophie-cyberpunk-banner.jpg, exact ZIP membership not verified. Preserve original archive; removal pending.


R25: removed obsolete bundled sophie-cyberpunk-banner.jpg and its MainActivity fallback reference; deletion commit 855d8811b95a5a2aa8803f8a26183eb99ca6c1f4. Prior commits preserve original. Binary visual match and Standard ZIP membership not independently verified; installed theme untouched. Verify missing-theme presentation and absence of unwanted image on device; no stable promotion.


User clarified generic cartoon avatar fallback must be removed. MainActivity no longer references anime_avatar; missing approved avatar leaves empty reserved space. Approved expressions retained. Commit 86f42ddc00a9204b93907199490007fb0c861dbf. Resource file itself retained pending reference audit; earlier bundled banner deletion is recoverable and visual identity unverified. Device retest pending.


R25 user request: add subtle translucent 1dp avatar frame with 3dp rounded corners, retain 64dp slot above conversation left edge. Frame stays visible with missing artwork whenever conversation open; hidden when conversation closed. Animation unchanged. Commit 1a0d582900b182b32850d6929ec61ad0a59b6064; build and device verification pending.


R25 expanded aesthetic scope by user: optional button.close/button.send/preview manifest slots auto-detected from root button-close.png, button-send.png, theme-preview.png; validated image dimensions. Close/send retain existing native actions and equal 48dp dimensions; foreground artwork replaces glyph with native fallback when absent. Gallery prefers installed preview for matching theme name; immutable remote ZIP references unchanged pending new archive. Source head 641931050bea7871f72a9fcd6b297079b82544e9. Test import, preview, theme switching, button actions, fallback and rendering; other controls not converted yet. Updated ZIP awaited; no stable publication.


V25 Standard theme replacement checkpoint: user supplied revised ZIP with close/send artwork and preview; corrected root-level archive locally verified by unzip -t, 4,007,152 bytes, SHA256 516b7f8cadae1f645c0e3778d4f35f9db12736a5b12f530fd1bf21ace626cc41. Existing artwork-library package remains active. Established 450000-byte part assembly procedure recovered from handover; GitHub create_blob accepts base64 but current tool bridge cannot pass local file bytes directly. Upload/reassembly not completed. Do not change pinned URL/checksum or promote V25 until remote archive verified. Preserve Neon and old Standard commit. Then build signed candidate and test gallery, both buttons, fallback, and offline reload.


### R25 / I25 dynamic gallery amendment
User approved discovery of all current and future compatible theme ZIPs. Three remote ZIP entries verified, New standard 4008378 bytes; internal validation pending. Draft commits 9708154f and f4269ffd implement dynamic catalog/cards, cached packages, Git blob identity and existing ThemeStore install. I25 lifecycle corrections 8a89826c and 075e2dad stop preview executor on activity destruction. Remaining inspection: cache growth, API directory limits, offline behavior, package contents and exact checkpoint archival. No build or publication yet. Preserve prior checkpoints.


### V25 testing / V26 handover preparation
Theme package verification run 49032836558 passed, including wrapped New Standard ZIP. Draft gallery normalization commit eae3f27f. User reports V25 installed; exact installed build/commit and device acceptance not yet confirmed. V26 objective: simplify busy interface, quarantine user-approved unnecessary features, remove dead/duplicate code and unused assets/dependencies, measure performance and APK size. Reuse existing quarantine/v23 structure. Mandatory Code Index and Quarantine Index: purpose, path, dependencies, entry points, status, original commit, restoration instructions and tests. Update indexes at every modification and PRIME checkpoint. Preserve data, essential functionality and prior builds. Create V26 draft only from verified accepted V25 baseline. No V26 implementation yet.


### P26 planning checkpoint — 2026-12-13
Owner accepted latest V25 test build; exact device code unverified. Baseline eae3f27fe562b6993e8403a6119c08e2b317943e; signed permanent archive source-run-49032783784-1, APK 47216385 bytes. Stable V23 unchanged. V26 draft created from baseline. Ten agreed items and dependency findings recorded at draft commit f5659080ae83405b5d53f1cf2a581c870707b843 in docs/P26-Change-Register.md, docs/Code-Index.md and docs/Quarantine-Index.md. Scope: redundant Settings theme download, compact brain/voice/language icons and confirmed clear-memory action, theme icon assets/fallback, title gap, indexes, performance, History UI quarantine, Theme button consolidation preserving unique actions, approved Sophie launcher icon. Preserve conversation memory, updater, signing, installed models, themes and prior builds. Full per-class audit and artwork binary upload remain open; no source changes, build or publication. Do not mark P26 fully passed until outstanding audit and immutable checkpoint verified.


### V26 P/R/I reconciliation
P26 planning archive run 49037330685 passed at 36bb60b5371e22bb14531623bec9fb74dfd3bf63. R26 draft includes compact settings, History quarantine (source and asset verified before removal), collapsed theme tools, launcher branding, title alignment and reduced polling/off-thread slideshow. I26 corrected theme icon manifest mapping, navigation icon mapping and 220 MiB target gallery cache. Draft indexes reconciled at e800bc8aa7fee5096363006be5fe3ff93ee5ef78. Custom theme PNG artwork not supplied; built-in fallback remains. Exact final R/I checkpoint and compilation/device tests outstanding. Preserve V25 and all prior builds; no stable publication.


### M26 build checkpoint
P26 archive run 49037330685 and R/I source archive run 49039295937 passed. Owner clarified compact settings icons are permanent Android resources independent of themes; missing ZIP icons no longer block V26. Launcher Gradle AWT import fix committed 164b7e7d. Latest draft c14c176ea03ae99dadaff4c76b0ed6265875d957, build run 49039513114. Device approval and development update availability not yet verified. Preserve V25 and stable channel.

## V27 transition — owner decision
V26 accepted for development continuation only; E26 explicitly skipped, do not publish. Preserve stable build-34 and all prior artifacts. V26 corrected source bf95cd51405155be260a9ef944438164e550423f, successful run 49042218638, artifact 16645309123; exact installed versionCode unconfirmed. P27: reconcile V26 source and outstanding checklist, create draft-v1.0.27 from accepted development baseline before implementation (not stale stable release). R27: diagnose speech-triggered background/exit via lifecycle/native logs, compare last working voice path, repair Alba and fallback, synchronize avatar. I27: inspect changes, signing, regressions and update-channel failure. M27: build exact inspected commit, archive and test repeated offline/Groq conversation, voice and avatar; preserve memory/models/themes. E27 only on explicit approval. Development release-list failure remains open; do not claim fixed. No unrelated redesign.


### P27 — owner scope restriction (13 December 2026 NZ)
V27 sole objective: repair Groq online conversation spoken-response failure, suspected at Alba TTS startup; speech recognition reportedly works. Verify Groq response receipt, Alba initialization/model integrity/native synthesis, threading and memory, audio focus/routing, activity lifecycle versus process crash, and safe existing voice fallback. Compare last working online voice path; gather privacy-safe diagnostics before selecting fix. Acceptance: repeated Groq speech conversations with audible Alba response, foreground retained, safe failure/fallback and no data loss. Offline brain, independent avatar work, development updater repair and unrelated redesign deferred, not closed. V27 draft created and verified identical to accepted V26 bf95cd51405155be260a9ef944438164e550423f; run 49042218638 build successful, artifact 16645309123 present; permanent archive and installed code not independently verified. P27 open; no app implementation, build or publication. E26 skipped; stable unchanged.


### P27 — approved repair plan
Historical reference: V16 draft uses AndroidSophieVoice directly; V17 merge 3f591f530236c48c880c431f673ca4c233439765 introduced Alba. V16 working device behavior is owner recollection, not independently verified. Current path Brain.online -> queueSpeech -> AlbaSophieVoice -> AlbaEngine (sherpa ONNX native) -> AudioTrack; Java Exception/LinkageError fallback cannot contain fatal native signals. Text visibility depends on speech progress. Plan: (1) preserve V26 and compare V16/V26 voice, recognition, Groq and lifecycle; (2) inspect model integrity, native dependencies, queue/cancellation, audio routing and lifecycle; (3) R27 add privacy-safe phase markers and Android TTS control path, obtain device exit evidence; (4) repair evidence-supported cause, consider separate synthesis process if native fatal failure confirmed; (5) ensure text remains available on speech failure, safe fallback and repeated conversations; (6) I27 inspect exact diff, signing and retention; (7) M27 archive exact signed test candidate, test Groq speech, Alba, fallback and foreground stability. No offline brain redesign, updater repair or independent avatar work. P27 remains open pending full document reconciliation, permanent archive verification and checkpoint. No app changes or publication.


### P27 diagnostic planning checkpoint
V26 CI job 150851095415 confirms signed v2/v3 APK and permanent archive source-run-49042218638-1; independent APK bytes and installed device code remain unverified. Source Gradle versionCode 38. Alba model validation structural only; sherpa-onnx 1.12.20; no explicit background instruction found in inspected MainActivity. V16 pre-Alba reference confirmed. Draft audit commit 3a569eacae612dfd980e059ba9e223c96caca43c. Diagnostic plan: phase markers without conversation content or keys, lifecycle/exit reason where supported, Android TTS control, text recovery; native process isolation only if warranted. No app changes yet. Archive/checkpoint verification pending.


### R27 — diagnostic implementation
Draft source checkpoint 203d29a317a89611379b15809f80fb997431a4c6: Groq response/text markers, Alba initialization/synthesis/playback and cancellation/fallback log markers, activity lifecycle and Android 11+ historical exit reason, reversible Android TTS settings switch (default Alba), Groq text displayed independently of speech progress. Version 1.0.27, base versionCode 39. No offline brain redesign or publication. Native fatal failure remains uncontained; compilation, device A/B test, accessible diagnostic collection, and root cause confirmation pending. R27 source implementation checkpoint; I27 must inspect exact diff and build readiness.


### Revised R27 / I27 diagnostic correction
Source 4ad3a1e10990d9af27c6713d66087342efeddc36 adds VoiceTrace.java, bounded persistent phase report and Settings copy dialog, Android fallback availability marker. Readback and diff inspected: only VoiceTrace, MainActivity, Brain and AlbaSophieVoice changed since prior R27. Synchronous preference writes intentionally retain pre-native-call evidence; UI latency and persistence need device testing. No conversation text or keys in report. Earlier R27 tag correctly points to documentation commit 836dd70f9b64744a0463e95a93b01b1a5ed56812; preserve it. Revised documentation archive and build readiness pending. Native root cause remains unknown. No publication.


### PRIME build ownership
Once owner authorizes M, assistant must initiate and verify CI using the existing draft push trigger or available dispatch, without asking owner to press Run workflow unless a genuine access/CI blocker remains. If needed commit a documentation-only build request on the inspected draft; preserve source and main-only publication guard. Record exact build commit and run; owner performs device testing and explicitly authorizes E.


### V27 updater repair — M27
Owner approved narrow repair after V26 development check/download failure. Source updater 78e34b8c80e63f3c5a969ed745c49b4504b37267 replaces 90-release scan with single channel manifest and run verification, progress and bounded retry/range resume; retains APK hash/package/cert/version checks. Workflow 3af3c24aa4fabb0b01f583d438f9a82b26d457a1 publishes pointer after signed archive; 38421b8cc1a4aa34f30ea73fb56ee4bf5e9c6600 serializes builds (GitHub may cancel superseded pending runs). M27 build triggered by push; compilation, public pointer and device update test pending. Stable publication prohibited. Manual bootstrap may be required. Voice diagnostics retained.


### V27 device diagnostic results
Owner confirms repaired V27 manually installed; in-app updater end-to-end still unverified. Groq recognition, written response and Android diagnostic voice work, app stays foreground with Android voice. Alba fails after alba_init_begin; screenshots show repeated previous_exit reason=5 status=6 (native crash/SIGABRT), subsequent activity_create, and another exit reason=1 status=255. Conversation survives restart. Investigate Alba initialization (native model/runtime/espeak), exact cause unconfirmed; keep Android fallback usable. Separate deferred UI issue: conversation opens at oldest message instead of scrolling to latest at bottom. Do not expand current Alba repair scope or publish stable. M27 repaired updater run 49048055722 passed compile/sign/archive/pointer, pointer digest matched archive; anonymous download not independently verified.


### V27 Alba corrective build
Device evidence isolated native initialization crash; Android control voice works. Compatible Sherpa-converted Alba download implemented in b5dfe9ae373b671ea0e848ee8505b56a7c3907df and 30e989494ea58c9e73b3a56e25db5c2005dc46e3. Legacy picker/import/token generation removed through 6a7247baf0dd9610b26f2a274eaf376759f7d070. Native initialization persistent crash-loop guard and reset on compatible reinstall through 2ee027969b8aaaaf70d1785d36963864e7c12c4d. First native crash still possible; no separate process isolation. Download uses upstream HTTPS main revision and size/config validation, not pinned hash; actual download and synthesis unverified. M27 run 49051068227 triggered; intermediate pending builds superseded. Test via repaired development updater, download compatible voice with Android control enabled, then disable control and test. No stable publication. Chat scrolling deferred.


## P28 handover — 13 December 2026 (supersedes earlier V27 pending status)
V27 owner confirms development updater installed corrective builds (slow download reported), compatible Alba downloaded and saved locally, and actual Alba speech works for the first time, but extremely quiet at maximum phone volume. CI success run 49053602997 matches source 966da6a613c8bf1e74e11b3273046ccbc51c4f9b. Owner authorizes V28 planning from this working baseline; draft-v1.0.28 created at that exact SHA before implementation. Stable publication not authorized; installed V27 reported, stable version and next unique Android versionCode require verification. Preserve all successful APK archives and local voice, Vosk, memory, brains, themes, signing and settings. V28 scope: reconcile every unresolved item in both canonical checklists by ID, prioritize Alba media audio routing, safe gain/normalization with clipping protection and adjustable volume; verify speaker/Bluetooth and offline playback without re-download. Fix conversation opening at oldest message (scroll to latest), investigate slow development update, verify progress/retries and integrity; carry forward first-native-crash isolation and pinned model hashes. Remove redundant code only after reference checks. Do not close findings without evidence; test regressions and preserve backups. No V28 implementation/build yet; review checklist statuses, version allocation and stable release before R28. PRIME-CHECKPOINT: v1.0.28-P


### P28 reconciliation — 13 December 2026 NZ (GitHub source inspection)
- Canonical project-docs document reconciliation inspected START-HERE, handbook, both checklists, Version Register; the five current canonical records retain the P28 handover. App branch documentation snapshots are stale: draft-v1.0.28 has old handbook, APP-001..007 table, A01..A54 audit, and Version Register ending at V24 proposed; do not replace canonical records with these stale copies or merge app code from project-docs.
- V28 draft verified identical to V27: draft-v1.0.27 = draft-v1.0.28 = 966da6a613c8bf1e74e11b3273046ccbc51c4f9b, compare identical/0 ahead/0 behind. This is the V27 accepted development baseline; no V28 app changes yet.
- Stable verified public release build-34 at main 1b20db50ba7a709e494fb3b53e5b663d196d33e2. Owner reports V27 installed, but exact installed build/code cannot be read remotely. V27 run 49053602997 (workflow run #309) successful and signed APK archived, source 966da6a. A subsequent draft-v1.0.28 run 49055213030 (#310) also succeeded at identical source, 47,470,706-byte archived APK; development-channel manifest points to that latter archive. These are historical build archives, NOT stable publication or V28 implementation. Source Gradle currently 1.0.27/versionCode 39; CI overrides with 100000+run_number*100+attempt, yielding 130901 for run #309 attempt 1 and 131001 for run #310 attempt 1. Future V28 code must exceed installed and latest channel code; do not assume device code.
- APP-001: partial owner acceptance—Alba actually speaks on phone with downloaded compatible model, but extremely quiet; open for volume and full regression. APP-002: native fatal crash previously observed, later Alba speech successful; no repeat stability proof, remain open. APP-003/004/005: V25/V26 visual implementation and owner feedback exist, but full two-theme phone acceptance incomplete; remain verification. APP-006 diagnostics implemented incrementally, device/security coverage incomplete; open. APP-007: owner reports opens at oldest conversation; source MainActivity adds TextWatcher-driven fullScroll on updates, but no initial-open scroll action; open and prioritize V28.
- A01..A54 retained; source-based findings are not automatically completed. Key V28 mappings: A07/A08/A15 Alba availability and queue/native cancellation; A14 Android fallback long speech; A06/A36 lifecycle; A38/A39/A46/A48/A53 legacy cleanup with reference tests; A43 missing pinned eSpeak/Sherpa runtime build hashes; A44/A45/A49/A50 build/archive/updater; A47/A54 secure memory/backup. Other IDs remain pending until explicitly inspected and tested. New P28 blockers: audio usage is USAGE_VOICE_COMMUNICATION in AlbaSophieVoice AudioTrack; samples simply clamp to ±1 and convert to PCM16 with no adjustable gain. Proposed R28: use media playback usage where compatible, bounded normalized gain/limiter with clipping protection and persisted user voice slider; verify speaker, Bluetooth and Android fallback on phone. Keep offline model files intact. Download uses GitHub releases and Range resume, bounded retries, and 64 KiB buffer; actual slow transfer root cause unknown—measure rather than assume. Development manifest/package/cert/hash checks must survive change.
- Preservation gates: all historical signed releases/tags and artwork; downloaded Alba/Vosk/GGUF, conversation memory, themes, signing, online Groq/offline brain, development updater and backups. App docs and Code/Quarantine indexes must be reconciled by reference before cleanup. Native first-crash isolation and model pinning still outstanding. No source build, device tests, stable publication or feature pass claimed. PRIME P28 source reconciliation documented; R28 gated by record synchronization and version allocation.


### P28 scope proposal checkpoint — 13 December 2026
See [P28 complete planning matrix](P28-Plan.md) for all 7 APP and all 54 Code audit IDs, classifications, core workstreams, acceptance tests and PRIME stage gates. Proposed focus: safe audible Alba media playback/volume, conversation latest-message scroll, development download performance, foreground/native stability, signed archive/security and only reference-verified cleanup. This is a planning proposal, not device acceptance or authorization for R28/M28/E28. Canonical project-docs authoritative; app-branch snapshots are older. No V28 implementation/source change or stable publication completed here.


### Permanent separate checklist retention rule (owner confirmed P28)
Maintain two independent living checklists: App (owner-observed device/UI behavior) and Code (source inspection, technical findings). For every version preserve separate version-specific snapshots of both, including open, completed, deferred items and evidence; retain immutable checkpoint references and never overwrite prior version snapshots. Cross-reference IDs without combining the checklists. At version close archive both separately and verify readback; historical gaps must be recorded rather than reconstructed as verified. P28 scope matrix is supplemental only, not a replacement.


- R28.01: Alba AudioTrack usage changed from VOICE_COMMUNICATION to MEDIA, retaining SPEECH content type. Source readback verified; compile and device routing pending. R28.02 gain/control pending.

- R28.02: bounded 0–300% PCM gain, default 200%, soft peak limiter and nonfinite sample guard; persisted preference and Settings SeekBar. Source readback verified at 53b88c505da53bbb224593abe5275fc71bc2c167; compile/device tests pending.

- R28.03: replaced focus-changing fullScroll with coalesced scrollTo, follow-latest on open and layout resize, manual upward scrolling suspends following until near bottom. Source verified; compile/device tests pending.

- R28.04: updater now reports bytes, throughput, ETA and separate verification/install stages; 256 KiB transfer buffers, identity encoding, elapsed download logging. Existing retry, digest and certificate checks retained. Source verified; actual speed improvement and root cause unproven.

- R28.05: persisted native synthesis crash-loop guard, reset on successful compatible model import; queued speech honors failure fallback, idempotent synchronized close and guarded reload/release. Source verified; native first-crash isolation not implemented, compile and device regression pending.

- R28.06 / A43,A44: bounded Sherpa and eSpeak downloads and eSpeak expanded bytes; explicit workflow-dispatch flags for development pointer and stable publication, branch/version match required. Source verified on draft only; trusted dependency digests remain outstanding, main workflow unchanged until authorized promotion. Automatic push builds still archive candidates but new draft workflow does not promote them. Compile/workflow tests pending.

- R28.07 / A05,A09,A29,A39: removed duplicate enable call, precompiled nine avatar regexes preserving priority and matching semantics, removed unused local speechQueued and glyphs array (single identifier occurrence in each class). Source readback verified. Other cleanup candidates A12/A38/A46/A48/A53 and preview fields retained pending full reference/behavior verification; A01/A21/A23 previously quarantined or absent. Compile/regression pending.

- R28.08: gallery preview FIT_CENTER in existing equal 1:2 frames, opaque background on successful preview, executor shutdown race guarded, theme sound lifecycle/error handling, hardware volume keys target media. Reviewed button refresh, avatar lookup and diagnostic export source; no artwork changes. Device regression and diagnostic export pending.

- R28.09 / A45,A47,A54: compare against V27 base 966da6a613c8bf1e74e11b3273046ccbc51c4f9b: 17 commits, 12 modified files, no removals; ConversationMemory, Vosk, native brain, ThemeStore and manifest unchanged; Brain diff only unused local removal; package ID unchanged. V27 archives 49053602997 and 49055213030 and stable build-34 APK assets present with GitHub SHA-256 metadata; first 100 releases contain 70 signed APK archive assets. Actual device preservation, full historical archive coverage and independent APK certificate/download verification pending. Private encrypted online memory backup not implemented.

## R28 implementation checkpoint
Source head `d68e023ee424ac54881e1ff8ebff31a3e8f4963b`, V27 base `966da6a613c8bf1e74e11b3273046ccbc51c4f9b`; 17 commits, 12 modified files, no deletions. R28.01–09 source changes and preservation review recorded; R28.10 source comparison and separate checklist snapshots. Automatic CI run 49056833034 pending at checkpoint; earlier runs cancelled or in progress. No stable authorization. I28 must inspect full diff, compile outcome, signing, manifest, archive, scroll, voice gain, fallback and preservation; device acceptance remains pending. Outstanding: trusted dependency/model digests, first native crash isolation, private cloud memory backup, uncertain legacy cleanup, historical archive completeness, slide update (source not located). No claim of full checklist closure. Separate snapshots: `docs/checkpoints/V28/R28-Checklist-App.md` and `docs/checkpoints/V28/R28-Checklist-Code.md`.

## I28 source inspection result
Reviewed all 12 changed-file diffs across R28. Gradle limits confirmed present (250 MiB Sherpa, 50 MiB eSpeak archive, 150 MiB expanded); dependency hashes still absent. Media gain bounded 0–300%, soft limiter < full scale; phone loudness unverified. Scroll follow logic may disable following during layout-driven upward movement; test keyboard and reopen. Native synthesis guard can trigger after OS kill and currently requires reimport; first native crash remains possible. Update speed improvement unmeasured; digest, package, certificate and version checks retained. Draft publication gates verified in source; main workflow remains unchanged and must not be merged/pushed without authorization. No files removed. All 61 checklist IDs accounted for in preliminary reconciliation, not all independently re-audited. CI 49056833034: source checkpoint, anonymous artwork download and signing credential validation passed; compilation running, APK signing/archive not yet verified. Source inspection complete; build verification pending. No stable publication.

### V29 owner priority — incremental development updates
Owner explicitly prioritizes incremental APK delivery in V29. Within existing PRIME M and performance checklist (no additional stages), investigate and implement exact-base signed APK binary patches, verify base hash, reconstructed target SHA-256, package, signing certificate and increasing versionCode before installation; retain automatic full APK fallback and archived builds. Measure patch size and end-to-end update time against full download; preserve all local data. V28 delivery and phone acceptance remain prerequisite; no V29 implementation yet.

### V28 acceptance / V29 handover (13 December 2026)
Owner reports Alba louder and all five requested device tests working well; exact installed version string still needs confirmation (owner initially said 29). V29 priorities: incremental signed APK updates with full fallback, approved chat layout (remove heading, thin transcript frame, compact upper-right controls, larger avatar left of input), idle avatar eyes open with subtle continuous idle animation including natural intermittent blinking; preserve speaking/listening animations and avoid excess CPU/battery use. Approved mockup reference file_0000000094fc81fa9b06f4f01196183f (image not archived in repository). Automatic draft delivery restored on V28 commit 4431c1689531fa2ed4ff0b9e8195ea6576ef9d07; verify run 49057948997 and public manifest before closing V28. No stable authorization. Begin P29 by reconciling all five canonical documents and verified V28 baseline, then create dedicated draft-v1.0.29 before implementation. No extra PRIME stages.

CI run 49057948997 status: completed; conclusion: success.


## P29 commencement — 13 December 2026 (NZ)
Read START-HERE, master handover, separate canonical App and Code checklists, Version Register and P28 Plan; checked I28 inspection. V28 owner reports Alba louder and five tests working, but installed Android versionCode and exact phone APK are not remotely confirmed. Latest V28 source baseline **4431c1689531fa2ed4ff0b9e8195ea6576ef9d07**. M28 Actions run **49057948997** (#328) passed compile, sign, durable archive and development-pointer refresh. Signed archive **source-run-49057948997-1**, APK 47,487,090 bytes, SHA256 **28c2f388b3f02d2c2d3ccc0e1f904b4d4cebb2d2cf6b5bf4e785aa4698574892**; archived and public pointer manifest metadata digest both **76ec3ba921b61ff096b0206c3ba7018328fafd3a3836dd999b1e4ab0cee11513**. CI confirms public manifest/APK verification; direct outside-CI byte readback and device identity remain unverified. Stable remains build-34 on main 1b20db50ba7a709e494fb3b53e5b663d196d33e2.
Created **draft-v1.0.29** from accepted V28 source commit, verified identical before any app implementation. P29 plan/checkpoint is **docs/P29-Plan.md** on draft branch. Approved priorities: verified exact-base signed APK delta plus automatic full fallback; three-zone chat layout with thin transcript frame, compact upper-right controls and ~50% larger avatar at composer left; eyes-open calm idle with subtle low-CPU ongoing animation/natural blinks; preserve all prior speech/animation states, memory, models, themes, backup, signed archives and stable updater. P29 active, R29 not started, E29 prohibited without separate approval. Track App and Code checklists independently with version-specific snapshots; leave prior audit findings open unless independently proved. Missing approved mockup repository binary and exact installed build are recorded limitations.

V29 visual references saved in ChatGPT Library /Sophie/V29/ (Approved-chat-layout.png only). Folder: https://chatgpt.com/library/d/libdir_fde3_d-6b1e0e5592ac81918610389f957a58db_eb721dd8db488191967e422098c3296b . Use approved PNG for P29; binary images not in GitHub. V28 run 49057948997 completed successfully.

Owner final decision: mockup 3 (Approved-chat-layout.png) is the sole approved V29 visual reference. Earlier concepts moved to Library trash; no earlier mockup binaries were uploaded to GitHub. Idle eyes must be open despite the reference image.


### R29 progress — 13 December 2026 NZ
R29 source checkpoint draft-v1.0.29 at f2f28cde2c8f2e2b21fe24a30c054cd11d44c860; implementation underway, not final inspection. V28 remains accepted baseline; exact installed code unknown; source version still 1.0.28/code 40. Stable build-34 unchanged. CI 49062107755 passed synthetic delta tests and signed build; 49066498409 passed avatar source build. Later changes not yet verified. Actual V29 delivery, device tests and stable publication pending. No additional PRIME stages.
A10/A13 manifest cache and invalidation; A11/A35 sampled avatar decoding; A31 reduced diagnostic polling; A43 upstream release SHA256 pins for Sherpa/eSpeak. Source changes only, final compile and performance verification pending. SPD1 synthetic reconstruction passed; actual signed patch/public readback pending. Check nested theme ZIP installation, alias mapping, fallback and latest compile before delivery.

## V30 priority — APP-008/009
Investigate Alba first-audio latency and playback-synchronized progressive subtitles. Trace Brain streaming, synthesis queue and audio playback progress; evaluate short clause synthesis, preserve full history and text-only fallback. Test interruption and offline/online modes. Root cause unverified.


## V29 recovery — 13 December 2026 NZ
Owner reports immediate startup crash after V29 in-place update (APP-010); Android cache suggestion is not root-cause evidence. V29 rejected pending recovery; V30 suspended, APP-008/009 retained. Verified draft-v1.0.29 is 22 commits ahead of accepted V28 4431c1689531fa2ed4ff0b9e8195ea6576ef9d07, 12 changed files, no file deletions. Preserve all source, archives and local data. Reopen R29/I29/M29 for startup diagnosis, narrowly scoped correction, signed higher-versionCode recovery APK, public delivery verification and owner launch test. No uninstall, clear storage or stable promotion. Crash trace and exact installed code unavailable; fix and recovery build not yet verified.


### V30 approved memory synchronization (deferred until V29 recovery)
Owner requests local-first conversation memory with automatic encrypted backup and synchronization when online, using a private GitHub repository only. Restore/merge without overwriting newer conversations; protect credentials and encryption keys, handle offline changes and verify recovery. Cross-reference A47/A54; implementation and device tests pending. Never upload plaintext memory to public PHONE-APP.


### V29 recovery rejected — owner device test
Signed recovery run 49069303942 (commit 5dfa2bea0c1be60860b79898ba10053226838a84) compiled and archived, but development manifest refresh failed. Owner manually installed newest build and reports immediate crash after update and on reopening; Android suggests clearing cache. APP-010 remains open; root cause unconfirmed. Preserve all data and V29 source. Proposed next recovery: known-good V28 source with strictly higher signed build code; V30 suspended until owner acceptance.


## Revised V29 — owner approved incremental updates only
Recovery 2 also crashed on owner device. Preserve rejected source at archive/v29-rejected-recovery2 (689606c6bc76aae6bd0dace63818eb5efd8352e6). Restore accepted V28 baseline 4431c1689531fa2ed4ff0b9e8195ea6576ef9d07; revised draft head a8024a365e963730f369a5ce509884b7cd25aaa5 differs only in five updater/test/workflow files. Original artwork pin restored; public manifest verification retries added. All visual/cache changes deferred. APP-010 remains open until device launch succeeds. V30 suspended; no stable promotion. CI 49071730560 pending; source version bump, signed delivery and device tests pending. Full APK bootstrap required for crashed app; subsequent exact-base delta with full fallback.


## V29 incremental aesthetic checkpoints — 13 December 2026
Revised V29 signed bootstrap 5ee71d6073937433e65bdb33d762037a66ca5666, run 49071967880 passed; owner confirms launch works (APP-010 startup symptom resolved on tested build; cause unknown). V29.2 heading removed, owner confirms; V29.3 840316ee699be7d23b77be8a4e5efb7ffce75572 run 49073764185 passed; V29.4 5f48335a3e91fcdfcff6790d67046b827fbc950a run 49073927054 passed, owner reports expanded chat and working app, exact installed code unconfirmed. V29.5 ebbfed302c11778e524d5548e3533a1bfb426c22 run 49074437148 failed; transcript variable collision corrected in 90bd8ba934014426ac3e0e55a207ccf87c43c38a run 49075249283 passed. V29.6 final candidate 60dec86ae1df92f01f3f57545ba1874395fe7d16 run 49075623911 in progress. Owner-approved scope: keyboard-focused layout, multiline IME send, hide redundant send button, independent floating avatar drag/pinch 48–220dp, persist position/size, reset, hide while typing. Existing artwork and animation retained. Source version 1.0.29/code41; CI assigns actual code. Incremental download versus full fallback not yet confirmed on device. PRIME planning verbally approved, implementation committed before documented P/I; record retrospectively, do not backdate or claim inspection complete. Automatic draft build triggered; no stable approval. V30 memory/voice and deferred audit work retained. Build-speed optimization deferred to final phase only if measured benefit substantial. Slides and immutable checkpoint tags outstanding.
Inspection pending: overlay touch pass-through, bounds, gesture handling, IME action, layout restoration, tab visibility, lifecycle and exact-base delta verification. Do not close other audit IDs.


### V29 incremental delivery correction
Owner reports previous two incremental downloads worked; offered build 136401 requests full APK. Installed code unknown. Existing single-base patch limitation confirmed in source, exact device fallback cause not verified. Approved correction: 94ad985fd7c6c1c0b9d29a9dc01807dbb1ace5d3 updater selects matching base and shows installed code; 8f651d3cc1e7dc6a75e84393c290c8f15ff47664 CI generates up to six extra verified patches. Legacy updater still reads only primary delta, so bootstrap may require full APK. CI and device acceptance pending; no stable promotion. No aesthetic changes in this correction.


### V29 build 136801 — owner acceptance (2026-12-13)
CI run 49076685441, source 5dfda2ee768f109897141136ee88e6071f2bd5dd, succeeded. Archive and development manifest digest match (91aafbbd2a82baed6213ad394be7be19e357d260c415af1e7c40ddeee87f480d); seven patches archived. Owner reports successful incremental update, memory and voice working, keyboard Send and expanded conversation space working, avatar movement and resizing working. Avatar position/size persistence after restart remains untested. Exact installed versionCode and transferred patch byte count not independently verified. Stable promotion not authorized.


### V29 owner acceptance — 2026-12-13
Corrected multi-base development build run 49076685441, commit 5dfda2ee768f109897141136ee88e6071f2bd5dd, CI success; archived APK 47,487,090 bytes, SHA-256 3898e578db8715089507202aa467af043ace937a0d947148cea1328793f64a52. Seven patches archived; development manifest digest matches archive. Owner confirms incremental installation, memory and voice working, keyboard send and expanded typing space working, floating avatar drag/resize and restart persistence working. V29 device acceptance complete. Exact installed code and patch byte count not independently read from device. Stable promotion not authorized; V30 implementation not started. Remaining unrelated checklist items and formal checkpoint/index reconciliation carry forward.


### V30 owner direction — 2026-12-13
Following V29 device acceptance, prioritize natural idle blinking/open eyes and subtle breathing, streaming response speech beginning with the first meaningful phrase while generation continues, subtitles synchronized to actual playback (not generation speed), listening/thinking/speaking avatar transitions, and interruption cancellation of queued speech/subtitles. Retain full conversation history, offline/online compatibility and existing fallback behavior. Measure first-audio latency and synchronization on device; exact word timing depends on synthesis/playback capabilities. Include previously approved secure encrypted memory backup and remaining checklist reconciliation. Recover approved artwork safely without reintroducing rejected V29 startup changes. Planning only; no V30 implementation or stable promotion authorized by this record.


### P30 — owner scope approval
Owner explicitly approved all ten P30 scope items: first-audio latency, playback-synchronized subtitles, natural blinking, subtle breathing, avatar state transitions, interruption, encrypted private memory backup, remaining App checklist, all 54 Code findings review, and V29 preservation including incremental updates. Accepted baseline 5dfda2ee768f109897141136ee88e6071f2bd5dd; draft-v1.0.30. Planning documents and separate snapshots committed at 95f6a00e2a4840c762b1aa26666b50addc6cda7f. No application changes authorized before immutable P checkpoint verification. Historical gaps retained; no stable promotion. Private backup authentication and recovery design require verification before real data upload.


### R30 avatar implementation — 13 December 2026
Natural idle blink source commit 09c5e3cc34e2089371d4ebf0e601d91fe3f486c1: calm/half/full/half/calm, randomized intervals, compatible manifest aliases and two-frame fallback. Actual Standard ZIP internal names and three-frame device playback not independently verified. Breathing source commit 88532ef93cc7e4a25cd5f088ccc378243da58b07: foreground idle vertical scale up to 1.016 over 4.4 seconds, suppressed during typing and active states, respects animator setting on API26+. Measured layout and persisted avatar position/size unchanged. Compilation, theme switching, motion smoothness, lifecycle and battery tests pending; no acceptance or stable promotion. Next: avatar state transition responsiveness. Retain all existing checklist IDs.


### R30 avatar state transitions
Source commit 233fda4d68ec79abeb81f6d3a8f88a52973c4372 removes six-second minimum expression hold and 1.8-second state debounce; foreground checks every 150 ms, background checks every 1000 ms, state changes crossfade over 180 ms. Existing themes, floating avatar settings and blink/breathing code retained. Compilation, rapid state transitions, focus recovery, CPU and phone acceptance pending. Next R30 task: speech interruption and cancellation. No stable promotion.


### R30 owner scope freeze — 13 December 2026 NZ
Speech interruption source commits 74a0505221fb7afc59bfab57de662c0b5cf119c7 and 4068e3efd264cdfc790062e20da2daf1bad85073 invalidate cancelled Alba queue counts, guard playback/fallback against stale epochs, and cancel prior response before microphone permission/model setup. Native synthesis already running may finish before later queued work; hands-free automatic barge-in during active speech remains unverified and is not claimed fixed. Owner explicitly requests no further feature implementation in V30 to isolate regressions. Defer encrypted private memory backup/sync and remaining unimplemented improvements to V31 (proposed 1.0.31), retaining all App and Code IDs and evidence; do not close deferred findings. Proceed with R30 reconciliation/checkpoint and I30 inspection of existing changes, only corrective fixes necessary for safe V30 testing, then M30 signed incremental development candidate after inspection. Preserve V29 data, updater, signing, themes, models and archives. No device acceptance or stable promotion. All 54 code findings remain subject to review; do not misrepresent incomplete audit as passed.


### R30 final owner-approved wake commands
R30 reopened for owner-requested Hello Sophie activation and Stop listening deactivation only. Source commits 2baeea002d3845b4a8a82a0ce0058056e22f5960, 2b1cbf85bab02f3a6c3b953944b1495157cf969b, 21c22233509e981ecec26a50dc1759d6677ad12f implement foreground local Vosk standby, exact normalized control phrases, switch to disable wake standby (default enabled with existing microphone permission), manual control, lifecycle stop/resume and local control phrase filtering before cloud transcription. Standby does not accumulate audio for cloud upload. Active conversation retains prior cloud recognition behavior. No closed-app wake detection. Automatic detection during playback, false triggers, battery consumption, permission and lifecycle behavior require testing; no device acceptance. Repeat R checkpoint and I30 before M30; no more features; V31 deferrals retained.


### I30 corrective source checkpoint and automatic draft CI
Exact source 2022abe789186c1ab356ba03dac3b68b5845e478, 19 commits ahead and 0 behind accepted V29 5dfda2ee768f109897141136ee88e6071f2bd5dd. Four Java files plus version metadata changed; no deletions; updater and signing unchanged. Inspection corrections 004b45a1f96b4cd2e0c5f0bde085261c119ee621 and 7fbdac2ba7a594667fee8fd62b1d034e9ff73271 isolate maintenance from microphone standby and allocate request 608. VersionName 1.0.30, base versionCode 42; actual CI code pending. Auto push CI run 49080580160 queued. This is source inspection progress, not confirmed build readiness or completed permanent I archive. Verify revised R/I immutable checkpoints, actual compile, signing, permanent archive and incremental delivery before device acceptance. Verify wake phrase accuracy, microphone lifecycle, interruptions, subtitle timing, theme frames, battery and V29 regression on phone. Encrypted backup and remaining audit work deferred to V31. No stable publication authorization.


### M30 initial owner device feedback — 13 December 2026 NZ
Owner confirms V30 updated on phone (exact installed versionCode and incremental/full path not yet reported). Speech and subtitles appear synchronized, calm idle face visible, spoken Stop listening cuts microphone conversation mode. Natural blinking not observed; Hello Sophie wake activation fails. Keep both defects open; investigate theme frame manifest/decoder and actual local standby recognition/permissions/status without assuming cause. Subtle breathing, avatar transitions, faster first audio, speaking interruption, restart/memory/settings and incremental delivery require further owner testing. No V30 acceptance or stable publication; corrective V30 candidate only, unrelated deferred V31 items retained.


### M30 additional owner device result — speech interruption
Owner confirms manual microphone-button interruption works, but speaking to Sophie during her response does not interrupt playback. Automatic voice barge-in failed; retain as an open V30.1 corrective item alongside natural blinking and Hello Sophie activation. Existing monitorSpeech defers microphone recognition while voice.isSpeaking() or send is disabled, a source-level candidate cause to verify. Correct with foreground-only recognition, echo rejection and cancellation guards; avoid self-interruption, unintended cloud audio and regressions. No device acceptance or stable promotion.


### M30 consolidated owner feedback — incremental delivery confirmed
Owner confirms V30 installed through incremental update, speech/subtitle synchronization, idle calm face, spoken Stop listening and manual microphone interruption work. Hello Sophie activation, automatic speech interruption and natural blinking fail. Breathing animation not visibly apparent; current implementation uses up to 1.6% vertical scale of existing art, no new breathing artwork was established. Treat breathing as unresolved visibility/implementation verification, not proven absent. Avatar state transitions and faster first speech remain unverified. V30.1 corrective scope: these four items only, preserve working behavior and incremental delivery. No unrelated V31 features, no stable publication. Exact installed versionCode remains unverified.


## End-of-day V30 checkpoint / V30.1 handover — 13 December 2026 NZ
Owner stopped work for the day; no further app source changes or builds authorized in this handover. Exact V30 draft source 2022abe789186c1ab356ba03dac3b68b5845e478. CI run 49080580160 (#388 attempt 1, offered code 138801) completed successfully: compile, signing, source checkpoint, permanent archive and development manifest refresh passed; stable publish skipped. Permanent release source-run-49080580160-1 contains signed APK 47,487,090 bytes, SHA256 ad8e54f03f82aeb1ce4c874341ed7417e7ac6f2dfb1085db51a21fc938fe73a9, seven patch assets (919,821 bytes each), manifest digest 9fa9e7b050373c38b534d716f9b6a28f7d44a86d8c3a1d1cf66741f8730feb11. GitHub metadata and CI checked; actual device versionCode and transferred patch bytes not independently read, APK bytes not independently extracted. Owner confirms incremental installation; speech/subtitle synchronization, idle calm face, Stop listening and manual microphone interruption work. Hello Sophie, automatic barge-in and natural blinking fail; breathing not visible. State transitions, first-audio latency and restart preservation not independently retested. V30 partially accepted only, not E30. Preserve V29 known-good baseline 5dfda2ee768f109897141136ee88e6071f2bd5dd and all archives. R and I tags verified at 54d53accadb576b91094dda1a8d6992a0af57fd2 and 1bb4df0a473757df5cee51afaa2501ee6b2b9e98 respectively; I document checkpoint tag verified. Next session begin P30.1, reconcile these records and live branch/channel, create dedicated corrective branch from exact tested V30 source before edits. Scope strictly four fixes: diagnose actual Standard ZIP manifest/frames and idle scheduling; visible breathing without new art unless approved; offline foreground wake phrase activation (recognition diagnostics, privacy); automatic speech interruption with echo safeguards and stale callback cancellation. Preserve working subtitle sync, voice, stop command, incremental updates, memory, models, themes, avatar settings and signing. Test each correction; no unrelated features. Encrypted backup and remaining audit items deferred to V31, retain all IDs. No new branch, code edits, build or stable publication in this handover. Historical documentation/index/slide gaps remain open if not verified.


## P30.1 — corrective source findings (13 December 2026 NZ)
- P30.1-01: Brain.startStandby / VoskInput: exact normalized hello sophie gate, foreground/permission/model readiness and retry path. Diagnose offline recognition and lifecycle; no standby cloud audio. Open.
- P30.1-02: Brain.monitorSpeech explicitly defers recognition while voice.isSpeaking() or send disabled. Plan local concurrent recognition with echo safeguards, single recorder ownership, epoch/callback cancellation and Alba/fallback playback stop. Open; cross-reference A08.
- P30.1-03: MainActivity frame lookup and blink scheduler depend on calm/full frames, optional half frame. Prior CI 49032836558 older Standard manifest lacks blink frames; pinned package integrity passed 49065678261, current frame mapping not verified. Latest library ZIP 4214111 bytes exceeds legacy 4 MiB downloader limit; actual active package unknown. Inspect current ZIP before edits; preserve original artwork. Open.
- P30.1-04: MainActivity idle scaleY 1.000–1.016, visibility/focus/typing and animator gates. Diagnose visibility, preserve measured layout and persisted avatar transform, respect reduced motion. Open.
- Baseline 2022abe789186c1ab356ba03dac3b68b5845e478; dedicated draft-v1.0.30.1 verified identical at creation. No app changes, build, or stable promotion. All unrelated findings retained and deferred to V31.


### P30.1 — sole Standard theme clarification
P30.1-03 technical amendment: identify authoritative Standard ZIP hash and manifest, inspect frame names and decoding, unify build/runtime/gallery references, accommodate verified package size with bounded validation, safely migrate obsolete active theme if necessary without deleting historical files. No obsolete theme fallback. Open; no source edits.


### P30.1 — Standard ZIP inventory verified
Direct base64 retrieval and ZIP central-directory inspection confirms current artwork-library/themes/Standard-Theme.zip blob f87971d0563f6a5dd79090424d4c8becd33afca6 (4214111 bytes) contains wrapped Standard-Theme/manifest.json, title, preview, close/send buttons, eight backgrounds, twelve facial expressions, default portrait, avatar-blink-half.jpg and avatar-blink-closed.jpg. Older pinned cbb47a928ac3a0a1dd3e44cc8511e4deb06860b9 ZIP blob 14a30634c30176e7a4cfe4c708cfc6fcc952925d lacks both blink files. Current full ZIP exceeds legacy 4 MiB limit; wrapper normalization and manifest alias mapping (blink-closed) require inspection. No new blink art required. Exact current manifest contents, decoded image validity, installed phone theme and all runtime references remain unverified. Preserve both packages; sole Standard support per owner. No source or artwork changes. P remains open.


### P30.1 — checkpoint and development channel reconciliation
Live project-docs head verified at b2f773f6b9009fdfdf3bf14607e186db2d829308; draft-v1.0.30.1 still equals V30 source 2022abe789186c1ab356ba03dac3b68b5845e478. Independent P30.1-amendment2 App and Code snapshot contents exactly match their respective canonical checklists at that checkpoint. Live development-channel manifest asset metadata (2633 bytes, SHA256 9fa9e7b050373c38b534d716f9b6a28f7d44a86d8c3a1d1cf66741f8730feb11) matches permanent source-run-49080580160-1 archive for V30 build 138801; signed APK and seven patch assets present. Direct manifest bytes and device installed code not independently checked. Owner reconfirmed existing Standard blinking art; use exact 4214111-byte package and correct references, no new art. Full historical review, actual ZIP manifest and runtime frame mapping, final independent snapshots and immutable P checkpoint remain open. All four corrective items and V31 deferrals retained. No application source changes, build or publication.


### R30.1 implementation checkpoint — pending build and device acceptance
Draft `draft-v1.0.30.1`: Standard ZIP offline migration and extensible approved-theme registry; blink-closed alias; 3.6% breathing; offline partial wake recognition/retry; barge-in with spoken-text echo guard. Source review corrected duplicate return (`b0eb91c62755da4948bd30a0c0a92e77a7778dfe`). All four are implemented, NOT accepted or compiled. Preserve existing checklist IDs/statuses, deferred V31 backup/audit scope, V30 baseline and stable channel. Next: verify build workflow and compile; test incremental install and all four behaviors. Gallery remains permanent and expandable. Theme fallback and runtime echo behavior require regression verification.


## Independent Codex audit — build 140901

Source: Codex (independent read-only audit, 13 Dec 2026), source commit `c0c7bce7d0382cd905b8108ea848e1525df6158d`. [Complete original report](audits/Sophie-Independent-Audit-1.0.31-140901.md), archived unchanged (blob `8df9d96dd3a0dd96e5beedc77b97d072b11e0bbb`). 32 findings: 15 High, 14 Medium, 3 Low, 0 Critical. CX-032 has High engineering priority despite Low runtime severity. Original A IDs are primary-assistant audit records; CX IDs are Codex records. The relationship column preserves Codex's own cross-references, not a new claim of independent verification. For overlaps, retain both source IDs and evidence but plan and close a single work item; related/new extensions require scope reconciliation. Existing statuses remain untouched; no implementation or release authorized. Consult linked report for evidence, complexity, regression risk, corrective recommendations and limitations. All entries are pending joint review, not necessarily new defects.

| Codex ID | Severity | Finding | Relationship to existing checklist (Codex assessment) | Integration status |
|---|---|---|---|---|
| [CX-001](audits/Sophie-Independent-Audit-1.0.31-140901.md#L82) | High | Confirmed installed base can disappear from coverage | Existing P30.1 permanent delivery requirement, independently confirmed. | Review pending |
| [CX-002](audits/Sophie-Independent-Audit-1.0.31-140901.md#L90) | High | Full APK download starts without separate consent | Existing P30.1 delivery requirement. | Review pending |
| [CX-003](audits/Sophie-Independent-Audit-1.0.31-140901.md#L98) | High | Promotion can succeed without required patches | Existing delivery direction, separate publication control from CX-001. | Review pending |
| [CX-004](audits/Sophie-Independent-Audit-1.0.31-140901.md#L106) | High | Previous channel comparison can be skipped | New, related to A44. | Review pending |
| [CX-005](audits/Sophie-Independent-Audit-1.0.31-140901.md#L114) | Medium | Historical repair still has write capability | Existing handover direction, related to A46. | Review pending |
| [CX-006](audits/Sophie-Independent-Audit-1.0.31-140901.md#L122) | Medium | Version allocation depends on workflow continuity | Extension of A44 and channel work. | Review pending |
| [CX-007](audits/Sophie-Independent-Audit-1.0.31-140901.md#L130) | Medium | Transfer accounting obscures fallback reasons | New diagnostic finding. | Review pending |
| [CX-008](audits/Sophie-Independent-Audit-1.0.31-140901.md#L138) | Medium | Stable and development installers duplicate operations | New consolidation recommendation related to A49/A50. | Review pending |
| [CX-009](audits/Sophie-Independent-Audit-1.0.31-140901.md#L148) | High | Alba serializes synthesis and playback | New, distinct from queued cancellation in A08. | Review pending |
| [CX-010](audits/Sophie-Independent-Audit-1.0.31-140901.md#L156) | High | Speech starts without a playable reserve | New. | Review pending |
| [CX-011](audits/Sophie-Independent-Audit-1.0.31-140901.md#L164) | High | Incomplete online replies enter normal memory | New, related to A26. | Review pending |
| [CX-012](audits/Sophie-Independent-Audit-1.0.31-140901.md#L172) | High | Genuine short interruptions can be discarded | New edge case extending A34 and P30.1. | Review pending |
| [CX-013](audits/Sophie-Independent-Audit-1.0.31-140901.md#L180) | Medium | Visible subtitle text serves as echo reference | New P30.1 interruption risk. | Review pending |
| [CX-014](audits/Sophie-Independent-Audit-1.0.31-140901.md#L188) | High | Recognition lifecycle can block the UI | A16, with additional wake-path analysis. | Review pending |
| [CX-015](audits/Sophie-Independent-Audit-1.0.31-140901.md#L196) | Medium | Continuous recognition recreates timed sessions | Related to A25, current mechanism differs. | Review pending |
| [CX-016](audits/Sophie-Independent-Audit-1.0.31-140901.md#L204) | High | Disabling cloud processing can leave an active session eligible | Specific new in-flight issue related to A18. | Review pending |
| [CX-017](audits/Sophie-Independent-Audit-1.0.31-140901.md#L212) | High | Offline prompts can exceed native token capacity | A28/A41 interaction. | Review pending |
| [CX-018](audits/Sophie-Independent-Audit-1.0.31-140901.md#L220) | Medium | Generation repeatedly converts the accumulated response | A27. | Review pending |
| [CX-019](audits/Sophie-Independent-Audit-1.0.31-140901.md#L228) | Medium | Voice selection repeatedly inspects model installation | A07/A15. | Review pending |
| [CX-020](audits/Sophie-Independent-Audit-1.0.31-140901.md#L238) | High | Fact changes erase unrelated history | A02. | Review pending |
| [CX-021](audits/Sophie-Independent-Audit-1.0.31-140901.md#L246) | High | Conversation protection and recovery policy is incomplete | A47/A54 and deferred encrypted backup. | Review pending |
| [CX-022](audits/Sophie-Independent-Audit-1.0.31-140901.md#L254) | Medium | Malformed history can be overwritten as empty | New corruption case related to A01. | Review pending |
| [CX-023](audits/Sophie-Independent-Audit-1.0.31-140901.md#L262) | Medium | Clear confirmation understates deletion scope | A30. | Review pending |
| [CX-024](audits/Sophie-Independent-Audit-1.0.31-140901.md#L270) | High | External binary inputs lack consistent digest verification | A43. | Review pending |
| [CX-025](audits/Sophie-Independent-Audit-1.0.31-140901.md#L280) | High | Startup migration and duplicate face decoding | A35 plus current Standard migration. | Review pending |
| [CX-026](audits/Sophie-Independent-Audit-1.0.31-140901.md#L288) | Medium | Theme lookups repeat manifest reads | A10/A13. | Review pending |
| [CX-027](audits/Sophie-Independent-Audit-1.0.31-140901.md#L296) | Medium | Native model remains resident after inference | A40. | Review pending |
| [CX-028](audits/Sophie-Independent-Audit-1.0.31-140901.md#L304) | Medium | Language and native assets dominate the package | New measured analysis related to A43 and storage discussions. | Review pending |
| [CX-029](audits/Sophie-Independent-Audit-1.0.31-140901.md#L314) | Medium | Hidden artwork continues scheduled work | A06/A36, partially addressed. | Review pending |
| [CX-030](audits/Sophie-Independent-Audit-1.0.31-140901.md#L322) | Low | Theme identity checks vary by entry point | New consistency recommendation extending P30.1. | Review pending |
| [CX-031](audits/Sophie-Independent-Audit-1.0.31-140901.md#L332) | Low | Preview state and concentrated activity responsibilities | A29 plus architectural observation. | Review pending |
| [CX-032](audits/Sophie-Independent-Audit-1.0.31-140901.md#L340) | Low runtime severity | Automated tests concentrate on patch reconstruction | New overall coverage assessment related to historical acceptance requirements. | Review pending |

**Review order proposed by Codex:** protect baseline; consolidate delivery (CX-001–007, 024); protect memory/privacy (011, 016, 020–023 and context budgeting 017); improve speech continuity (009, 010, 018, 019); validate recognition (012–015); optimize startup/resources (025–030); consolidate safely (008, 031); regression testing (032) throughout. Owner approval required before implementation. Preserve all working functionality and signed archives. Owner confirmed incremental installation of 140901 and blinking/breathing; report independently verified artifact reconstruction, not physical-device acceptance. Do not treat Codex device measurements as established.


### R32 Batch A — Codex implementation report received (14 December NZ)
[Archived report](checkpoints/V32/R32-Batch-A-Codex-Report.md), local-only commit c415b2a49a17c890acc5133104509d558b445cef from verified base c0c7bce7d0382cd905b8108ea848e1525df6158d. CX-001–004,006–007 and relevant A44/032: implementation reported, independent diff inspection pending; six local tests and syntax checks reported passed, not independently reproduced. CX-005/A46 historical workflow retirement deferred until replacement acceptance; CX-024/A43 dependency digests deferred until independent verification. Guarded promotion writer absent; Android compile, exact signed candidate reconstruction, public candidate verification and device acceptance pending. No findings closed. Remote draft-v1.0.32 still at baseline; latest stable build-34. Obtain complete local diff before I; do not push or dispatch build. No unrelated feature work.


## V32 Batch A — verified development publication (14 December 2026 NZ)
Owner-confirmed installed baseline remains V31 1.0.31/140901 (source c0c7bce7d0382cd905b8108ea848e1525df6158d, archive source-run-49101911046-1); recovery V30/138801 (source 2022abe789186c1ab356ba03dac3b68b5845e478, archive source-run-49080580160-1). Development now 1.0.32/141101, draft-v1.0.32 exact reviewed source eeb93c8541a807292ac58302a610743a405f7521. Build run 49148055713 (#411 attempt 1) succeeded including 10 delivery tests, compile/sign/archive; APK 51775673 bytes SHA256 728b30cea6b9c15b338e132e236dc377a4512d16066e54b838c09dd4d310e573; signer 9c82ba20ae605a7649880214148b40139191cd75e5b4f0694f7b190ecdf2ec12. Archive source-run-49148055713-1, release 480698192, original assets preserved.
Staging run 49150757230 succeeded, both public SPD1 paths reconstructed exact signed APK. 140901 patch phone-app.spd ID 875966981, 919874 bytes SHA256 02925c49aa6f85923f03011052a10ac08b7989156e3c5beca7cad9a06e4f4ada (98.22% smaller than full APK); recovery 138801 patch ID 875967172, 5311139 bytes SHA256 7ed62d55128e26e91667498d8bfe0825e3a3784ae49a778afba4d21d50575d35. Approved delivery manifest ID 875967410, 1124 bytes SHA256 76a89b802ab89d8bacc810f05d340730f5b7794137f09a1d05be843e9b561c21.
Owner dispatched promotion run 49153052088, attempt 1, completed success including fresh public reconstruction and one guarded pointer replacement. Development release 479974835 new build-manifest.json ID 876045352 matches approved size/digest; old asset 874299741 preserved as previous-874299741.json SHA256 3f8d893f7c927ee0345e6749af908ea360d66ad2c756bff96094b5c46811a6f7. Stable latest build-34 unchanged. Supervisor verified CI and API metadata, not independently downloaded binaries; live CI and Codex performed public byte verification.
Infrastructure: main d381bb5fb9aa9429ce9003f6130e16b646bd6534 registered stage-archive.yml (452594266), main 3241215b6ebd14d318a6cc05ba4f9b485f9bc4a1 registered promote-development.yml (452610637). Both manual only; 19 local staging/promotion tests reported passed. Legacy build 448947935 and p30-patch-repair 452196904 disabled manually; main push build removed, stable dispatch requires explicit publish_stable. Keep history. Canonical workflow requires new reviewed approval.json for future candidates, separate staging/promotion approval and exclusive writer window; non-atomic pointer replacement has preserved predecessor and freeze/recovery protocol. No automatic retries. Future build workflow re-enable only after review and authorization. No Android code added by staging/promotion infrastructure.
PRIME P/R/I/M/E complete for Batch A development delivery, device acceptance pending. User informed update is available; installation not assumed. Test incremental 920 KB route, installed 141101, persistence, voice, subtitle sync, wake/stop, interruption, blink/breathe, theme and geometry; full fallback consent now in V32 updater only, do not force unnecessary real full download. CX-001–004,006–007/A44/032 implemented with CI/public evidence; device behavior remains unverified. CX-005/A46 historical writer disabled, retirement/cleanup pending; CX-024/A43 dependency digest deferred. Memory/privacy and speech continuity next priorities, not yet implemented or approved. No stable promotion.


Owner acceptance — 14 December 2026 NZ: user reports app is up to date, has noticed nothing wrong apart from Sophie stuttering as usual. Treat as owner-reported V32 update success/broad acceptance in context of advertised 141101; exact installed build code and incremental transfer mode/bytes not explicitly confirmed. Individual retention, wake, interruption, subtitle, animation and fallback-consent tests not separately confirmed. Existing speech stutter remains open; no evidence of new regression. Prioritize speech continuity next, with memory/privacy findings retained, scope approval required. Do not advance protected installed policy until exact build identity confirmed.


## P33 — active planning, 14 December 2026 NZ
Owner authorized starting P33 for broad reliability/checklist remediation, speech continuity first. [P33 plan](P33-Plan.md). Draft-v1.0.33 created from V32 eeb93c8541a807292ac58302a610743a405f7521. Mandatory pre-R asset/dependency readiness and I33 independent Codex review of exact code, with corrections/recheck. Next: reconcile baseline/device identity, source paths and risks, asset inventory and separate checklist snapshots; then final P scope checkpoint. No R/build/promotion yet. Vehicle integration and encrypted backup deferred. All prior findings retained.


## P33 paused by owner — 14 December 2026 NZ
Owner requested a clean stop to Sophie development to work on something else. Resume only on explicit owner request, at the existing P33 planning checkpoint, not a new cycle. P remains in progress; R/I/M/E not started. Draft-v1.0.33 baseline eeb93c8541a807292ac58302a610743a405f7521; V32 development build 141101 broadly owner-accepted, exact installed identity and transfer mode still unconfirmed. Source mapping and asset metadata review completed; no new artwork identified. Actual asset/dependency binary verification remains open, including trusted Sherpa/eSpeak digests and Alba model provenance; obsolete ArtworkController URL and missing checksum enforcement remain findings, not fixes. See Current Handover readiness/source mapping checkpoint for exact paths, risks and evidence. Next authorized task on resume: focused source inspection and reconciliation of original A/CX and App checklist items, per-item risks and acceptance tests, separate checklist snapshots, complete asset readiness verification and final P scope approval before R. Speech continuity first; listening, memory/privacy, performance and safe security/dependency/theme/delivery/test cleanup remain candidate scope. Mandatory independent Codex review of exact implementation commit with correction/recheck before compilation/delivery; no implementation before required assets are verified. Vehicle tab/electronics and encrypted backup deferred. Preserve all historical records, installed models/memory, V32 signed archive and incremental delivery controls. No source changes, build, publication or new Codex assignment authorized during pause. On restart read START-HERE and Current Handover first, then only relevant sections; do not repeat completed mapping or load full history.
