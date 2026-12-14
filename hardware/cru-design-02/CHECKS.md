# Independent review guide

[CRU-02 assignment](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/project-docs/docs/Car-Reading-Unit/CRU-02-Codex-Brief.md). Reviewed CRU-01 [analysis](../cru-design-01/REVIEW.md), [register](../cru-design-01/SIGNALS.md), [native schematic](../cru-design-01/CRU01.kicad_sch) and [netlist](../cru-design-01/nets.xml). Base workflow inspection found push filters for named draft/Vosk branches and a secret-test workflow path only, plus manual dispatch. No matching push trigger for this change.

## Reproduction

Run in this directory with KiCad 9.0.2, standard symbol configuration and Python 3.9+. Keep project, local symbol table and library together. No ERC exclusions. No PCB or DRC.

```sh
set -eu
tmp=$(mktemp -d)
kicad-cli version
kicad-cli sch erc --exit-code-violations -o "$tmp/erc.txt" CRU02.kicad_sch
kicad-cli sch export netlist --format kicadxml -o "$tmp/nets.xml" CRU02.kicad_sch
kicad-cli sch export pdf -o "$tmp/CRU02.pdf" CRU02.kicad_sch
python3 verify.py > "$tmp/results.txt"
python3 model.py >> "$tmp/results.txt"
diff -u results.txt "$tmp/results.txt"
```

[verify.py](verify.py) compares fresh and archived XML with a separately written pin contract, independent of the BOM and schematic generation. Four in-memory mutations exercise crossed input, diode, reset and missing sense pin detection. No changes to source during negative controls. Unused NC records excluded. Pin contracts cannot prove the custom symbols match physical packages. All 64 exported reference/value pairs also matched BOM rows in a separate comparison. This does not verify order codes. [model.py](model.py) is arithmetic and time-stepped behavioral simulation. It is independent of the XML, so reconcile component changes manually. No SPICE, physical calibration, measurements, vehicle tests or compliance evidence.

## Cost and expansion

[BOM.csv](BOM.csv) specifies candidate manufacturer numbers for every component. TP1/2 are conceptual copper nodes, J2 unpopulated. Connector choices and pin numbers apply only to the design example. Check every order suffix, passive tolerance, voltage and pulse rating, availability, mating set and assembler library before approval. No stock or price quotes. D1 axial and J1 locking header add through-hole assembly. Compare [turnkey](https://jlcpcb.com/pcb-assembly) with separate connector/diode installation.

CRU-01 one-bank IC allowance NZ$23.46–31.46 ex GST/freight. Removing the $1.90 quad, allowing $2–6 per precision single and $2–5 supervisor gives $27.56–46.56 for revised ICs only. These are planning assumptions. No credit for extra channels, lower TVS cost or cheaper assembly. Add polymer bulk, protected branch components, harness, enclosure and test separately. Two precision stages replace one quad but preserve independent population. A switch adds one package per four channels without curing ground error.

One radio, four possible ADC addresses, four inputs per converter. To expand, remove unused ADC ground ties, repeat dividers and amplifiers on unique nets, and reassess ADC throughput, calibration and I²C rise time. Reuse U4B only after removing existing parking ties and providing separate hysteresis, pullup and capture GPIO. 16 analog + 8 pulse would need 24 precision singles at $48–144 just for those amplifiers vs $7.60 for the old four analog quads. Compare precision dual/quad packages before scaling. Re-budget heat, fault current, off leakage and connector count. No capacity commitment or vehicle transmission.
