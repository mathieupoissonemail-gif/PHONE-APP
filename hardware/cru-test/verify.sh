#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
export HOME="$tmp" TZ=UTC
config="$HOME/.config/kicad/9.0"
mkdir -p "$config" results
cp /usr/share/kicad/template/{sym,fp}-lib-table "$config/"
if [[ ${1:-} == --rebuild ]]; then
    /usr/bin/python3 generate.py
fi
exec > >(tee results/run.log) 2>&1
kicad-cli version
kicad-cli sch erc --exit-code-violations -o results/erc.txt divider.kicad_sch
kicad-cli pcb drc --schematic-parity --exit-code-violations -o results/drc.txt divider.kicad_pcb
kicad-cli sch export pdf -o results/divider.pdf divider.kicad_sch
kicad-cli sch export netlist --format kicadxml -o results/nets.xml divider.kicad_sch
/usr/bin/python3 - <<'PY'
import xml.etree.ElementTree as ET
root = ET.parse('results/nets.xml')
nets = {n.get('name'): sorted(p.get('ref')+'.'+p.get('pin') for p in n.findall('node'))
        for n in root.findall('nets/net')}
print(nets)
assert nets == {'/VIN':['J1.1','R1.1'], '/MID':['J1.2','R1.2','R2.1'], '/GND':['J1.3','R2.2']}
values = {c.get('ref'):c.findtext('value') for c in root.findall('components/comp')}
assert values['R1'] == values['R2'] == '10k'
PY
# Check that parity actually catches a wrong component value.
cp divider.kicad_{sch,pcb,pro} "$tmp/"
sed -i '0,/"10k"/s//"22k"/' "$tmp/divider.kicad_pcb"
rc=0
kicad-cli pcb drc --schematic-parity --exit-code-violations -o results/negative-control.txt "$tmp/divider.kicad_pcb" || rc=$?
grep -q '22k' results/negative-control.txt
test "$rc" = 5
echo "PASS - rejected deliberate 22k mismatch in temporary copy (exit $rc)"
