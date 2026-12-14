# Car Reading Unit (CRU) — Project record
Updated 14 December 2026 NZ. Separate feature planning record; P33 software development remains paused. No circuit, purchase, build or vehicle modification approved.

## Objective and constraints
Read as much existing vehicle data as practical using removable plug-and-play T-harnesses near ECU and dashboard loom junctions; no cuts or soldering in the car, no ECU commands or actuation. Preserve original wiring, electrical performance and safety. Bench-test before installation. Minimize owner labour; research documentation first. Future dedicated Sophie Vehicle tab; interface electronics and ESP32 (candidate) with USB data/power or other link to be evaluated. Keep module independent of core assistant.

## Vehicle baseline
Owner's 1993 Toyota Hilux Surf, 1KZ-TE 3.0 turbo diesel, automatic. Prior plate transcription: Y-KZN130W-GKPQT, KZN130-9016429, A343F, G294. Treat exact transcription and production month as needing source confirmation before procurement.

## Gate 1 — connector verification (OPEN; current task)
Prior discussion reported ECU 89661-3D100 and automatic connector counts 22, 16, 26 (64 positions); conflicting 12-pin reference also surfaced. These are research leads, not independently verified fitment here. Candidate housing references from prior discussion: 90980-11392 (22), 90980-11391 (16), 90980-11390 (26); 90980-10881 (possible 24-pin interior junction), 90980-10778 (possible diagnostic connector). All require verification; do not order. Owner recalls AliExpress ECU plugs about $15, exact listing not located. T-harness to be custom assembled, potentially from matching prewired pairs.
Triple-check each connector against (1) exact chassis/production-date Toyota EPC and automatic EWD, (2) Toyota wiring harness repair manual/connector drawings including dimensions, keying, latch, terminal and mating part, (3) actual seller drawings/photos or physical confirmation if unresolved. Record source URL, page, revision, confidence, fitment, male/female mating parts, terminals and price. No dismantling unless documentary verification leaves an essential gap; no procurement until approved. Investigate dashboard loom junctions near ECU and diagnostic connector, not just ECU plugs.

## Subsequent gates (not started)
- Pin-by-pin inventory: connector ID, cavity, wire colour, function, signal type/range, source, loading limits, safety classification; identify engine, transmission, instrument and diagnostic signals and missing sensors. Exclude safety-critical circuits unless proven safe; no speculative tapping.
- Electrical architecture: protected high-impedance sensing, automotive transient/ESD/reverse-polarity protection, input failure analysis, fused power, grounding, ADC/digital interfaces, microcontroller and phone link. Pass-through conductors rated for OEM circuits; avoid altering impedance or grounding. Design to minimize impact even with module unpowered or failed; verify, do not assume fail-safe.
- Schematic, PCB, harness drawings, component BOM with exact part numbers, sourcing and alternatives. Verify all assets/parts before build. Document calibration, firmware protocol, future app integration and independent review.
- Bench tests: continuity, shorts, connector orientation, load/leakage, electrical fault/transient tests, simulated signals, communication, enclosure and strain relief; qualified automotive review before installation. Vehicle checks and acceptance.
- Maintain a decision log, source evidence, open questions and test results in this record; link supporting files when created. Record changes as they occur. No application code or build in this separate research track.

## Resume checkpoint
Start with exact ECU connector family and matching male/female part numbers using primary Toyota documents; then identify adjacent dashboard junctions. P33 remains independently paused and unchanged.

## Project area
This folder is the permanent home of all Car Reading Unit research, references, connector and pin inventories, schematics, BOM, firmware specifications and test evidence. Maintain this README as the current checkpoint and index. It is not the Sophie handover. Update as work progresses; do not duplicate full histories.
