# V30 P-stage — separate App checklist snapshot
Date: 2026-12-13 NZ. Baseline: `5dfda2ee768f109897141136ee88e6071f2bd5dd`, accepted V29. Documentation snapshot; device claims reflect owner feedback, not new testing. Canonical source: project-docs/docs/Checklist-App.md. Preserve this file independently from Code checklist.

| ID | P30 classification | Evidence / acceptance / next action |
|---|---|---|
| APP-001 | Owner-accepted working in V29; regression test only | Alba and voice responded; preserve voice and fallback. |
| APP-002 | Owner-accepted foreground behavior in V29; regression test only | Earlier native startup/crash history; verify long sessions, interruptions, app focus. |
| APP-003 | Prior aesthetic fix; targeted recheck only | Equal theme previews; no new screenshot acceptance collected in P30. |
| APP-004 | Owner-accepted V29 layout/keyboard changes; regression test only | Keyboard Send, expanded composer and floating avatar working. |
| APP-005 | Owner-accepted visible movable/resizable avatar; theme-specific recheck | Verify both themes and expression fallback; do not infer all assets validated. |
| APP-006 | Open: diagnostics completeness | Inspect privacy-safe lifecycle, STT, AI, TTS, theme and resource reporting/export. |
| APP-007 | Earlier scrolling fix; targeted recheck only | V28 owner acceptance and V29 expanded composer; long transcript follow/scroll still verify. |
| APP-008 | Open; primary R30 scope | First audible phrase starts during generation when safe; measure first-audio latency across modes. |
| APP-009 | Open; primary R30 scope | Subtitles follow actual playback, correct pause/interruption, full history retained. |
| APP-010 | Owner-accepted resolved startup symptom on revised V29; root cause unknown | Retain rejected snapshots; cold start and update restart regression test. |
| V30-avatar | Open approved scope | Natural open-eye idle blink/breathing and listening/thinking/speaking transitions with low CPU. |
| V30-backup | Open approved scope | Local-first encrypted private GitHub backup/merge and verified restore; no plaintext leak. |

No blanket completion of historical IDs, no V30 build/device verification, no stable promotion.
