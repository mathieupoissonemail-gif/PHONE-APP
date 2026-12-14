# CRU-03 · independent review requested

**Design only. Hold approval.** The new high-side disconnect uses TI's LM74930-Q1 topology to shut down on overvoltage. A dual precision amplifier replaces two singles. One BLE module and two separate synthetic receive channels remain. No Toyota assignments, fabrication or vehicle use.

[CRU-02 base cc351a604967324b0e048ed6badac06aaef58486](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/cc351a604967324b0e048ed6badac06aaef58486) → [evidence 454bb709c0cbbeb890251dfdbb4ba4ad3956802b](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/454bb709c0cbbeb890251dfdbb4ba4ad3956802b). This index alone follows the evidence.

1. [Schematic PDF](CRU03.pdf) · [KiCad source](CRU03.kicad_sch) · [candidate BOM](BOM.csv)
2. [Disconnect, SOA and fault analysis](PROTECTION.md) · [buck and reset](RAIL.md)
3. [Input accuracy, NZD cost scenarios and connector evidence](COST.md)
4. [Reproduction](CHECKS.md) · [ERC](erc.txt) · [netlist](nets.xml) · [results](results.txt) · [pin checks](verify.py) · [models](model.py)

KiCad 9.0.2 reported no ERC errors or warnings. Independent pin contracts matched 43 connected nets and 229 pins. All eight intentional changes were detected. All 88 reference/value pairs matched. Repeated scripts reproduced the saved results.

## Supervisor decisions

- The 60 V and 100 V steps screen at 34.8 V and 51.2 V on VA if cutoff completes in 12 µs with ≥6.6 µF effective capacitance under the stated assumptions. Confirm actual turn-off, hot MOSFET SOA, controller pin tracking, short and reverse faults. The 100 V pre-ballast fault exceeds the fuse interrupt screen.
- Confirm input dropout and startup, cold/hot capacitance, control response, RF load steps, reset and thermal headroom. A sustained 11 V input can cause shutdown.
- Confirm hot leakage, shared-amplifier fault impact, source loading, connector fit and actual part prices. No new Toyota fit evidence. Costs are scenarios, not quotes.

No physical tests or compliance claims. Await review before the next step.
