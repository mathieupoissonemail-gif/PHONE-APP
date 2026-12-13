# Quarantine Index — V26

Use existing root quarantine/ only. Never compile quarantined source or bundle archived assets in APK. Consult before editing; update at every change and PRIME checkpoint. Obtain approval before removing functional features. Preserve originals and rollback instructions.

## Q23-001 — SophieMemory
- Archive: quarantine/v23/SophieMemory.java.txt
- Supporting record: quarantine/v23/README.md
- Version: V23; present in V25 baseline eae3f27fe562b6993e8403a6119c08e2b317943e.
- Original path, removal commit, reason, dependencies, assets and data impact: verify against existing README and history before restoration; not assumed.
- Restoration: inspect original source and history, reconcile with active ConversationMemory, restore only on dedicated draft after approval; test persistence, migration and voice/chat memory.
- Status: existing quarantine, no change.

## Required fields for every new entry
ID; feature; original paths; archive paths; version and exact source commit; reason and approval; dependencies and assets; data impact; exclusion verification; restoration steps; regression tests and results; status.

No V26 features quarantined yet.

## P26 planned entries (not yet quarantined)
Q26-001 History UI: MainActivity history container/navigation/populate, DevelopmentHistory.java, app/src/main/assets/development-history.md. Preserve Brain/ConversationMemory and DevelopmentUpdates. Restore from V25 baseline; test home transcript, memory and updater.
Q26-002 Theme redundant controls: MainActivity theme controls; retain unique refresh, URL download, ZIP import, previous/original restore via compact menu; replace shared Button locking before removal. Restore from V25; test all paths and concurrent install guard.
Q26-003 Oversized settings controls: preserve underlying actions and busy guards; archive replaced UI only. Test model/voice/language installation and confirmed memory clear.
Existing Q23-001 README confirms legacy memory unused at a9bc973, Brain uses ConversationMemory, no user data archived; incompatible turn schemas require review before restoration.

- Q26-001 implementation: removed History navigation and population call from MainActivity; original source retained at V25 baseline eae3f27fe562b6993e8403a6119c08e2b317943e. DevelopmentHistory class retained pending dependency and build checks. Home transcript and ConversationMemory unchanged. Restore original navigation, view and populate call if needed. Device tests pending.

- Q26-002: five theme controls moved into collapsed tools panel, not deleted; unique recovery/import actions retained.
- Q26-003: original large action buttons hidden, handlers retained; compact row delegates to original actions. Restore visibility and remove compact row to revert. Device tests pending.


## R26 History quarantine completed
DevelopmentHistory.java and development-history.md archived verbatim at quarantine/v26/DevelopmentHistory.java.txt and quarantine/v26/development-history.md; readback matched before active copies removed (fe636b97, 20423b6c). Remaining 27 Java/XML/C++ source files scanned: no references to either retired component. ConversationMemory and DevelopmentUpdates unchanged. Restore files to original paths and V25 navigation/populate wiring from eae3f27f if approved; build and test home memory and updater during M26. No device verification yet.


## I26 reconciliation
P26 planning checkpoint run 49037330685 succeeded at 36bb60b5371e22bb14531623bec9fb74dfd3bf63. R26 History archive verified and active files removed. I26 fixes: manifest icon keys dda7542d/4a7aac53; gallery cache target 220 MiB 53668cf1; navigation mapping ac1369be/309b9e23. Existing themes use Android fallback until custom PNGs supplied; custom package artwork remains pending, not claimed complete. Compilation, device performance and launcher appearance remain M26 tests. Final R/I checkpoint pending. No stable publication.

## V29 artwork quarantine
Artwork-library commit 17d3cdfeec1926d92dc373a4089a910f020776c4 moved prior Neon-Theme.zip, New standard-Theme.zip and Standard-Theme.zip into quarantine/V29/. No permanent deletion; immutable old pins remain accessible. Active Standard-Theme.zip SHA256 6bd9423018a4d6f8274d34f68e478993772118028bc70e0c9ef2eede4e1499d6. Older chunked Standard files retained. No new Java quarantine in R29.
