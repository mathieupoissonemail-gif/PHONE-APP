# CRU-05 • Common board and removable signal harness

Local engineering proposal derived from [CRU-04](https://github.com/mathieupoissonemail-gif/PHONE-APP/tree/4cb230e8da63e337a6084ba38940d905e8e39fed/hardware/cru-design-04). Open CRU05.kicad_pro with its local library. This is a schematic for review. Power, harness, component fit and vehicle use remain on hold. No board routing, manufacturing files or vehicle firmware.

## How to reuse the board

The harness must present the same measured input ranges, source protection, ground reference, timing and calibration to the CRU. A harness profile should specify chassis, build month, ECU, gearbox, connector view, source cavity, wire, signal limits, fitted parts, scaling and validation results. Block readings until the matching profile has been verified. Standard connector dimensions alone cannot establish any of this. Keep the OEM loom continuous. Leave the Toyota diagnostic plug free. There is no ECU command path or diagnostic protocol decoder.

- J1 is a separate two-way power interface. Pin 1 is the proposed fused supply feed and pin 2 the dedicated return. Only use a simulated common on the isolated test fixture. Never use an ECU sensor return. Carry forward the unresolved CRU-04 surge, reverse fault, regulator and reset restrictions. Do not power this revision from the vehicle.
- J3 is a shrouded, keyed 2 × 20 vertical IDC header on 2.54 mm centres. J3-pinout.csv uses electrical contact numbers. Match pin 1 to the triangle and striped conductor, verify both mating views by continuity before energizing. This project-specific layout is incompatible with other 40-pin equipment. No power or pass-through current on the ribbon.
- Pin 1 A_DIV and pin 3 P_DIV terminate after two 510 kΩ series resistors per line. The schematic spans the harness and board. H1 is a logical fixture. R10/R11 and R17/R18 are off-board, directly at the two independent source takeoffs. Keep the 3 kΩ parallel shunts on the PCB. Do not drive J3 directly with raw test or vehicle voltages. At the fixture only, 5 V analog and 16 V pulse would nominally give 7.34 and 23.49 mV at the loaded connector. An unplugged lead can rise towards source voltage. Insulate unused ends and disconnect power before unmating.
- Only terminate conductors 1 and 3 at the fixture. Isolate every spare individually. Keep the ribbon short, dry and strain relieved. The 150 mm trial length is provisional. Measure leakage, cable capacitance, interference, edge timing and single faults. A locking automotive connector may be needed after vibration and environment tests. Verify all vendor drawings, key and land patterns before ordering.
- [LIS3DHTR](https://www.st.com/resource/en/datasheet/lis3dh.pdf) U9 uses the existing 3.3 V bus, GPIO8 SDA and GPIO9 SCL with R15/R16. CS and SA0 high select I²C 0x19 alongside U3 at 0x48. Place C30 and C32 at pin 14, C31 at pin 1. Recheck rail response, bus rise time, ADC operation during sensor failure and radio interference. No new bus pull-ups.
- Proposed bench setup per ST tables 2 and 13 and register map. Verify WHO_AM_I 0x33, CTRL_REG4 0x88 for high resolution, block update and ±2 g, CTRL_REG1 0x47 for 50 Hz. Read six bytes from 0x28 with auto increment. Remap axes to forward, left and up with +1 g up at rest. Average settled stationary samples. Pitch = atan2(forward, hypot(left, up)), roll = atan2(left, up). Convert to degrees, verify signs and offset with a level fixture and known angles in both directions. Suppress stale, moving or unsettled readings. Acceleration can mimic gravity. No rollover or safety warning function.

## Evidence and checks

Models-and-years.csv gives example Japanese trim periods from Carsensor, not interchange dates. [PartSouq](https://partsouq.com/en/search/all?q=896613D100) lists one Hilux configuration in its compatibility view with fitment unknown. Vehicle label evidence is limited to the owner's unit. The [KZN130 terminal extract](https://valvulita.com/sites/default/files/diagrama_de_la_ecu_del_toyota_1ktze.pdf) separates manual and automatic diagrams on pages 4 and 8. It does not establish allowable loading. Obtain the frame-specific parts catalogue and wiring diagrams, measure and bench-validate each separate harness before any fitment decision.

Reproduce with KiCad 9 and Python 3 from this folder.

```
kicad-cli sch erc --exit-code-violations -o erc.txt CRU05.kicad_sch
kicad-cli sch export netlist --format kicadxml -o nets.xml CRU05.kicad_sch
python3 verify.py
```

ERC and connectivity checks cover schematic consistency only. The optional baseline comparison needs the adjacent original cru-design-04 folder. No live vehicle, physical mating, PCB layout or safety qualification was tested.
