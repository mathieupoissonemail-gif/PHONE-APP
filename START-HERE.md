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


### I25 — inspection checkpoint
R25 tag verified at 4b7ad5eb0fdb9b323406507027e95ee81d54676a. Compared V24 baseline with V25: five application files changed; voice, memory and updater source unchanged. Corrected animation fallback and Standard gallery installation (source head cdc63ddd755b0811f8429b5e0875abcdab5e0f39). Verified pinned ZIP central directories directly: Standard 3294931 bytes, eight backgrounds, 12 expression images plus portrait and title, no preview; Neon 441810 bytes, 20 backgrounds, 20 avatars, title/startup/branding/theme-preview.png, icons and sound. Standard missing-preview frame is accepted fallback; original ZIPs unchanged. Prior CI verified checksums; runtime readers enforce pinned hashes. Manifest contents not independently decompressed in this inspection; installation validation remains in ThemeStore and must be exercised in M25. Build config reviewed: versionName 1.0.25, base code 37, CI monotonic code, SDK35, Java17, Gradle8.9, existing permanent signing and archive workflow. No stable publication. I25 source inspection complete with noted limitations; M25 to verify exact signed candidate and device behavior.

PRIME-CHECKPOINT: v1.0.25-I


### R25 reopened — approved visual corrections
P25 remains complete; R25 is incomplete and I25 requires repeat inspection. Preserve all existing immutable checkpoints and draft work. R25-07: expand title artwork to available width, preserve aspect ratio, remove duplicate subtitle where artwork contains it. R25-08: enumerate active theme manifest backgrounds, rotate every 10 seconds with one-second crossfade, pause while not visible/foreground, retain safe fallback and support future compatible themes. No unrelated changes. Next: implement on draft-v1.0.25, re-inspect, then M25 build and device verification. No publication authorized. Previous I25 checkpoint remains historical, not current approval.


### R25 visual corrections implemented
Commit 000a5d3a01b989b6d09e8283bc4d0e45d00b0b77 on draft-v1.0.25 implements R25-07 proportional full-width logo and existing subtitle visibility guard, and R25-08 active manifest background enumeration, sequential 10-second rotation, one-second crossfade, visibility/focus gating and bundled fallback. R25 implementation committed; readback, lifecycle/decoder review, checkpoint archival and repeat I25 inspection pending. No compilation, device test or publication claimed.


### R25 final source readback — current status
P25 complete. R25 source implementation and readback complete at exact draft head 000a5d3a01b989b6d09e8283bc4d0e45d00b0b77 (MainActivity blob 3d1161f9c698e5127e1ca1cd3c389ae4a38fd2ba). R25-07: MATCH_PARENT width, WRAP_CONTENT height, adjustViewBounds and FIT_CENTER; subtitle hidden when logo loads, fallback text retained. R25-08: active manifest background keys resolve through ArtworkController, sorted sequential cycle, 10-second target interval, 1000 ms crossfade, reset on theme reload and focus loss, bundled fallback. Timer still polls once per second; decoding occurs on UI thread; actual dimensions, smoothness, memory and battery untested. Prior P/R/I tags remain immutable; revised R checkpoint archive/tag verification pending, I25 repeat inspection pending. M25 and E25 not started. No unrelated changes or publication. Next: verify revised checkpoint archive/tag, inspect layout and lifecycle, then build only after inspection passes.


### Revised I25 source inspection checkpoint
R25 closed for source scope: archive run 48981318919 succeeded; permanent tag docs-checkpoint-62823f9d80a539e45ef5e31d17c2591eaf0a3160 verified; artifact 16618689581 present (38970 bytes, not expired), archive bytes not independently extracted. I25 supplemental source inspection at 000a5d3a01b989b6d09e8283bc4d0e45d00b0b77: only MainActivity.java changed since prior I25; proportional title, theme reload, manifest resolver, sequential rotation and fallback paths reviewed. Actual title fit, subtitle artwork content, theme switching, image decoding, memory and battery remain device tests; performance follow-ups remain open. No compilation or publication yet. Revised I25 documentation archive verification pending; M25 build only after checkpoint. Earlier stage tags preserved.


### R25/I25 startup background amendment
User approved varied starting background. R25 reopened for this narrow aesthetic amendment; source committed at 3b4b0c48a97c66971795829143ef11f8db2b79e0. Select random active background on reload/start, excluding persisted previous starting key when multiple backgrounds exist; one-image theme remains valid. Sequential rotation continues from selected index. Repeat I25 readback and checkpoint required; test successive launches on device. No build or publication yet.


### Final I25 startup amendment inspection
Source diff and readback verified at 3b4b0c48a97c66971795829143ef11f8db2b79e0, MainActivity blob 532e4bccbdba5ff6a9daf8c38daab6673ecdfdd7. Only MainActivity startup selection changed; nonempty list guarded, previous key excluded when alternatives exist, selection persisted, rotation index aligned. Persistence is shared across themes and updates on artwork reload as well as launch; failed decode can retain prior artwork. Device tests remain mandatory. R25 implementation and I25 source review complete; final documentation archive/tag pending before M25. Performance concerns remain open. No build/publication yet.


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

PRIME-CHECKPOINT: v1.0.27-P


### R27 — diagnostic implementation
Draft source checkpoint 203d29a317a89611379b15809f80fb997431a4c6: Groq response/text markers, Alba initialization/synthesis/playback and cancellation/fallback log markers, activity lifecycle and Android 11+ historical exit reason, reversible Android TTS settings switch (default Alba), Groq text displayed independently of speech progress. Version 1.0.27, base versionCode 39. No offline brain redesign or publication. Native fatal failure remains uncontained; compilation, device A/B test, accessible diagnostic collection, and root cause confirmation pending. R27 source implementation checkpoint; I27 must inspect exact diff and build readiness.

PRIME-CHECKPOINT: v1.0.27-R


### Revised R27 / I27 diagnostic correction
Source 4ad3a1e10990d9af27c6713d66087342efeddc36 adds VoiceTrace.java, bounded persistent phase report and Settings copy dialog, Android fallback availability marker. Readback and diff inspected: only VoiceTrace, MainActivity, Brain and AlbaSophieVoice changed since prior R27. Synchronous preference writes intentionally retain pre-native-call evidence; UI latency and persistence need device testing. No conversation text or keys in report. Earlier R27 tag correctly points to documentation commit 836dd70f9b64744a0463e95a93b01b1a5ed56812; preserve it. Revised documentation archive and build readiness pending. Native root cause remains unknown. No publication.


### PRIME build ownership
Once owner authorizes M, assistant must initiate and verify CI using the existing draft push trigger or available dispatch, without asking owner to press Run workflow unless a genuine access/CI blocker remains. If needed commit a documentation-only build request on the inspected draft; preserve source and main-only publication guard. Record exact build commit and run; owner performs device testing and explicitly authorizes E.


### V27 updater repair — M27
Owner approved narrow repair after V26 development check/download failure. Source updater 78e34b8c80e63f3c5a969ed745c49b4504b37267 replaces 90-release scan with single channel manifest and run verification, progress and bounded retry/range resume; retains APK hash/package/cert/version checks. Workflow 3af3c24aa4fabb0b01f583d438f9a82b26d457a1 publishes pointer after signed archive; 38421b8cc1a4aa34f30ea73fb56ee4bf5e9c6600 serializes builds (GitHub may cancel superseded pending runs). M27 build triggered by push; compilation, public pointer and device update test pending. Stable publication prohibited. Manual bootstrap may be required. Voice diagnostics retained.


### V27 Alba corrective build
Device evidence isolated native initialization crash; Android control voice works. Compatible Sherpa-converted Alba download implemented in b5dfe9ae373b671ea0e848ee8505b56a7c3907df and 30e989494ea58c9e73b3a56e25db5c2005dc46e3. Legacy picker/import/token generation removed through 6a7247baf0dd9610b26f2a274eaf376759f7d070. Native initialization persistent crash-loop guard and reset on compatible reinstall through 2ee027969b8aaaaf70d1785d36963864e7c12c4d. First native crash still possible; no separate process isolation. Download uses upstream HTTPS main revision and size/config validation, not pinned hash; actual download and synthesis unverified. M27 run 49051068227 triggered; intermediate pending builds superseded. Test via repaired development updater, download compatible voice with Android control enabled, then disable control and test. No stable publication. Chat scrolling deferred.


## P28 handover — 13 December 2026 (supersedes earlier V27 pending status)
V27 owner confirms development updater installed corrective builds (slow download reported), compatible Alba downloaded and saved locally, and actual Alba speech works for the first time, but extremely quiet at maximum phone volume. CI success run 49053602997 matches source 966da6a613c8bf1e74e11b3273046ccbc51c4f9b. Owner authorizes V28 planning from this working baseline; draft-v1.0.28 created at that exact SHA before implementation. Stable publication not authorized; installed V27 reported, stable version and next unique Android versionCode require verification. Preserve all successful APK archives and local voice, Vosk, memory, brains, themes, signing and settings. V28 scope: reconcile every unresolved item in both canonical checklists by ID, prioritize Alba media audio routing, safe gain/normalization with clipping protection and adjustable volume; verify speaker/Bluetooth and offline playback without re-download. Fix conversation opening at oldest message (scroll to latest), investigate slow development update, verify progress/retries and integrity; carry forward first-native-crash isolation and pinned model hashes. Remove redundant code only after reference checks. Do not close findings without evidence; test regressions and preserve backups. No V28 implementation/build yet; review checklist statuses, version allocation and stable release before R28. PRIME-CHECKPOINT: v1.0.28-P
