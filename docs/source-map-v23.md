# Sophie V23 source map

Draft 1.0.23 (34). Behavior-preserving restructuring from V22. Work in progress; not yet compile verified.

| Responsibility | Source |
|---|---|
| Activity lifecycle and screen assembly | MainActivity.java |
| AI orchestration | Brain.java |
| Native inference | app/src/main/cpp/brain.cpp |
| Alba voice | AlbaEngine.java, AlbaModelStore.java, AlbaSophieVoice.java, AlbaTokens.java |
| Voice output | SophieVoice.java |
| Offline recognition | VoskInput.java |
| Memory | ConversationMemory.java, SophieMemory.java |
| Theme storage | ThemeStore.java |
| Theme styling and icons | ThemeStyling.java |
| Theme sound and startup | ThemePresentation.java |
| Artwork loading | ArtworkController.java |
| Avatar expression | AvatarExpression.java |
| Diagnostic export | DiagnosticsController.java |
| Custom views | NeonTab.java, ChatGlyph.java, ChatBubble.java, WaveformView.java |
| Development history | DevelopmentHistory.java |

Java sources retain package nz.phoneapp to preserve existing references. Preserve unknown code and the V22 baseline. Remaining work: screen assembly and theme controls, formatting, review of references and build verification. Do not remove legacy paths merely because they appear unused.
