# Signal register 01 · all positions on hold

[Scanned KZN130 1KZ-TE Engine Control Computer, Aug-1993 onward](https://valvulita.com/sites/default/files/diagrama_de_la_ecu_del_toyota_1ktze.pdf) · PDF SHA256 1f8d25a210b1034af471123a2157a540e1a830ec1d799ec7f0a03606b051aeef.
PDF p1 dates the material. Read the A/T drawing on p8 with ribs up, left to right C26, B16, A22, cavity 1 upper right in each, numbering towards left, lower row starts at right. Viewing side unknown. Do not mirror into a harness drawing. The earlier p4 M/T drawing shows A12, B16, C26. This explains the 12-way lead within this extract only. No 12-way in this A/T view. This is a secondary-hosted terminal and repair extract. Full Toyota EWD routing, wire colours, publication identity and independent manual corroboration unavailable. Medium confidence in printed data, low in fitment.

All p8 positions below. Numbers following names in parentheses are PDF inspection pages. Voltages relative to E1 (C14) unless paired. Every loading limit, permissible leakage, source impedance and wire colour unknown. Inspection points do not establish operating extremes or calibration. A dash means crossed out. Unspecified functions and limits unknown.

|Pin|Name and function|Inspection evidence|Class / disposition|
|---|---|---|---|
|A9|SP1 vehicle speed|pulse near 20 km/h (9), levels and rate unknown|speed, exclude|
|A18|TAC tachometer output|pulse at idle (10), levels and rate unknown|instrument, hold|
|B2|PIM turbo pressure|1.3–1.9 at 760 mmHg, 0.2–0.9 at 460 mmHg, 4–4.6 at applied 1 kg/cm² (9)|engine analog, hold|
|B3|THA intake temperature|0.5–3.4 at 0–80 °C warmed (9)|engine analog, hold|
|B4|THW coolant|0.1–0.8 at 60–120 °C warmed (9)|engine analog, hold|
|B11|VA throttle position|0.1–0.8 closed, 3.2–4.9 open (9)|control, exclude|
|B13|THO|no matching spec, function unknown|unknown, exclude|
|B5|THF fuel temperature|0.5–3.4 cold IG on (11)|engine analog, hold|
|C19|SP2 speed|pulse slow wheel rotation (9)|speed, exclude|

## Remaining positions · exclude from design

- A1 BATT always 9–14, A2 +BG / A12 +B / A13 +BF / A14 IGSW stopped IG on 9–14, B1 VC 4.5–5.5 (9). Supply/reference. B9 E2, C13 E01, C14 E1, C26 E02 continuity to body (11) does not imply interchangeable returns.
- A3 M-REL and C7 SVR relay controls 9–14 and 0–1.5 respectively stopped IG on, A11 STA ≥6 cranking, B12 IDL 0–3 closed / 9–14 open (9). A22 NSW interlock 0–3 P/N else 9–14 (10).
- A5 W warning, A7 G-IND glow indicator 0–3 lit / 9–14 idle off (10), A8 H-IND heater indicator 0–3 lit (11). A10 A/C 0–1.5 on / 7.5–14 off (10). A19 reads ATC on p8, ACT on p10 cannot be assigned. A4 STP, A15 P, A16 OD2, A17 OIL-W, A20 DG, A21 OD1 unresolved status/control. A6 —.
- B6 VRP 0.2–4.5 and B7 VRT 0–5 correction resistance stopped IG on (10). B8 VF diagnostic 4.3–5.7 or 0–1 under specific code tests, B14 TE2 and B15 TE1 diagnostic 9–14 open / 0–3 grounded (11). B10 TFN unresolved. B16 —.
- C4/C17 NE+/− and C5/C18 TDC+/− differential timing pulses at idle (9). C11 SPV spill and C12 TCV timer valves 9–14 stopped IG on, pulse idle (9–10). C9 S/TH2 and C10 S/TH1 VSV controls 0–3 transient after key off, C24 EGR 9–14 idle / 0–3 held 1500 rpm warm, C25 S-REL glow relay 9–14 at key on / 0–1.5 after glow (10). C8 HSW heater idle up 0–3 pressed / 9–14 released (11). C1 SL, C2 S1, C15 S2, C20 L, C21 2, C22 N, C23 L4 unresolved transmission/control. C3/C6/C16 —.

## Applicability decision

Reported Y-KZN130W-GKPQT, KZN130-9016429, A343F, G294 and ECU 89661-3D100 remain leads. Year 1993 alone cannot establish August cutoff. Need frame-specific Toyota EPC build month and ECU supersession, full matching automatic EWD and repair edition, Toyota terminal repair drawings and independent vendor dimensions/photos for both halves, latch, keying and contacts. 90980-11392/11391/11390, fourth dash junction 90980-10881 and diagnostic 90980-10778 have no confirmed match or price. No dashboard cavity or common location established. No allocation to J1. Future removable branches must preserve every original conductor independently including during module removal.
