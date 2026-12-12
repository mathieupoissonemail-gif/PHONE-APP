# V26 change register

Living register: update after every decision, implementation and PRIME checkpoint; reconcile with Checklist-App, Checklist-Code, Version-Register and master handover. Baseline V25 eae3f27f; latest test build accepted by user, exact device code unverified.

| ID | Change | Status / acceptance |
|---|---|---|
| P26-01 | Remove redundant Settings theme download button; retain gallery download, preview, install and switching | User requested; verify parity before implementation |
| P26-02 | Replace oversized AI Brain, Voice and Language buttons with three compact icons at top, labels underneath showing installation/readiness; tap opens existing controls | User approved concept; not implemented |
| P26-03 | Fourth Clear Brain icon alongside other three; confirmation before destructive action; verify existing clear semantics and data scope | User requested; not implemented |
| P26-04 | Theme artwork: icon_brain.png, icon_voice.png, icon_language.png, icon_clear_brain.png in existing GitHub theme packages; built-in offline fallback; dynamic status colors | Proposed approach accepted for tracking; assets not uploaded |
| P26-05 | Reduce title-to-main-picture gap carried from V25 | Pending |
| P26-06 | Mandatory Code and Quarantine Indexes | Initial files committed; source dependency audit pending |
| P26-07 | Performance audit: hidden slideshow polling, UI-thread decoding, failed decode selection persistence, cache growth, background work | Pending measurement and inspection |
| P26-08 | Quarantine History tab UI and obsolete tab-specific code; audit unique controls and relocate essential functions; preserve conversation memory, data and development history/updater dependencies | User requested; source audit and restoration plan pending |
| P26-09 | Quarantine first five redundant Theme tab buttons after verifying image-based access provides equivalent functions | User proposed; parity audit pending |
| P26-10 | Extract existing brain artwork from Sophie title image for Android launcher icon; set launcher display name to Sophie; preserve application ID and signing; verify adaptive icon and launcher rendering | User confirmed design; artwork extraction and implementation pending |

Preserve essential functionality, memory, settings, installed models, signing, updater and previous builds. No application code changed yet. No new quarantine entries yet. Artwork concept is not a packaged asset.

## Launcher artwork approval
User approved second generated preview (blue brain, Sophie below). Exact preview saved in ChatGPT Library as /Sophie-V26-Launcher-Approved.png, file_0000000039d081fa82e1d9b1ba053140. GitHub binary upload and launcher resource integration pending. Use approved artwork, not a regenerated concept. P26 source dependency and parity audit still pending before R26.

## P26 audit checkpoint
Verified History tab is development history only; preserve home conversation transcript and updater. Theme controls are not all functionally redundant: retain refresh, direct URL, local ZIP, previous/original restore through compact access; shared button locks must be decoupled. Clear Brain currently means clear saved conversations, not delete AI model; retain confirmation. Identified status/portrait/slideshow polling, UI decoding and unbounded gallery ZIP cache. No source changes. Remaining: complete per-class audit, authoritative four-document reconciliation and immutable P26 checkpoint; approved artwork GitHub upload pending.

## R26 implementation log
- Base version 1.0.26 / 38 set.
- P26-01: legacy settings artwork retry/status hidden; gallery remains accessible. Verify recovery parity before deleting controller.
- P26-07: startup scene preference now saved only after successful decode. Other performance work pending.
- No build or device verification claimed.

- P26-08: History navigation removed; home memory retained; class quarantine pending.
- P26-09: five theme controls collapsed into Theme tools panel, preserving refresh, direct URL, ZIP import, previous and original restore and existing operation locks. Device validation pending.

- P26-02/03: compact action row committed; existing handlers and confirmation retained. Temporary glyphs and basic status colours; custom artwork and full state mapping pending.
- P26-07: hidden slideshow polling 5s, hidden portrait polling 2s; visible intervals unchanged. Decode threading and cache limits pending.


## R26 History quarantine completed
DevelopmentHistory.java and development-history.md archived verbatim at quarantine/v26/DevelopmentHistory.java.txt and quarantine/v26/development-history.md; readback matched before active copies removed (fe636b97, 20423b6c). Remaining 27 Java/XML/C++ source files scanned: no references to either retired component. ConversationMemory and DevelopmentUpdates unchanged. Restore files to original paths and V25 navigation/populate wiring from eae3f27f if approved; build and test home memory and updater during M26. No device verification yet.


## I26 reconciliation
P26 planning checkpoint run 49037330685 succeeded at 36bb60b5371e22bb14531623bec9fb74dfd3bf63. R26 History archive verified and active files removed. I26 fixes: manifest icon keys dda7542d/4a7aac53; gallery cache target 220 MiB 53668cf1; navigation mapping ac1369be/309b9e23. Existing themes use Android fallback until custom PNGs supplied; custom package artwork remains pending, not claimed complete. Compilation, device performance and launcher appearance remain M26 tests. Final R/I checkpoint pending. No stable publication.

## M26 owner clarification
Four compact settings icons are permanent app resources, not theme assets. Android built-in drawable icons are the initial permanent set; custom artwork can replace them centrally if supplied. Missing theme ZIP icons no longer block V26. Status colors and handlers retained.

## M26 phone testing feedback — corrections required before acceptance
- Add fifth permanent Groq online brain icon, separate from offline AI Brain, using existing online setup handler; show connection readiness rather than local model installation.
- Replace temporary Android icon artwork with approved neon preview artwork, independent of theme packages. Retain offline fallback.
- Restore per-control status badges and visible legend: green Installed, amber Installing, grey Not installed, red Error. Clear Brain shows availability and retains confirmation. Status must reflect actual state, not decorative placeholders.
- Device feedback: current artwork differs from preview; badges and legend missing. M26 acceptance remains open; no publication. Implement corrections, re-inspect and rebuild before device retest.

## M26 definitive visual acceptance reference
Owner reconfirmed original Sophie Settings screenshot (2026-12-13): dark navy rounded panel, gear/header, glowing blue divider, original neon brain/waveform/translation/broom artwork, vertical separators, white labels, outlined status pills with symbols, bottom four-state legend. Add only fifth Groq online brain control in matching style. Permanent app artwork independent of themes. Preserve actual state and existing handlers; no generic Android icons in normal display. Match reference visually on phone before acceptance. Artwork extraction/integration and corrected build remain pending.

## M26 device acceptance update
Owner reports title/spacing, main background and avatar working correctly on V26. Exact installed build code not supplied. Remaining: corrected five-control Settings panel with original permanent neon artwork and live status pills/legend; launcher icon/name; offline brain, Groq, voice and language controls; Clear Brain confirmation (cancel to preserve memory); theme tools and switching; home conversation history, updater and data preservation. Rebuild requested after Settings corrections; publication not authorized.

Owner confirms Android launcher icon and theme switching/restoration working. Brain tests deferred by owner, not passed. Five-button panel cannot be accepted until corrected build. Proceed with existing Settings corrections and rebuild; no publication.

## I26 targeted correction inspection
Uploaded five-icon ZIP blob 0beffb10f2ffe28ceb487bcd0ac6d462feea94b3 (207126 bytes). Gradle extraction 0d95fbbb and permanent asset loading d672b606 inspected. Five action mappings and legend present. Individual badges do not yet implement actual installing/error states; header/separators and visual parity not established. Automatic build 49041987614 in progress at inspection. I26 remains open; no publication.
