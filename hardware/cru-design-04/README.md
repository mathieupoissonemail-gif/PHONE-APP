# CRU-04 | Independent review requested

**Hold approval.** Separate U2 and U6 remove a shared amplifier package. Neither power architecture clears the fault and transient screens. The two examples remain synthetic. TE identifies the proposed 178883 family as a 16-position plug. No vehicle pin assignments.

[Brief](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/1abc0054c1cc30e449d6ef518029beec1599fa54/docs/Car-Reading-Unit/CRU-04-Codex-Brief.md) · CRU-03 base d64b16049e984cb4e3eab5f9a1c63dd3251034b1, parent evidence 454bb709c0cbbeb890251dfdbb4ba4ad3956802b. Replayed prior verify.py and model.py with identical results. Inspected workflow triggers before push. They select unrelated branches, the secret workflow file itself or manual dispatch. Only hardware/cru-design-04 differs from base.

1. [Power and cost decision](DECISION.md) recorded first at fb7aaa811c10263224199388bf0c047e07c8544d, then refined in [evidence 5c9173e10a46be5e62555bf68fc2acac127ba4c4](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/5c9173e10a46be5e62555bf68fc2acac127ba4c4).
2. [Connector drawings and fit](FIT.md) · [Input faults and calibration](INPUTS.md)
3. [Schematic PDF](CRU04.pdf) · [KiCad](CRU04.kicad_sch) · [BOM](BOM.csv). Keep project and local library together. Power section retained for analysis only.
4. [ERC](erc.txt) · [XML](nets.xml) · [Results](results.txt) · [Pin contract](verify.py) · [Model](model.py)

KiCad 9.0.2 reported zero errors and warnings. 43 connected nets, 233 connected pins, 90 BOM reference/value pairs and both DBV pin name maps matched. All ten in-memory changes were rejected. The contract extends CRU-03's hand-coded map independently of BOM generation. It skips isolated NC nets. No package fit or electrical safety inference. Python uses static bounds and sampled first-order models with explicit parameters. No closed-loop semiconductor simulation or physical testing.

Run here with Python 3.9+ and configured KiCad 9 libraries.

~~~sh
set -eu
tmp=$(mktemp -d)
kicad-cli sch erc --exit-code-violations -o "$tmp/erc.txt" CRU04.kicad_sch
kicad-cli sch export netlist --format kicadxml -o "$tmp/nets.xml" CRU04.kicad_sch
kicad-cli sch export pdf -o "$tmp/CRU04.pdf" CRU04.kicad_sch
python3 verify.py > "$tmp/results.txt"
python3 model.py >> "$tmp/results.txt"
diff -u results.txt "$tmp/results.txt"
~~~

[PDF source fingerprints](sources.sha256) use local aliases for the links in the reports. jp and spec denote TE 108-5342-3 and 114-8005, cd numbers identify TE drawings, guide is TIDUC41A, opa is OPA333-Q1 and ewd.pdf is the Toyota extract. Manufacturer revisions can change.

Prioritize the source-side fuse, hot MOSFET and bias tracking, both radio step polarities, cold restart, permitted loading and exact connector drawings. No PCB, procurement, firmware, application, build, release or vehicle work. Await supervisor review.
