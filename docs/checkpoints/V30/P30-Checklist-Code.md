# V30 P-stage — separate Code checklist snapshot
Date: 2026-12-13 NZ. Baseline: `5dfda2ee768f109897141136ee88e6071f2bd5dd`, owner-accepted V29; canonical audit A01–A54 in project-docs/docs/Checklist-Code.md. This is a separate immutable planning assessment; statuses are *not* source fix proofs. Do not auto-close findings because V29 device acceptance succeeded.

## Classification
- Highest priority integrity/security: A02, A24, A28, A40, A47, A54 (memory, GGUF/native model, offline context, backup and credentials).
- Highest priority microphone/privacy: A16, A18, A25 (stop lifecycle, online transcription disclosure, restart polling).
- V30 streaming/subtitles/interrupt: A07, A08, A14, A26, A27, A34, A37; inspect Brain/Alba/audio timing before changing.
- Source-based re-verification from V29: A10, A11, A13, A31, A35, A43; status **unverified/partial**, not 'done'.
- Additional lifecycle and output: A06, A15, A17, A19, A20, A21, A22, A30, A36, A41, A42.
- Packaging, signing, updater, model supply and retention: A44, A45, A49, A50, A51; V29 archive/build/update working, security/restore and edge cases not automatically closed.
- Themes, performance, legacy/quarantine and cleanup: A01, A03, A04, A05, A09, A12, A23, A29, A32, A33, A38, A39, A46, A48, A52, A53. Preserve quarantined originals and indexes; remove only on source-reference proof and explicit approval.

## Complete A01–A54 coverage (planning state, not new inspection)
| Audit ID | P30 disposition |
|---|---|
| A01 | Carry forward; inspect against V29 accepted source before closure |
| A02 | Priority review; open/partial until verified |
| A03 | Carry forward; inspect against V29 accepted source before closure |
| A04 | Carry forward; inspect against V29 accepted source before closure |
| A05 | Carry forward; inspect against V29 accepted source before closure |
| A06 | Carry forward; inspect against V29 accepted source before closure |
| A07 | R30 streaming/voice investigation |
| A08 | R30 streaming/voice investigation |
| A09 | Carry forward; inspect against V29 accepted source before closure |
| A10 | Targeted source + device recheck; no automatic closure |
| A11 | Targeted source + device recheck; no automatic closure |
| A12 | Carry forward; inspect against V29 accepted source before closure |
| A13 | Targeted source + device recheck; no automatic closure |
| A14 | R30 streaming/voice investigation |
| A15 | Carry forward; inspect against V29 accepted source before closure |
| A16 | Priority review; open/partial until verified |
| A17 | Carry forward; inspect against V29 accepted source before closure |
| A18 | Priority review; open/partial until verified |
| A19 | Carry forward; inspect against V29 accepted source before closure |
| A20 | Carry forward; inspect against V29 accepted source before closure |
| A21 | Carry forward; inspect against V29 accepted source before closure |
| A22 | Carry forward; inspect against V29 accepted source before closure |
| A23 | Carry forward; inspect against V29 accepted source before closure |
| A24 | Priority review; open/partial until verified |
| A25 | Priority review; open/partial until verified |
| A26 | R30 streaming/voice investigation |
| A27 | R30 streaming/voice investigation |
| A28 | Priority review; open/partial until verified |
| A29 | Carry forward; inspect against V29 accepted source before closure |
| A30 | Carry forward; inspect against V29 accepted source before closure |
| A31 | Targeted source + device recheck; no automatic closure |
| A32 | Carry forward; inspect against V29 accepted source before closure |
| A33 | Carry forward; inspect against V29 accepted source before closure |
| A34 | R30 streaming/voice investigation |
| A35 | Targeted source + device recheck; no automatic closure |
| A36 | Carry forward; inspect against V29 accepted source before closure |
| A37 | R30 streaming/voice investigation |
| A38 | Carry forward; inspect against V29 accepted source before closure |
| A39 | Carry forward; inspect against V29 accepted source before closure |
| A40 | Priority review; open/partial until verified |
| A41 | Carry forward; inspect against V29 accepted source before closure |
| A42 | Carry forward; inspect against V29 accepted source before closure |
| A43 | Targeted source + device recheck; no automatic closure |
| A44 | Retain successful V29 behavior; inspect verification gaps |
| A45 | Retain successful V29 behavior; inspect verification gaps |
| A46 | Carry forward; inspect against V29 accepted source before closure |
| A47 | Priority review; open/partial until verified |
| A48 | Carry forward; inspect against V29 accepted source before closure |
| A49 | Retain successful V29 behavior; inspect verification gaps |
| A50 | Retain successful V29 behavior; inspect verification gaps |
| A51 | Retain successful V29 behavior; inspect verification gaps |
| A52 | Carry forward; inspect against V29 accepted source before closure |
| A53 | Carry forward; inspect against V29 accepted source before closure |
| A54 | Priority review; open/partial until verified |

## Inspection and evidence boundaries
P30 has confirmed accepted branch provenance and V29 CI successful run; no full per-class V30 static code re-audit, compilation, hardware profiling or private backup restore has occurred. Reconcile Code-Index/Quarantine-Index and source references in I30; no unsupported closed findings. Owner approval required to enter R30. Preserve A01–A54 even if not in immediate R30 patch.
