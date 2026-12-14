# Reproduce CRU-03

[Assignment](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/project-docs/docs/Car-Reading-Unit/CRU-03-Codex-Brief.md). Reviewed CRU-02 [inputs](../cru-design-02/INPUTS.md), [power](../cru-design-02/POWER.md), [checks](../cru-design-02/CHECKS.md), [schematic](../cru-design-02/CRU02.kicad_sch) and [BOM](../cru-design-02/BOM.csv). At base cc351a604967324b0e048ed6badac06aaef58486 inspected all workflow triggers before creating the branch. Push filters are for other named draft/Vosk branches or changes to step-1-2-secret-test.yml itself. Remaining triggers manual.

Use KiCad CLI 9.0.2 with standard libraries configured and Python 3.9+ with assertions enabled. Keep project, local library and sym-lib-table together. Run in this directory.

```sh
set -eu
tmp=$(mktemp -d)
kicad-cli version
kicad-cli sch erc --exit-code-violations -o "$tmp/erc.txt" CRU03.kicad_sch
kicad-cli sch export pdf -o "$tmp/CRU03.pdf" CRU03.kicad_sch
kicad-cli sch export netlist --format kicadxml -o "$tmp/nets.xml" CRU03.kicad_sch
python3 verify.py > "$tmp/results.txt"
python3 model.py >> "$tmp/results.txt"
diff -u results.txt "$tmp/results.txt"
```

[verify.py](verify.py) reruns ERC and exports its own fresh XML. A manually specified pin map independent of the BOM checks fresh and archived connected nets. It ignores isolated no-connect records. Eight in-memory perturbations test both sense paths, D1, reset, exposed pad, cutoff mode, MOSFET direction and shunt. The archived XML reference/value comparison does not authenticate physical pinouts or manufacturer order codes. TP1–3 are logical power declarations, J2 DNP. R25's 2 W label is the circuit design requirement. The BOM specifies an LTO100 candidate subject to actual cooling. No footprint approval, DRC or PCB.

[model.py](model.py) uses explicit parameters independent of the netlist. Reconcile changes manually. Calculations include static corners, conditional upper bounds and cost scenarios. Numerical simulations include first-order ADC and pulse chains and prescribed MOSFET turn-off. These are not closed-loop semiconductor simulations. No measurements, fabrication or vehicle work. Independent reviewer should verify especially the new U8 pin contract, short clearing, hot SOA, effective capacitance, controller differential stress, radio droop and dual-amplifier error assumptions.
