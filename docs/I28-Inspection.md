# I28 inspection — initial reconciliation

Source d68e023ee424ac54881e1ff8ebff31a3e8f4963b. Preliminary classification based on R28 source changes and historical evidence, not a fresh line-by-line verification of all findings. No device acceptance.

## Source correction, compile/device pending (5)

A05, A09, A21, A23, A38

## Partial correction or evidence; remaining work (14)

A01, A06, A08, A12, A29, A36, A39, A43, A44, A45, A49, A50, A51, A52

## Open or not independently reverified (35)

A02, A03, A04, A07, A10, A11, A13, A14, A15, A16, A17, A18, A19, A20, A22, A24, A25, A26, A27, A28, A30, A31, A32, A33, A34, A35, A37, A40, A41, A42, A46, A47, A48, A53, A54

## App checklist

APP-001 audio gain and routing implemented; APP-002 fallback safeguards partial; APP-003 preview fit implemented; APP-004 buttons previously owner-confirmed V26, V28 regression pending; APP-005 avatar reviewed, animation unverified; APP-006 diagnostics reviewed, export unverified; APP-007 scroll implemented. All require V28 phone acceptance.

CI 49056833034 in progress at inspection start. No stable authorization. I28 remains open pending full diff and build/security review.

## I28 source inspection result
Reviewed all 12 changed-file diffs across R28. Gradle limits confirmed present (250 MiB Sherpa, 50 MiB eSpeak archive, 150 MiB expanded); dependency hashes still absent. Media gain bounded 0–300%, soft limiter < full scale; phone loudness unverified. Scroll follow logic may disable following during layout-driven upward movement; test keyboard and reopen. Native synthesis guard can trigger after OS kill and currently requires reimport; first native crash remains possible. Update speed improvement unmeasured; digest, package, certificate and version checks retained. Draft publication gates verified in source; main workflow remains unchanged and must not be merged/pushed without authorization. No files removed. All 61 checklist IDs accounted for in preliminary reconciliation, not all independently re-audited. CI 49056833034: source checkpoint, anonymous artwork download and signing credential validation passed; compilation running, APK signing/archive not yet verified. Source inspection complete; build verification pending. No stable publication.
