# Sophie Phone-App — Independent code audit

**13 December 2026 · Android 1.0.31 · Build 140901 · V30.1 corrective scope**

Read-only report for the project owner and primary development assistant. Source and public release artifacts were inspected. Physical-device acceptance remains outstanding. No changes to the application, project documentation, checklists, workflows, branches or releases were made. No application builds were launched or dependencies installed.

## 1. Executive summary

Preserve the signed build and the working SPD1 patch format. The repaired incremental update reconstructed the exact target APK and reduced the required artifact download by **89.74%**. The pipeline can still omit the owner's installed base. Protect that base explicitly and require consent before any full APK fallback.

The strongest explanation for choppy speech is the combination of early text release and serialized Alba synthesis and playback. Even when text is ready, the next segment waits for playback to finish before synthesis begins. Device timing is needed to quantify the audible effect.

Memory correction can erase unrelated conversations. Disabling online operation during a recognition session can leave that session eligible for cloud transcription. These deserve attention before adding features.

| Area | Assessment | Priority |
|---|---|---|
| Incremental delivery | Repair verified, permanent protection outstanding | High |
| Speech continuity | Structural bottleneck confirmed | High |
| Wake phrase and interruption | Corrective paths present, edge cases remain | High |
| Memory and privacy | History loss and cloud authorization issues | High |
| Startup | Synchronous work and duplicate decoding | High |
| Automated verification | Limited application-level regression coverage | High |
| CPU, battery and RAM | Recurring work and retained resources need measurement | Medium |
| APK size | Native runtimes and language data dominate | Medium |
| Artwork | Standard package verified, device appearance untested | Medium |
| Architecture | Concentrated responsibilities and duplicate operations | Medium |

**32 findings — 15 High, 14 Medium, 3 Low, 0 Critical.** No Critical defect was established with the available evidence. Severity concerns current risk. Engineering priority can differ, particularly for test coverage.

## 2. Audit baseline and release verification

- [Application source — draft-v1.0.31](https://github.com/mathieupoissonemail-gif/PHONE-APP/tree/c0c7bce7d0382cd905b8108ea848e1525df6158d), commit `c0c7bce7d0382cd905b8108ea848e1525df6158d`
- [Documentation snapshot](https://github.com/mathieupoissonemail-gif/PHONE-APP/tree/1d7bf749c0436adc8fc03bd8dfba2ae087f6860b), commit `1d7bf749c0436adc8fc03bd8dfba2ae087f6860b`
- [START-HERE](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/project-docs/START-HERE.md) · [P30.1 handover](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/project-docs/docs/P30.1-Handover.md) · [Code Checklist](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/project-docs/docs/Checklist-Code.md)
- [GitHub Actions run 49101911046](https://github.com/mathieupoissonemail-gif/PHONE-APP/actions/runs/49101911046), run 409, attempt 1, success
- Current archive `source-run-49101911046-1`, previous archive `source-run-49080580160-1`

The handover also references draft-v1.0.30.1 and V30. Public artifacts and CI establish the subsequent 1.0.31 delivery identity. The owner reports 140901 installed. The physical phone was not independently queried.

| Independent check | Result |
|---|---|
| Manifest schema, branch, version and CI commit | PASS |
| Public channel and archived manifest byte comparison | PASS |
| Base, target and repaired patch SHA-256 | PASS |
| Embedded package and versions | PASS — nz.phoneapp, 1.0.30/138801 and 1.0.31/140901 |
| APK v2 RSA signatures and signed content digests | PASS for both APKs |
| Signing certificate continuity | PASS |
| Independent SPD1 reconstruction | PASS, byte-identical target |
| Repository generator rerun | PASS, byte-identical patch |

| Artifact | Bytes |
|---|---:|
| V30 signed APK | 47,487,090 |
| V30.1 signed APK | 51,775,673 |
| Repaired patch | 5,311,139 |
| Difference from full target download | 46,464,534 |

The repaired patch is 10.26% of the complete target. The public manifest advertised eight bases including 138801. These figures describe artifact sizes. Actual phone transfer, retries and network overhead remain unknown.

## 3. Speech investigation

Brain.java lines 316–345 allow punctuation to release a short opening phrase. The initial threshold is 28 characters and later thresholds are 90. There is no minimum playable reserve. Both streamed online content and offline generated text use this segmentation.

AlbaSophieVoice.java lines 10 and 69–137 use one executor for synthesis, track creation, writing, playback completion and teardown. The next task begins only after those operations finish.

```
Current    [synthesize 1][play 1][synthesize 2][play 2]
Proposed   [synthesize 1][synthesize 2][synthesize 3]
                         [play 1      ][play 2      ][play 3]
```

The illustration shows ordering, not measured durations. Prepare a bounded amount of audio while playing the previous segment. Permit completed short replies to begin promptly. Keep cancellation, subtitle progress, fallback, offline operation and low memory use. Increasing the first threshold alone leaves the serialized preparation gap. Measure AI generation, synthesis, audio scheduling and actual inter-segment silence separately.

## 4. Finding conventions

Java source paths are relative to `app/src/main/java/nz/phoneapp/`. Native refers to `app/src/main/cpp/brain.cpp`. CI refers to `.github/workflows/step-1-1-build.yml`. Build refers to `app/build.gradle.kts`. Manifest refers to `app/src/main/AndroidManifest.xml`. Line numbers refer to the source snapshot above unless marked project-docs.

Confirmed means source or artifact evidence establishes the behavior. Suspected means practical impact or occurrence needs verification. Improvement identifies an opportunity. Complexity and regression risk are qualitative estimates. Checklist references distinguish prior findings, extensions and new observations.

## 5. Incremental updates and publication

### CX-001 — Confirmed installed base can disappear from coverage

**High · Confirmed · Complexity Medium · Regression risk Medium**  
CI 121–177. The pipeline uses the development pointer and up to six additional eligible recent archives from a limited release query. The original delivery omitted 138801. The repair restored it. Publication recency cannot establish installation.

**Correction.** Record confirmed version code, archive tag, signed APK hash and signer. Process mandatory bases before optional ones. Validate each record so bad configuration cannot silently prevent delivery.  
**Checklist.** Existing P30.1 permanent delivery requirement, independently confirmed.

### CX-002 — Full APK download starts without separate consent

**High · Confirmed · Complexity Low · Regression risk Medium**  
DevelopmentUpdates.java 46, 118–158, 169–175. Eligibility failures and exceptions return to the full download loop. A message announces the transfer but offers no separate decision. The owner can incur an unexpected full download.

**Correction.** Show the reason and full size. Offer retry, full download or cancel. Preserve recovery for interrupted installs.  
**Checklist.** Existing P30.1 delivery requirement.

### CX-003 — Promotion can succeed without required patches

**High · Confirmed · Complexity Medium · Regression risk Medium**  
CI 121–147, 150–177, 182–221. Primary and additional generation failures can be skipped. A successful build can advertise a candidate lacking a mandatory incremental path.

**Correction.** Archive valid signed candidates independently. Block promotion until required coverage passes. Permit revalidation without rebuilding after a transient failure.  
**Checklist.** Existing delivery direction, separate publication control from CX-001.

### CX-004 — Previous channel comparison can be skipped

**High · Confirmed control gap · Complexity Low · Regression risk Low**  
CI 194–198, 212–221. The old/new comparison runs only after successful download of the predecessor. A retrieval error can bypass the monotonicity check and allow an older rerun to replace a newer pointer.

**Correction.** Distinguish initial creation from failed retrieval. Require a valid predecessor for existing channels. Temporary network failures may delay promotion.  
**Checklist.** New, related to A44.

### CX-005 — Historical repair still has write capability

**Medium · Confirmed · Complexity Low · Regression risk Low**  
project-docs/.github/workflows/p30-patch-repair.yml 1–12, 29–59. Changing the workflow file can trigger hard-coded recovery steps that replace manifests using --clobber. Stale delivery metadata could be reapplied.

**Correction.** Consolidate verification into canonical CI. Preserve the repair as historical evidence outside active paths and retain safe revalidation of archived releases.  
**Checklist.** Existing handover direction, related to A46.

### CX-006 — Version allocation depends on workflow continuity

**Medium · Suspected future risk · Complexity Low · Regression risk Medium**  
Build 19–20, CI 72–78, 113–122, 188–198, DevelopmentUpdates.java 76–83, 98–101. CI replaces source code 44 with 100000 + run number × 100 + attempt. Run 409/1 correctly yields 140901. A replacement workflow could restart numbering below installed versions.

**Correction.** Keep the scheme and compare against the highest relevant published and confirmed codes. Verify embedded signed identity and branch compatibility. Preserve existing upgrade eligibility.  
**Checklist.** Extension of A44 and channel work.

### CX-007 — Transfer accounting obscures fallback reasons

**Medium · Confirmed · Complexity Low · Regression risk Low**  
DevelopmentUpdates.java 118–158, 169–196. Diagnostics record target size, mode and elapsed time. Target size does not establish transferred bytes. Distinct patch failures converge on one outcome.

**Correction.** Count patch and full bytes, retries, base, elapsed time and non-sensitive failure categories locally. Exclude secrets and personal content.  
**Checklist.** New diagnostic finding.

### CX-008 — Stable and development installers duplicate operations

**Medium · Improvement · Complexity Medium · Regression risk High**  
MainActivity.java 416–481, DevelopmentUpdates.java 161–210. Both paths implement integrity, identity, signing, session handling and cleanup. Fixes can diverge.

**Correction.** Share verification and installation primitives. Keep channel discovery, consent and release policy separate. Test both paths before retirement.  
**Checklist.** New consolidation recommendation related to A49/A50.

## 6. AI, speech and recognition

### CX-009 — Alba serializes synthesis and playback

**High · Confirmed · Complexity Medium · Regression risk High**  
AlbaSophieVoice.java 10, 69–137. One worker waits for playback completion before synthesizing the next segment. This creates preparation gaps even when text is ready.

**Correction.** Prepare one bounded next segment during playback. Retain epoch cancellation. Test overlapping audio, stale speech, subtitle drift and peak RAM.  
**Checklist.** New, distinct from queued cancellation in A08.

### CX-010 — Speech starts without a playable reserve

**High · Confirmed · Complexity Medium · Regression risk Medium**  
Brain.java 106–110, 235–248, 316–345. Early punctuation or the initial 28-character threshold can release a phrase before sufficient following text or audio is available.

**Correction.** Use natural phrase boundaries, a small adaptive reserve and bounded startup wait. Release complete short replies promptly. Guard against excessive initial latency.  
**Checklist.** New.

### CX-011 — Incomplete online replies enter normal memory

**High · Confirmed · Complexity Low · Regression risk Medium**  
Brain.java 92–119, 227–250. Stream failure after nonempty output retains partial text. Missing completion is rejected only with no content. The caller saves the returned answer, allowing unfinished context into later turns.

**Correction.** Preserve completed, interrupted and cancelled states. Exclude interrupted responses from ordinary history. Avoid replaying spoken content on retry.  
**Checklist.** New, related to A26.

### CX-012 — Genuine short interruptions can be discarded

**High · Confirmed limitation · Complexity Medium · Regression risk High**  
Brain.java 515–548, VoskInput.java 208–231. During speech, most partials require three words. Final results normally require prior interruption qualification. Short utterances can disappear without a qualifying partial.

**Correction.** Apply consistent criteria to partial and final results. Preserve stop commands and echo safeguards. Test self-interruption and environmental noise.  
**Checklist.** New edge case extending A34 and P30.1.

### CX-013 — Visible subtitle text serves as echo reference

**Medium · Suspected · Complexity Medium · Regression risk High**  
Brain.java 339–342, 539–547, AlbaSophieVoice.java 112–118, 140–146. The guard compares recognized words against the full visible answer. Caption timing estimates playback. Repeated user words may be rejected or leading audio may escape filtering.

**Correction.** Use a short recent playback-text window associated with the audible segment. Verify across speaker volumes and microphones.  
**Checklist.** New P30.1 interruption risk.

### CX-014 — Recognition lifecycle can block the UI

**High · Confirmed path · Complexity Medium · Regression risk High**  
Brain.java 379–414, VoskInput.java 133–150, 293–315, MainActivity.java 1016–1017. Synchronous model, recognizer and recorder initialization can run in lifecycle callbacks. Shutdown joins the worker without a timeout. Wake readiness or UI response can suffer.

**Correction.** Serialize lifecycle work off the UI thread. Preserve epoch checks and bounded safe shutdown. Prevent concurrent native resource access.  
**Checklist.** A16, with additional wake-path analysis.

### CX-015 — Continuous recognition recreates timed sessions

**Medium · Confirmed design, cost unmeasured · Complexity Medium · Regression risk Medium**  
VoskInput.java 133–150, 236–248, 261–283, Brain.java 395–414, 515–533. A 60-second deadline leads to submission, stop and possible restart. Reinitialization can consume CPU and leave wake gaps.

**Correction.** Profile turnover and reuse safe resources where supported. Keep monitoring foreground-only. Release on pause, permission changes and shutdown.  
**Checklist.** Related to A25, current mechanism differs.

### CX-016 — Disabling cloud processing can leave an active session eligible

**High · Confirmed control gap · Complexity Low · Regression risk Medium**  
Brain.java 149–158, 496–500, 578–584, VoskInput.java 167–188. Recognition captures the cloud key at startup. Disable clears configuration but the running session retains its captured value and can later submit audio.

**Correction.** Invalidate cloud authorization for existing sessions, recheck immediately before upload and cancel outstanding requests where possible. Preserve local transcripts.  
**Checklist.** Specific new in-flight issue related to A18.

### CX-017 — Offline prompts can exceed native token capacity

**High · Confirmed limitation · Complexity Medium · Regression risk Medium**  
ConversationMemory.java 31–35, Brain.java 235, native 27–32. All facts enter the prompt. The native input capacity is 1,536 tokens. Growing memory or long questions can prevent generation.

**Correction.** Budget the current question first, relevant facts next and recent dialogue within remaining space. Test that important facts and continuity survive selection.  
**Checklist.** A28/A41 interaction.

### CX-018 — Generation repeatedly converts the accumulated response

**Medium · Confirmed · Complexity Low · Regression risk Low**  
Brain.java 106–110, 240–243, 316–341. Offline bytes are repeatedly copied and decoded. Online strings and caption prefixes are repeatedly materialized. This adds allocation and garbage collection pressure.

**Correction.** Decode incrementally and scan only new text. Preserve multibyte boundaries and absolute subtitle offsets.  
**Checklist.** A27.

### CX-019 — Voice selection repeatedly inspects model installation

**Medium · Confirmed · Complexity Low · Regression risk Low**  
AlbaSophieVoice.java 46–54, 69–78, AlbaModelStore.java 1–89. Availability decisions construct a store and check installation. Repeated filesystem work can affect speech operations.

**Correction.** Cache validated installation state and invalidate on import, replacement, removal or engine failure. Test stale state after failed imports.  
**Checklist.** A07/A15.

## 7. Memory, privacy and security

### CX-020 — Fact changes erase unrelated history

**High · Confirmed · Complexity Medium · Regression risk High**  
ConversationMemory.java 45–55, 114–120. Updating an existing fact or deleting one removes the entire turns entry to prevent stale recall. Unrelated conversations are lost.

**Correction.** Preserve unrelated turns and exclude superseded information from AI context. Test that deleted facts cannot resurface through history.  
**Checklist.** A02.

### CX-021 — Conversation protection and recovery policy is incomplete

**High · Confirmed · Complexity High · Regression risk High**  
ConversationMemory.java 4–15, 31–35, 114–131, Manifest 2–9, Brain.java 31–64. Facts and turns use private preferences. Credentials use separate encryption. The manifest lacks an explicit backup policy. Sandbox protection alone does not provide portable encrypted recovery.

**Correction.** Define backup exclusions and versioned authenticated encrypted recovery. Exclude provider credentials from portable conversation backups. Test migration and key loss before storage changes.  
**Checklist.** A47/A54 and deferred encrypted backup.

### CX-022 — Malformed history can be overwritten as empty

**Medium · Confirmed · Complexity Low · Regression risk Medium**  
ConversationMemory.java 9–15, 114–123. A JSON error returns an empty array. The next normal write can replace recoverable history.

**Correction.** Distinguish missing, empty, incompatible and corrupt data. Preserve recoverable originals without restoring intentionally deleted entries.  
**Checklist.** New corruption case related to A01.

### CX-023 — Clear confirmation understates deletion scope

**Medium · Confirmed · Complexity Low · Regression risk Low**  
Brain.java 208–210, ConversationMemory.java 128–130. The prompt mentions conversations. Clearing all preferences also removes persistent facts.

**Correction.** Separate history deletion from full erasure or describe the full effect explicitly. Verify existing users understand the choices.  
**Checklist.** A30.

### CX-024 — External binary inputs lack consistent digest verification

**High · Confirmed · Complexity Low · Regression risk Low**  
Build 30–44, 52–79, 86–95, 115. Standard and launcher assets have checksum patterns. Sherpa and eSpeak retrieval lack equivalent content verification. Changed remote bytes can undermine reproducibility and patch predictability.

**Correction.** Pin approved digests and verify before use. Retain versioned URLs and size limits. Require deliberate digest updates on dependency changes.  
**Checklist.** A43.

## 8. Startup, performance and resources

### CX-025 — Startup migration and duplicate face decoding

**High · Confirmed · Complexity Medium · Regression risk Medium**  
MainActivity.java 196–199, 824–853, 939–968, 1000–1003, ThemeStore.java 31–32, 77–157. Startup can synchronously install Standard. The activity loads faces before reload clears and populates them again. Repeated reads, decoding and temporary bitmap allocations may delay responsiveness.

**Correction.** Use one initialization path. Move expensive migration and decoding off the UI thread and publish one validated result. Test blank artwork, restoration and stale callbacks.  
**Checklist.** A35 plus current Standard migration.

### CX-026 — Theme lookups repeat manifest reads

**Medium · Confirmed · Complexity Low · Regression risk Medium**  
ThemeStore.java 20–59, MainActivity.java 834–849, 973–977. Individual lookups repeatedly parse the active manifest and resolve files during startup and refresh.

**Correction.** Cache a validated manifest and asset map per active generation. Invalidate on successful installation or recovery. Never serve displaced or partially replaced artwork.  
**Checklist.** A10/A13.

### CX-027 — Native model remains resident after inference

**Medium · Suspected resource issue · Complexity Medium · Regression risk High**  
Native 8–10, 21–24, 31–39. The static model survives inference while the context is freed. Model replacement frees the previous model. This favors reuse but can retain substantial RAM after returning online. No unbounded leak was established.

**Correction.** Measure resident memory. Consider unloading on removal, appropriate memory pressure or defined inactivity. Avoid concurrent inference and repeated cold starts.  
**Checklist.** A40.

### CX-028 — Language and native assets dominate the package

**Medium · Improvement · Complexity Medium · Regression risk High**  
Build 21–26, 30–79 and signed APK 140901. Multiple runtimes and broad language resources dominate distribution size. See section 15 for measured entries.

**Correction.** Verify required languages and native linkage before removal. Protect pronunciation, native initialization, offline operation and Standard recovery. No native binary was proven redundant.  
**Checklist.** New measured analysis related to A43 and storage discussions.

## 9. User interface and artwork

### CX-029 — Hidden artwork continues scheduled work

**Medium · Improvement · Complexity Low · Regression risk Medium**  
MainActivity.java 856–897, 905–936, 1016–1024. Portrait scheduling uses 50 ms during breathing, 150 ms in other visible states and 1,000 ms while hidden. Background artwork also polls less frequently when hidden. Destruction and visibility checks already exist.

**Correction.** Suspend unnecessary callbacks while paused or hidden. Verify reliable resumption of blinking, breathing and scene changes.  
**Checklist.** A06/A36, partially addressed.

### CX-030 — Theme identity checks vary by entry point

**Low · Improvement · Complexity Low · Regression risk Medium**  
ApprovedThemes.java 4–17, ThemeStore.java 77–90, 130–135, ThemeGallery.java 57–66, 90–109, MainActivity.java 296–307. Catalog checks name, blob and size. Installed manifest approval selects by name. The legacy local import button is hidden. Future additions could receive inconsistent checks.

**Correction.** Use one extensible registry for canonical identity, manifest requirements and approved digest across enabled paths. Preserve existing Standard migration and installations.  
**Checklist.** New consistency recommendation extending P30.1.

## 10. Maintainability and verification

### CX-031 — Preview state and concentrated activity responsibilities

**Low · Confirmed simplification opportunity · Complexity Medium · Regression risk Medium**  
Brain.java 137, 215–235, 347–353, MainActivity.java 1–1041. Preview response state is checked and reset while the inspected preview updates captions. The activity combines UI, artwork, installation, speech interaction and settings, making changes harder to isolate.

**Correction.** Confirm no productive preview assignment before removal. Consolidate repeated responsibilities in existing components. Preserve recognition captions and cancellation.  
**Checklist.** A29 plus architectural observation.

### CX-032 — Automated tests concentrate on patch reconstruction

**Low runtime severity · High engineering priority · Confirmed · Complexity Medium · Regression risk Low**  
scripts/ApkDeltaTest.java 5–22, CI 37–45, 133–137, 165–169. Useful reconstruction and rejection tests exist. No equivalent tracked Java or Android application regression suite was identified. Compilation can miss memory, speech and UI regressions.

**Correction.** Add deterministic logic tests using existing tooling and retain device acceptance. Avoid tests that pass without exercising the user-visible behavior.  
**Checklist.** New overall coverage assessment related to historical acceptance requirements.

## 11. Standard artwork verification

The embedded Standard ZIP measured 4,214,111 bytes before outer APK compression and matched its approved SHA-256. The approved package list contains Standard alone.

| Manifest key | Verified file |
|---|---|
| avatar.calm | avatars/avatar-calm.jpg |
| avatar.blink-half | avatars/avatar-blink-half.jpg |
| avatar.blink-closed | avatars/avatar-blink-closed.jpg |

The runtime maps blink-closed to the closed frame. Source settings specify randomized 3–7 second blink intervals, approximately 60 ms half transitions, 100 ms closed duration, a 4.4 second breathing cycle and up to 3.6% vertical change. Breathing respects disabled system animations. Natural appearance needs device verification.

Keep Standard as the only active approved theme. Preserve offline installation, gallery previews, validation, rollback, saved geometry and future approval through the registry.

## 12. Security and persistence

Preserve Keystore-backed credentials and migration, private preferences, online disclosure, offline wake and interruption monitoring, development opt-in, signature and identity checks, bounded delta reconstruction, non-exported installation receiver and staged theme recovery.

| Source manifest permission | Purpose |
|---|---|
| INTERNET | Online inference, downloads and updates |
| ACCESS_NETWORK_STATE | Connectivity availability |
| RECORD_AUDIO | Wake and speech recognition |
| REQUEST_INSTALL_PACKAGES | Direct APK installation |

All four have apparent uses. No unnecessary broad storage permission was seen in the source manifest. The merged permission set was not independently enumerated.

Matching signer and package support Android in-place upgrades. Memory is stored separately from the APK. Actual persistence across device restarts, upgrades and recovery still requires tests with synthetic information.

## 13. Permanent incremental delivery design

Keep SPD1. Distinguish the latest signed archive, latest advertised build, last owner-confirmed installation, protected approved recovery baseline and optional recent builds. Use owner-reported 140901 as the next applicable mandatory base. Preserve 138801 and all signed archives.

1. Validate branch, version and Android code.
2. Compile and sign once during an authorized build.
3. Verify embedded package, version and signer.
4. Permanently archive the candidate.
5. Resolve mandatory installed and approved baselines.
6. Verify exact base hashes and identities.
7. Generate required patches first.
8. Add optional recent bases within updater limits.
9. Reconstruct and compare every advertised target.
10. Check the actual installed updater's schema and eligibility rules.
11. Verify publicly retrievable archive assets.
12. Promote only after mandatory checks pass.
13. Retrieve and compare the public manifest.
14. Report readiness only after verification.

Preserve the candidate when delivery fails. Revalidate without rebuilding. Missing bases, mismatched hashes, unavailable patches and reconstruction failures should offer safe retry or explicit full-download consent. Delete incomplete output. Reject signer and version incompatibility. Cancel on channel disable.

Preserve schema 1, signed status, package and certificate matching, supported three- or four-component versions, corresponding draft references, SPD1, primary delta and up to twelve inspected alternatives, bounded manifest and APK sizes. Check compatibility with the oldest supported installed updater.

## 14. Ten most valuable improvements

| Rank | Action | CX | Benefit |
|---:|---|---|---|
| 1 | Retain confirmed baselines and gate promotion | 001, 003, 004 | Reliable delivery |
| 2 | Require full download consent and measure bytes | 002, 007 | Predictable data use |
| 3 | Prepare audio during playback | 009 | Smoother speech |
| 4 | Adapt initial buffering | 010 | Fewer early pauses |
| 5 | Preserve unrelated history | 020, 022, 023 | Prevent data loss |
| 6 | Honor cloud disable immediately | 016 | Privacy control |
| 7 | Improve recognition lifecycle and interruptions | 012–015 | Hands-free reliability |
| 8 | Remove duplicate artwork work | 025, 026 | Lighter startup |
| 9 | Protect backup and recovery | 021 | Memory resilience |
| 10 | Add deterministic regression tests | 032 | Fewer corrective releases |

## 15. Size and complexity opportunities

| APK entry | Compressed bytes |
|---|---:|
| ONNX Runtime | 15,988,224 |
| Vosk native library | 8,862,928 |
| eSpeak Russian dictionary | 4,776,291 |
| Sherpa JNI library | 4,420,720 |
| Standard Theme ZIP | 4,213,733 |
| Sherpa C API library | 4,145,664 |
| Offline brain library | 3,176,184 |
| Application DEX | 863,843 |

DEX represents about 1.67% of the signed APK. Investigate language requirements, JNI shared library relationships, optional native features and release stripping. Test pronunciation and initialization first. Retain the Standard offline recovery archive.

Reduce repeated face loading, manifest reads, model checks, text conversion, hidden callbacks and duplicate installers. Review obsolete workflow and preview paths before retiring them. Preserve historical archives. Only packaged contents directly affect APK size.

## 16. Recommended implementation order

1. **Protect the baseline.** Retain signed 140901 and 138801, record identities and create synthetic regression fixtures.
2. **Consolidate delivery.** CX-001–007 and 024. Prove coverage and fallback rules on archived candidates first.
3. **Protect memory and privacy.** CX-011, 016, 020–023. Test recovery before migrating storage.
4. **Improve speech continuity.** CX-009, 010, 018, 019. Verify continuous playback and immediate cancellation.
5. **Validate recognition.** CX-012–015. Test short interruptions, wake, stop and pause recovery.
6. **Optimize startup and resources.** CX-025–030. Preserve Standard, gallery and settings.
7. **Simplify safely.** CX-008 and 031. Verify both channels and captions before removing redundant code.

Apply CX-032 throughout. Include CX-017 context budgeting with memory and offline inference verification. All work remains subject to owner approval.

## 17. Regression test programme

### Delivery

- Retain mandatory bases beyond six newer eligible builds and beyond the first 20 releases.
- Block promotion on missing archives, predecessor retrieval failure or an older rerun.
- Reject wrong base hash, truncated patch, invalid copy range, incorrect target hash, wrong signer and older version. Remove partial output.
- Require explicit full-download consent. Recover from network interruption without duplicate installation.

### Speech and AI

- Compare slow streaming, fully available text, offline generation and short completed answers.
- Interrupt during generation, synthesis and playback. Rapidly replace questions and check for stale audio.
- Interrupt online streams and confirm incomplete status. Verify fallback captions, Unicode, punctuation and long memory prompts.

### Wake and interruption

- Repeat Hello Sophie after prolonged idle, resume and session turnover.
- Deny and restore permission. Remove and restore model availability in a test environment.
- Test one- and two-word interruptions, Sophie saying the wake phrase, quiet and noisy rooms, speakers and headsets.
- Verify Stop listening and disable cloud processing during recording.

### Memory and recovery

- Use synthetic facts and conversations. Restart the application and phone, then test incremental and full signed upgrades.
- Verify models, artwork, settings, facts and history. Correct or delete one fact without resurfacing it or losing unrelated turns.
- Restore valid encrypted backups when available. Reject damaged backups and handle missing credential keys.
- Test selective and complete deletion separately.

### Avatar and themes

- Check clean offline setup, migration, both blink frames, repeated natural blinks and visible breathing.
- Test disabled animations, speech during blinking, resume and saved geometry.
- Reject invalid packages while preserving active Standard artwork.

## 18. Measurement plan

Use the same phone, voice, model, prompts, artwork and comparable network conditions. Repeat observations and report median and representative worst cases. Avoid personal speech and conversation logs.

| Metric | Measure |
|---|---|
| Cold and warm startup | Launch or resume to interactive UI |
| Wake and recognition | Wake to listening and speech end to submission |
| AI and first audio | Submission to first generated output and audible speech |
| Continuity | Inter-segment silence and prepared audio reserve |
| Cancellation | Interruption to end of old audio |
| RAM and native memory | Idle, recording, inference, speech and post-inference retention |
| CPU and battery | Comparable foreground idle, wake and synthesis periods |
| Network | Actual patch and full APK bytes including retries |
| Storage | APK, installed models, themes, cache and memory |

## 19. Testing performed and limitations

The audit inspected the pinned source and documentation, mapped checklist IDs and examined Java, C++, Gradle, workflows, recognition, voice, memory, installation and artwork paths. Local checks included public artifact hashes, independent APK v2 RSA and signed content verification, binary Android manifest identity parsing, exact public manifest comparison, independent reconstruction, generator reproduction, APK entry sizing and Standard ZIP digest and frame checks. The application working tree remained clean.

No physical Android device, ADB installation confirmation, phone transfer measurement, device performance figures, audible speech assessment, subtitle timing, long-duration wake test, backup restoration or installer execution was available. Only the repaired 138801 route was independently reconstructed. Full Android apksigner scheme verification was not performed. A Java compiler was unavailable, so the repository Java delta test was not run locally. No production or debug builds were launched.

## 20. Final assessment

Preserve signed delivery, offline AI, local recognition, Alba, playback-linked subtitles, Standard artwork, gallery extensibility and memory. The main priorities are guaranteed installed-base coverage, explicit fallback consent, memory integrity, effective privacy controls and continuous speech preparation. A focused consolidation release can address these issues without a wholesale rewrite.

**No recommendations were implemented. Owner and primary development assistant review remain pending.**

End of independent audit — CX-001 through CX-032.
