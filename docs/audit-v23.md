# V23 audit checklist — open findings, not repair authorization

Status: source inspection in progress; compilation and device tests pending. Preserve behavior until audit review. UNKNOWN means purpose or usage not established. Findings are hypotheses unless marked confirmed.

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
