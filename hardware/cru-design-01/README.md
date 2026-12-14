# CRU-01 · independent review requested

**Design only. Zero vehicle pins assigned.** One analog example and one pulse example feed a single BLE module. The automatic drawing supports 22/16/26 positions. The 12-way drawing is for manual transmission. Exact production applicability, loading and harness fit are open. No build or vehicle use.

- Verified base [30e008f83696b67f878078a1b79e858f4e981afc](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/30e008f83696b67f878078a1b79e858f4e981afc)
- Design and evidence [6d8f428e506b47caef8a57947253e756e2f73c57](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/6d8f428e506b47caef8a57947253e756e2f73c57). This index is a separate commit so the evidence SHA is immutable.
- [Assignment](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/project-docs/docs/Car-Reading-Unit/CRU-01-Codex-Brief.md) · branch cru-design-01 only. Base workflows inspected before push. Push filters cover other branches or the secret-test workflow path, remaining triggers are manual.

## Review order

1. [64-position register and source limitations](SIGNALS.md)
2. [Schematic PDF](CRU01.pdf) · [native schematic](CRU01.kicad_sch) · [provisional BOM](BOM.csv). Keep project, symbol library and sym-lib-table together.
3. [Engineering checks, component links, costs and open risks](REVIEW.md). Prioritize backfeed, negative input limits, thermal and surge margins.
4. [ERC](erc.txt) · [XML netlist](nets.xml) · [connectivity and model output](checks.txt) · [test script](verify.py)

KiCad CLI 9.0.2, default ERC, 0 errors and 0 warnings. 59 references, 31 connected nets match the design table. Reviewed separate J1 branches, clamp polarity, ADC, feedback, GPIO and power returns. 39 unused pin records. The BOM and schematic share a design source, so agreement checks export integrity. Independent datasheet and pin review still needed. An in-memory input bridge failed the checker as intended. The ideal model resolves all ten transitions at 1 kHz and only five at 100 kHz. No physical test, PCB, DRC, fabrication or application work.

Reproduce from this directory with KiCad 9 libraries configured and Python 3.9+ (normal assertions enabled).

```sh
set -e
kicad-cli version
kicad-cli sch erc --exit-code-violations -o /tmp/cru01-erc.txt CRU01.kicad_sch
kicad-cli sch export netlist --format kicadxml -o /tmp/cru01.xml CRU01.kicad_sch
kicad-cli sch export pdf -o /tmp/cru01.pdf CRU01.kicad_sch
python3 verify.py > /tmp/cru01-checks.txt
diff -u checks.txt /tmp/cru01-checks.txt
```

Await supervisor review before the next step.

## CRU-01 repeat verification

[Replay evidence at dcc99efd30d4478b5edeeb56daec2a15e877c1c1](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/dcc99efd30d4478b5edeeb56daec2a15e877c1c1) · [results](replay.txt) · [script](replay.py). Reviewed against project-docs revision 4dc1a8c52a8b530065a65901007cef55fb202465. The existing review branch already descended from the specified proof. The original circuit and exports remain unchanged.

Run KiCad 9.0.2
** ERC messages: 0  Errors 0  Warnings 0
Normalized XML, 59 values and all BOM pin records match
Matching page raster SHA256 f1f343857d3455eff73a72bec679bd6969a596c62702990fdb75b80c890e109f
Connectivity, deliberate bridge rejection and numerical model reproduced
Pulse corner 1.005572 V, margin at 3 V rail -5.572 mV
Ideal off-state clamp sum 9.857 uA here with KiCad 9.0.2, Poppler and assertions enabled. Fresh ERC returned zero errors and warnings. The XML matched after removing export time and directory prefixes. All 59 component values and pin records including unused pins matched the BOM. The saved and regenerated one-page PDFs rendered identically at 2400 pixels on the long edge. Model output including the 100 kHz failure matched exactly. This tests reproducibility. A shared source error could still pass.

**Hold the pulse channel.** At synthetic 16 V, set both top resistors to −0.1%, R19 to +0.1%, R20 to +1% and assume 50 nA outward bias. The calculated 1.005572 V exceeds the LM2903B-Q1 full-temperature common-mode ceiling at 3.0 V by 5.572 mV (TI B electrical characteristics, VCM and IB). This loses the specified range without proving a missed edge. The ideal 0.6 V clamp model also predicts 9.857 µA total injection at zero rail with 5 V and 16 V applied. Neither result establishes acceptable vehicle loading. Negative input limits, supply transients and radio droop remain unresolved.

Rechecked the [register source](SIGNALS.md) hash and automatic connector drawing on PDF page 8 against the inspection tables. The extract cannot establish chassis applicability, viewing face, full EWD routing or permitted tap currents. Keep all Toyota pins and the fourth junction unassigned. No later design revisions are incorporated here.
