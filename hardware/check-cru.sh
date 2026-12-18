#!/usr/bin/env bash
# Run from any directory in a trusted checkout. No vehicle or network access.
set -euo pipefail
cd "$(dirname "$0")"
export PYTHONDONTWRITEBYTECODE=1
unset PYTHONOPTIMIZE
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
export HOME="$tmp"
cp -R cru-design-0{4,5,6,7} cru-plan "$tmp/"
cd "$tmp"
kicad-cli version
for rev in 05 06 07; do
  (
    cd "cru-design-$rev"
    echo "CRU-$rev"
    kicad-cli sch erc --exit-code-violations -o erc.txt "CRU$rev.kicad_sch" | tail -2
    mv nets.xml saved.xml
    kicad-cli sch export netlist --format kicadxml -o nets.xml "CRU$rev.kicad_sch"
    python3 - <<'PY'
import xml.etree.ElementTree as ET
def snapshot(file):
    root=ET.parse(file)
    parts=sorted((c.get('ref'),c.findtext('value'),c.find("property[@name='dnp']") is not None) for c in root.findall('.//comp'))
    wiring=sorted((n.get('name'),p.get('ref'),p.get('pin')) for n in root.findall('.//net') for p in n)
    return parts,wiring
assert snapshot('saved.xml')==snapshot('nets.xml'), 'stale export'
PY
    python3 verify.py
    if [[ -f screen.py ]]; then python3 screen.py > results.log; fi
  )
done
(cd cru-design-06 && python3 profiles.py)
(cd cru-design-07 && python3 -m unittest -v)
(cd cru-plan && python3 check.py)
