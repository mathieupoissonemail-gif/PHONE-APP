# V30 handover preparation — pending V29 acceptance
Do not create V30 branch until exact accepted V29 source, signed delivery and owner device results are reconciled. Read START-HERE and all five canonical documents. Preserve separate App and Code checklists, prior builds and immutable checkpoints. No new PRIME stages.
## Proposed scope
Reconcile APP-001–007 with V28 acceptance and V29 phone results; do not repeat accepted fixes unless regression or unresolved evidence. APP-006 diagnostic completeness remains open. Verify V29 layout, avatar, theme, voice, scrolling and incremental updater.
Re-audit A01–A54 against accepted source; distinguish fixed, partial, open and verification-only. Prioritize A02/A24/A28/A40 memory and model integrity; A16/A18/A25 microphone lifecycle/privacy; A47/A54 backup and credential safety. Then remaining lifecycle, performance, theme, updater and cleanup findings by severity. A10/A13/A11/A35/A31/A43 V29 changes need targeted verification, not automatic closure. A11 startup and A31 Brain.metric are not fully addressed by avatar sampling and status polling alone.
No new features outside checklist scope without approval. Preserve existing memory, models, voices, artwork, signing and updater. GitHub only for project storage.
## Pending handover evidence
V29 candidate source 30e7b24bda0ddaf6b4e740c63c28d177fc78fe47, version 1.0.29 base code 41; actual CI code, run, archive, public pointer, installed version and owner acceptance pending. Stable unchanged. Full bootstrap from V28; incremental test requires later candidate. R/I permanent tags not yet confirmed. Final copy-paste handover must include verified evidence, not guesses.

## V30 priority — APP-008/009
Investigate Alba first-audio latency and playback-synchronized progressive subtitles. Trace Brain streaming, synthesis queue and audio playback progress; evaluate short clause synthesis, preserve full history and text-only fallback. Test interruption and offline/online modes. Root cause unverified.


### V30 owner direction — 2026-12-13
Following V29 device acceptance, prioritize natural idle blinking/open eyes and subtle breathing, streaming response speech beginning with the first meaningful phrase while generation continues, subtitles synchronized to actual playback (not generation speed), listening/thinking/speaking avatar transitions, and interruption cancellation of queued speech/subtitles. Retain full conversation history, offline/online compatibility and existing fallback behavior. Measure first-audio latency and synchronization on device; exact word timing depends on synthesis/playback capabilities. Include previously approved secure encrypted memory backup and remaining checklist reconciliation. Recover approved artwork safely without reintroducing rejected V29 startup changes. Planning only; no V30 implementation or stable promotion authorized by this record.
