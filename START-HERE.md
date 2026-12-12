# Sophie — permanent project entry point

Read [Master handover](docs/Sophie-master-handover.md), [Checklist Code](docs/Checklist-Code.md), [Checklist App](docs/Checklist-App.md), [Version Register](docs/Version-Register.md). Follow PRIME; verify live state; update documents at each stage. Never merge stale app source from this branch.

V23 build-34 published. V24 draft-v1.0.24 created from approved V23. P24 permanent build archive workflow committed; first execution pending. Carry both checklists forward.

Current: P25 started; draft-v1.0.25 created from user-accepted V24 development build. V25 aesthetics only. Stable remains V23. See four documents for scope and pending verification.


### P25 — visual specification confirmed
User confirms obsolete artwork download code must be corrected; reuse existing pinned GitHub Standard and Neon ZIPs, no new artwork. Avatar belongs to the composer/text input area, immediately above one corner (upper-left proposed default), not the conversation header. Keep existing expression-driven crossfades, preserve aspect ratio and calm fallback; avoid obscuring text, keyboard or send control. MainActivity: relocate portrait from header to composer container, preserve existing speech-state reader and listeners; use consistent accessible close/send sizing and theme styling. ThemePreviewController: equal uncropped full-interface previews, cache/offline fallback, remove obsolete preview sources only when verified replacements exist. ArtworkController and ThemeDownloadController: selectively recover deferred pinned GitHub ZIP migration, preserve transactional ThemeStore installation and installed data; no wholesale branch merge. Title: use existing approved branding at top. Acceptance: both themes, visible animated avatar above input, keyboard and small-screen layout, aligned previews and controls, offline cached artwork, existing updater and voice/text behavior unchanged. No new tasks or unrelated audit repairs without user approval. Planning source mapping reviewed; full document read and permanent checkpoint verification still pending. No app code changes yet.


### P25 planning closure / R25 entry
Approved aesthetics-only scope locked. Prior documentation checkpoint 0a4e02e77246b1164fd52f29d9de46e81cafeab0 retrieved all five files; archive run 48978017692 succeeded, artifact 16617249870 has SHA256 metadata. Archive bytes not independently unpacked. Stage marker automation added without deleting or moving existing tags. R25 begins only after stage marker verification. Existing artwork reused; upper-left composer avatar default, smooth existing expression transitions; no unrelated changes.

PRIME-CHECKPOINT: v1.0.25-P


### R25 — implementation checkpoint (13 December 2026 NZ)
P25 immutable tag verified at bb6bc656eb5111aa2e604e5ac1dbbb9bc3e9141e. R25 draft source head bac04f0c27a45759f8ea2b832fcaf840180199b6. Implemented pinned Standard/Neon ZIP downloads, composer upper-left avatar relocation, existing animation preservation, aspect and fallback refinements, branding and control sizing, equal 1:2 portrait preview frames with center crop and missing-image fallback, manifest-based preview extraction and checksum-keyed offline cache. Removed superseded Neon build crop. Gallery entries remain explicit Standard/Neon; reusable reader supports package preview convention. Standard preview may be unavailable if archive lacks preview; fallback intentional. VersionName 1.0.25, base versionCode 37; CI effective code pending. Final scan of 32 Java/C++/XML/Gradle/workflow files found no Google Drive domain or name references. Original artwork and earlier checkpoints preserved. R25 implementation complete; I25 must inspect actual diff, resource references, package manifests, preview availability, control sizing and build configuration before Make. No publication.

PRIME-CHECKPOINT: v1.0.25-R
