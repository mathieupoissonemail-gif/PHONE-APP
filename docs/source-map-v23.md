# Sophie V23 source map

Draft 1.0.23 (34), based on V22. Java package remains nz.phoneapp.

| Responsibility | Source |
|---|---|
| Activity lifecycle and screen assembly | MainActivity.java |
| AI orchestration | Brain.java |
| Native inference | app/src/main/cpp/brain.cpp |
| Alba voice | AlbaEngine.java, AlbaModelStore.java, AlbaSophieVoice.java, AlbaTokens.java |
| Alba import | AlbaImportController.java |
| Voice output | SophieVoice.java |
| Offline recognition | VoskInput.java |
| Memory | ConversationMemory.java (legacy SophieMemory archived in quarantine/v23) |
| Theme storage | ThemeStore.java |
| Theme styling and icons | ThemeStyling.java |
| Theme sound and startup | ThemePresentation.java |
| Theme ZIP installation | ThemeDownloadController.java |
| Gallery preview cache | ThemePreviewController.java |
| Artwork loading | ArtworkController.java |
| Avatar expression | AvatarExpression.java |
| Diagnostic export | DiagnosticsController.java |
| Custom views | NeonTab.java, ChatGlyph.java, ChatBubble.java, WaveformView.java |
| Development history | DevelopmentHistory.java |

Formatting passes compare non-whitespace lexical chunks before and after. Screen assembly remains in MainActivity to preserve existing callback lifetimes. No intentional feature removal. Build and runtime verification remain required. Preserve V22 and all draft checkpoints.
