# Sophie — current development handover
Updated 14 December 2026 NZ | **R32 Batch A ready for independent inspection — review branch verified**.

## 1. Read this first
[Entry point and document index](../START-HERE.md) · [Permanent PRIME rules](Sophie-master-handover.md).
This file is the rolling current checkpoint, not a duplicate of the checklists or version history. Read only relevant linked sections. GitHub source and device evidence outrank old narrative claims.

## 2. Current baseline and status
| Item | Evidence / state |
|---|---|
| Repository | mathieupoissonemail-gif/PHONE-APP |
| Owner-confirmed installed version | Android 1.0.31, build 140901; incremental install succeeded |
| Latest verified corrective source | draft-v1.0.31, commit c0c7bce7d0382cd905b8108ea848e1525df6158d |
| Successful CI | [49101911046](https://github.com/mathieupoissonemail-gif/PHONE-APP/actions/runs/49101911046), run 409 attempt 1 |
| Signed archive | [source-run-49101911046-1](https://github.com/mathieupoissonemail-gif/PHONE-APP/releases/tag/source-run-49101911046-1); APK 51,775,673 bytes |
| Previous installed/recovery source | V30 build 138801, commit 2022abe789186c1ab356ba03dac3b68b5845e478; archive source-run-49080580160-1; preserve both |
| Development delivery | V31 140901; repaired SPD1 patch 5,311,139 bytes for 138801; [public verification run 49103232206](https://github.com/mathieupoissonemail-gif/PHONE-APP/actions/runs/49103232206); owner confirmed install |
| Stable channel | Last recorded stable build-34 (V23); no stable promotion authorized in this cycle; reverify live if relevant |
| Next version | 1.0.32 proposed; existing draft-v1.0.32 verified identical to V31 source. [P32 plan](P32-Plan.md); Batch A local commit c415b2a49a17c890acc5133104509d558b445cef reported; review branch published separately; no integration approved |

## 3. Chronological checkpoint
| Sequence | Result |
|---|---|
| V29 | Owner accepted incremental update, avatar size/position, keyboard send, memory, voice and persisted settings. |
| V30 / 138801 | Incremental accepted; speech/subtitles synced, idle calm face, stop listening and manual mic interruption worked. Wake delay, automatic interruption and animations required attention. |
| P30.1 | Four fixes approved: wake, automatic interruption, blinking, breathing. [Planning checkpoint](checkpoints/V30.1/P30.1-final.md); separate App/Code snapshots retained. Standard only; no new art. |
| R/I/M corrective | V30.1 source changes and two signed builds retained; V30 updater rejected four-part version. Corrective delivery moved to 1.0.31/draft-v1.0.31; updater extended for future four-part versions. |
| Delivery repair | Seven recent patch bases omitted installed 138801. Targeted repair initially uploaded a patch mutated by rejection testing; fixed using isolated copies and publicly downloaded reconstruction test. Final run 49103232206 succeeded. |
| Owner acceptance | Incremental install, blinking and subtle scaling-based breathing confirmed. Owner said everything seems to work broadly; individual wake/interruption/retention tests not separately confirmed on 140901. Choppy speech while AI generates remains. |
| Independent audit | Complete Codex report archived; 32 CX findings indexed separately from original A findings, with overlap references. No audit implementation authorized. |

## 4. Next action — I32 Batch A inspection
1. Live reconciliation completed: both V31 and V32 draft heads match accepted source; development manifest metadata matches V31 archive; stable latest build-34. Keep both checklists and signed archives; close only evidenced tests. See [P32 plan](P32-Plan.md) for evidence.
2. Review the owner-approved permanent delivery requirements and Codex findings CX-001–007, CX-024, CX-032 first. Propose a lean consolidation scope (protected 140901 base, fail-closed promotion, consent for full fallback, immutable test inputs, safe revalidation and retirement of temporary active workflows). No extra build merely to repair metadata.
3. Discuss memory/privacy (CX-011,016,017,020–023) and speech continuity (CX-009,010,018,019) as next priorities. Codex confirmed serialized Alba synthesis/playback and early text release; exact device timing remains unmeasured. Preserve subtitle timing, interruption, short-reply responsiveness and low RAM.
4. Codex reports Batch A locally implemented (8 files, +360/-122, six local tests passed). [Report](checkpoints/V32/R32-Batch-A-Codex-Report.md) archived. Review branch verified at 1b0060886ca4f6c2e23d506f7e7969a324ee819b; independently inspect and reproduce relevant tests. Coordinate via [Codex Exchange](CODEX-EXCHANGE.md). Promotion writer absent; CX-005 and CX-024 deferred. Android compile, signed candidate reconstruction and device acceptance pending. No push/build/promotion before inspection and authorization.

## 5. Source-of-truth index
- [App Checklist](Checklist-App.md): owner/device evidence, including breathing and speech continuity feedback.
- [Code Checklist](Checklist-Code.md): original A IDs and independent CX IDs; search IDs or the heading “Independent Codex audit — build 140901”. Overlaps share one implementation task after review.
- [Codex original report](audits/Sophie-Independent-Audit-1.0.31-140901.md): 32 findings (15 High, 14 Medium, 3 Low, 0 Critical); source, severity, evidence, proposed tests. Exact original blob 8df9d96dd3a0dd96e5beedc77b97d072b11e0bbb. Consult sections 5–10 by ID, 13–18 for delivery, priorities and tests. Device measurements not independently performed.
- [Version Register](Version-Register.md): chronological evidence and release identities.
- [P30.1 historical handover](P30.1-Handover.md): detailed prior implementation and planning checkpoints; not current instructions.
- Standard Theme: only active approved theme; gallery remains extensible. Authoritative artwork commit 17d3cdfeec1926d92dc373a4089a910f020776c4, themes/Standard-Theme.zip, 4,214,111 bytes, SHA256 6bd9423018a4d6f8274d34f68e478993772118028bc70e0c9ef2eede4e1499d6. Retain offline recovery, existing art, settings, memory and models.
- Deferred: encrypted opt-in memory backup, outstanding App/Code findings and optional artwork realism improvements. No items deleted.

## 6. Session discipline
“Move to next task” executes the next authorized task. Keep routine outputs short, include PRIME stage progress for development updates. Never dump binary/base64 or full logs; filter tool results to 4 KiB by default; do not repeatedly read historical documents. Update this rolling file in place at checkpoints and retain old revisions in Git history. Record blockers and do not claim untested results.
