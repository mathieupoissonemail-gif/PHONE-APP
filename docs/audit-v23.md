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
