"""Recheck saved CRU-01 evidence with KiCad 9, Python 3 and Poppler."""
import csv
import hashlib
from pathlib import Path
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET

if not __debug__:
    raise RuntimeError("Assertions must be enabled")

def run(*args):
    return subprocess.check_output(args)

def normalized(path):
    root = ET.parse(path)
    for query in ('design/date', 'design/source', 'libraries/library/uri'):
        for element in root.findall(query):
            element.text = '' if query == 'design/date' else Path(element.text).name
    return ET.tostring(root.getroot())

def raster(pdf):
    return hashlib.sha256(run('pdftoppm','-scale-to','2400','-singlefile',pdf)).hexdigest()

print('KiCad',run('kicad-cli','version').decode().strip())
with tempfile.TemporaryDirectory() as folder:
    tmp = Path(folder)
    sch = 'CRU01.kicad_sch'
    def export(name,*args):
        path = tmp/name
        run('kicad-cli','sch',*args,'-o',path,sch)
        return path
    report = export('erc.txt','erc','--exit-code-violations')
    print(report.read_text().strip().splitlines()[-1].strip())
    xml = export('nets.xml','export','netlist','--format','kicadxml')
    assert normalized(xml) == normalized('nets.xml')
    root = ET.parse(xml)
    with open('BOM.csv') as f:
        rows = list(csv.reader(f))[1:]
    parts = root.findall('components/comp')
    assert len(parts) == len(rows) == 59
    assert sorted((c.get('ref'),c.findtext('value')) for c in parts) == sorted(
        (ref,value) for ref,value,_ in rows)
    pins = {}
    for net in root.findall('nets/net'):
        for node in net.findall('node'):
            key = (node.get('ref'),int(node.get('pin')))
            assert key not in pins
            pins[key] = net.get('name').removeprefix('/')
    for ref,_,mapping in rows:
        for number,name in enumerate(mapping.split(),1):
            actual = pins.pop((ref,number))
            if name == '-':
                assert actual.startswith('unconnected-')
            else:
                assert actual == name
    assert not pins
    print('Normalized XML, 59 values and all BOM pin records match')
    pdf = export('review.pdf','export','pdf')
    digest = raster(pdf)
    assert digest == raster('CRU01.pdf')
    print('Matching page raster SHA256',digest)
    assert run(sys.executable,'verify.py') == Path('checks.txt').read_bytes()
    print('Connectivity, deliberate bridge rejection and numerical model reproduced')

# Synthetic envelope only. R17/18 low, R19 high, outward comparator bias.
top, bottom = 1020000*.999, 68000*1.001
pin = 16*bottom/(top+bottom) + 50e-9*(top*bottom/(top+bottom)+10100)
print(f'Pulse corner {pin:.6f} V, margin at 3 V rail {(1-pin)*1000:.3f} mV')
print(f'Ideal off-state clamp sum {1e6*sum((v-.6)/1020000-.6/r for v,r in [(5,820000),(16,68000)]):.3f} uA')
