# Code Index — V26

Baseline eae3f27fe562b6993e8403a6119c08e2b317943e. P26 initial inventory; purposes inferred from names, not yet verified by source audit. Consult before editing; update paths, entry points, dependencies, status and tests with every change and PRIME checkpoint. No feature removal without approval.

| Component / path (under app/src/main/java/nz/phoneapp/) | Provisional purpose | Entry points / dependencies | Status |
|---|---|---|---|
| MainActivity.java | UI and orchestration | Source audit pending | Active; retain pending review |
| AlbaEngine.java | Offline voice engine | Source audit pending | Active; retain pending review |
| AlbaImportController.java | Voice import | Source audit pending | Active; retain pending review |
| AlbaModelStore.java | Voice model storage | Source audit pending | Active; retain pending review |
| AlbaSophieVoice.java | Alba voice adapter | Source audit pending | Active; retain pending review |
| AlbaTokens.java | Voice token processing | Source audit pending | Active; retain pending review |
| ArtworkController.java | Artwork loading | Source audit pending | Active; retain pending review |
| AvatarExpression.java | Avatar expressions | Source audit pending | Active; retain pending review |
| Brain.java | AI bridge | Source audit pending | Active; retain pending review |
| ChatBubble.java | Chat display | Source audit pending | Active; retain pending review |
| ChatGlyph.java | Chat icon rendering | Source audit pending | Active; retain pending review |
| ConversationMemory.java | Conversation persistence | Source audit pending | Active; retain pending review |
| DevelopmentHistory.java | Build history | No remaining active source references | Quarantined; see Q26-001 |
| DevelopmentUpdates.java | Development updater | Source audit pending | Active; retain pending review |
| DiagnosticsController.java | Diagnostics | Source audit pending | Active; retain pending review |
| NeonTab.java | Tab rendering | Source audit pending | Active; retain pending review |
| SophieVoice.java | Voice output | Source audit pending | Active; retain pending review |
| ThemeDownloadController.java | Theme downloads | Source audit pending | Active; retain pending review |
| ThemeGallery.java | Theme discovery | Source audit pending | Active; retain pending review |
| ThemePresentation.java | Theme presentation | Source audit pending | Active; retain pending review |
| ThemePreviewController.java | Theme preview | Source audit pending | Active; retain pending review |
| ThemeStore.java | Theme storage | Source audit pending | Active; retain pending review |
| ThemeStyling.java | Theme styling | Source audit pending | Active; retain pending review |
| VoskInput.java | Offline recognition | Source audit pending | Active; retain pending review |
| WaveformView.java | Audio visualization | Source audit pending | Active; retain pending review |

## Other components
- app/src/main/cpp/brain.cpp and CMakeLists.txt — native AI; audit JNI and build dependencies.
- app/src/main/AndroidManifest.xml — permissions and Android entry points.
- app/build.gradle.kts, build.gradle.kts, settings.gradle.kts, gradle.properties — build and dependency configuration.
- app/src/main/assets/ and res/ — bundled resources; inventory references before pruning.
- .github/workflows/ — CI, signing, archive and update; preserve.
- quarantine/ — excluded source archive; see Quarantine-Index.md.

## Audit gates
Record exact callers, dependencies, resource references, data impact and regression tests before changing each component. Measure APK size against V25 47,216,385 bytes; runtime measurements pending.

## P26 verified dependency findings
MainActivity.java: navigation and gallery at lines 221–346; history populated at 766 by DevelopmentHistory.populate; home transcript uses Brain.memory.history at 605. ThemeGallery.install and ThemeDownloadController use online/import Button enabled state as mutual exclusion; replace with shared operation state before removing controls. Brain.clearMemory lines 141–175 clears saved conversations only, not model; retain confirmation and busy guard (502). MainActivity status polling 599, avatar 668, slideshow 697; lifecycle cleanup 775 onward. ThemeGallery caches ZIP by SHA without aggregate eviction; preserve offline installed themes and active operations. Remaining per-class dependency verification pending.

## Static reference audit batch 1
Name references only; not proof of runtime reachability.
- AlbaEngine: AlbaModelStore; 52 lines.
- AlbaImportController: AlbaModelStore, AlbaSophieVoice, Brain; 43 lines.
- AlbaModelStore: AlbaTokens; 87 lines.
- AlbaSophieVoice: AlbaEngine, AlbaModelStore, SophieVoice; 143 lines.
- AlbaTokens: no internal class names detected; 29 lines.
- ArtworkController: ThemeStore; 45 lines.
- AvatarExpression: no internal class names detected; 19 lines.

## Static reference audit batch 2
- Brain: AlbaSophieVoice, ConversationMemory, SophieVoice, VoskInput; 525 lines.
- ChatBubble: MainActivity; 29 lines.
- ChatGlyph: MainActivity; 33 lines.
- ConversationMemory: no internal class names detected; 141 lines.
- DevelopmentHistory: no internal class names detected; 42 lines.
- DevelopmentUpdates: MainActivity; 154 lines.
- DiagnosticsController: Brain; 38 lines.

## Static reference audit batch 3
- MainActivity: AlbaImportController, AlbaModelStore, AlbaSophieVoice, ArtworkController, AvatarExpression, Brain, ChatGlyph, DevelopmentHistory, DevelopmentUpdates, DiagnosticsController, NeonTab, ThemeDownloadController, ThemeGallery, ThemePresentation, ThemePreviewController, ThemeStore, ThemeStyling, WaveformView; 797 lines.
- NeonTab: MainActivity; 84 lines.
- SophieVoice: no internal class names detected; 150 lines.
- ThemeDownloadController: ThemeStore; 103 lines.
- ThemeGallery: ThemeStore; 108 lines.
- ThemePresentation: ThemeStore; 76 lines.

## Static reference audit batch 4
- ThemePreviewController: ThemeStore; 50 lines.
- ThemeStore: no internal class names detected; 169 lines.
- ThemeStyling: NeonTab, ThemeStore; 62 lines.
- VoskInput: no internal class names detected; 346 lines.
- WaveformView: MainActivity; 110 lines.
All 25 Java classes inventoried. Exact call-site and runtime checks required before quarantine.

## R26 active changes
- MainActivity: four compact controls delegate to Brain.pick, Brain.importSpeech, Brain.clearMemory and AlbaImportController via existing importAlba handler. Installation status uses existing model checks; temporary symbols pending theme artwork. Theme tools panel preserves existing controller locks. History navigation retired; Home transcript still uses ConversationMemory.


## R26 History quarantine completed
DevelopmentHistory.java and development-history.md archived verbatim at quarantine/v26/DevelopmentHistory.java.txt and quarantine/v26/development-history.md; readback matched before active copies removed (fe636b97, 20423b6c). Remaining 27 Java/XML/C++ source files scanned: no references to either retired component. ConversationMemory and DevelopmentUpdates unchanged. Restore files to original paths and V25 navigation/populate wiring from eae3f27f if approved; build and test home memory and updater during M26. No device verification yet.


## I26 reconciliation
P26 planning checkpoint run 49037330685 succeeded at 36bb60b5371e22bb14531623bec9fb74dfd3bf63. R26 History archive verified and active files removed. I26 fixes: manifest icon keys dda7542d/4a7aac53; gallery cache target 220 MiB 53668cf1; navigation mapping ac1369be/309b9e23. Existing themes use Android fallback until custom PNGs supplied; custom package artwork remains pending, not claimed complete. Compilation, device performance and launcher appearance remain M26 tests. Final R/I checkpoint pending. No stable publication.


## P27 voice-path audit
V16 pre-Alba reference uses AndroidSophieVoice; V17 introduced native Alba. V26 Brain.online -> queueSpeech -> AlbaSophieVoice.enqueue -> AlbaEngine.generate -> AudioTrack. Native fatal signals bypass Java fallback; model validation is structural, not inference validation. MainActivity has no explicit background instruction in inspected lifecycle references. V26 source code 38; CI archive step passed in run 49042218638, publication skipped; independent archive byte readback pending. Plan diagnostic phase markers, Android TTS control, exit evidence and text fallback before evidence-led repair. No source changes or quarantine.


### R27 — diagnostic implementation
Draft source checkpoint 203d29a317a89611379b15809f80fb997431a4c6: Groq response/text markers, Alba initialization/synthesis/playback and cancellation/fallback log markers, activity lifecycle and Android 11+ historical exit reason, reversible Android TTS settings switch (default Alba), Groq text displayed independently of speech progress. Version 1.0.27, base versionCode 39. No offline brain redesign or publication. Native fatal failure remains uncontained; compilation, device A/B test, accessible diagnostic collection, and root cause confirmation pending. R27 source implementation checkpoint; I27 must inspect exact diff and build readiness.


### Revised R27 / I27 diagnostic correction
Source 4ad3a1e10990d9af27c6713d66087342efeddc36 adds VoiceTrace.java, bounded persistent phase report and Settings copy dialog, Android fallback availability marker. Readback and diff inspected: only VoiceTrace, MainActivity, Brain and AlbaSophieVoice changed since prior R27. Synchronous preference writes intentionally retain pre-native-call evidence; UI latency and persistence need device testing. No conversation text or keys in report. Earlier R27 tag correctly points to documentation commit 836dd70f9b64744a0463e95a93b01b1a5ed56812; preserve it. Revised documentation archive and build readiness pending. Native root cause remains unknown. No publication.


M27 authorized: trigger signed diagnostic build via draft push. No application changes or stable publication.

## R29 changes
- scripts/create-apk-delta.py: SPD1 generator; scripts/ApkDeltaTest.java: reconstruction and rejection tests.
- ApkDelta.java: bounded verified reconstruction; DevelopmentUpdates.java: exact-base patch selection and full fallback.
- MainActivity.java: chat layout, avatar animation and sampled decoding, diagnostic polling.
- ArtworkController.java and ThemeStore.java: pinned Standard archive, sampled decode, manifest caching and optional blink aliases.
- app/build.gradle.kts: upstream Sherpa/eSpeak digest pins; build workflow: delta generation and public verification.
- Synthetic tests passed in run 49062107755; latest compile and device tests pending.
