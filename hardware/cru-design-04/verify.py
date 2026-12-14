"""Independent pin contracts. Connectivity independent of BOM. Python 3.9+, KiCad 9."""
from pathlib import Path
import subprocess, tempfile, xml.etree.ElementTree as ET
def contract():
    nets={}
    def pin(ref, names):
        for i,name in enumerate(names.split(),1):
            if name!='-':
                nets.setdefault(name,set()).add(f'{ref}.{i}')
    pin('J1','IGN RTN A_TEST P_TEST')
    pin('J2','RTN SDA SCL V33')
    pin('F1','IGN FUSED')
    pin('D1','RAW FUSED')
    pin('C19','RAW RTN')
    pin('Q1','HG HV VA')
    pin('Q2','DG CATH VA')
    pin('R32','RAW HV')
    pin('R33','RAW VS')
    pin('D3','VS RTN')
    pin('D4','VS VA')
    pin('C20','VS RTN')
    pin('TP3','VS')
    pin('C21','CAP VS')
    pin('R34','RAW OV')
    pin('R35','OV RTN')
    pin('R36','HG SLEW')
    pin('C22','SLEW RTN')
    pin('R37','CATH POS')
    pin('R38','CATH CSP')
    pin('R39','ILIM RTN')
    pin('R40','VA RTN')
    pin('C23','TMR RTN')
    for i in range(24,29):pin(f'C{i}','VA RTN')
    pin('C29','POS RTN')
    # TI Table 5-1, pin 16 selects disconnect, EP must float
    pin('U8','DG VA - VS OV VS VS - TMR - ILIM - RTN HG VA RTN - CATH POS CSP - VS CAP CATH -')
    pin('U2','BUF RTN A_DIV A_FB V33')
    pin('U6','P_BUF RTN P_DIV P_FB V33')
    pin('C18','V33 RTN')
    pin('D2','POS RTN')
    pin('R25','POS BUS')
    pin('TP2','BUS')
    pin('TP1','V33')
    pin('U1','RTN BUS UV TON FB PG BST SW RTN')
    pin('L2','SW V33')
    pin('C4','BST SW')
    pin('C5','RAMP V33')
    pin('C6','RAMP FB')
    for i in (1,2,3):pin(f'C{i}','BUS RTN')
    for i in range(7,15):pin(f'C{i}','V33 RTN')
    for i,pair in enumerate(['BUS UV','UV RTN','TON RTN','V33 PG','V33 FB','FB RTN','SW RAMP','V33 RTN','V33 CHIP_EN'],1):pin(f'R{i}',pair)
    for ch,first,amp,cap,fb,out in [('A',10,2,15,26,'BUF'),('P',17,6,17,28,'P_BUF')]:
        div=ch+'_DIV'
        for i,pair in enumerate(['TEST MID','MID DIV','DIV g','DIV g'],first):
            pin(f'R{i}',' '.join(ch+'_'+a if a!='g' else 'RTN' for a in pair.split()))
        pin(f'C{cap}',div+' RTN')

        pin(f'R{fb}',out+' '+ch+'_FB')
        pin(f'R{fb+1}',ch+'_FB RTN')
    pin('R14','BUF ADC0')
    pin('C16','ADC0 RTN')
    pin('U3','RTN - RTN ADC0 RTN RTN RTN V33 SDA SCL')
    pin('R15','V33 SDA')
    pin('R16','V33 SCL')
    pin('R30','P_BUF P_IN')
    pin('R31','P_IN RTN')
    pin('U4','CAPTURE P_IN REF RTN REF RTN - V33')
    for i,pair in enumerate(['V33 REF','REF RTN','CAPTURE REF','V33 CAPTURE'],21):pin(f'R{i}',pair)
    pin('U7','CHIP_EN RTN V33 - V33 V33')
    for name,num in zip('RTN V33 CHIP_EN CAPTURE SDA SCL RTN RTN'.split(),[1,2,3,4,12,17,40,41]):
        nets[name].add('U5.'+str(num))
    return nets
def check(actual):
    expected=contract()
    if actual!=expected:
        raise ValueError({k:actual.get(k,set())^expected.get(k,set()) for k in actual.keys()|expected.keys() if actual.get(k)!=expected.get(k)})
def parse(path):
    return {n.get('name').lstrip('/'):{p.get('ref')+'.'+p.get('pin') for p in n} for n in ET.parse(path).findall('nets/net') if not n.get('name').startswith('unconnected-')}
with tempfile.TemporaryDirectory() as tmp:
    for args in [['erc','--exit-code-violations'],['export','netlist','--format','kicadxml']]:
        out=Path(tmp)/'out'
        subprocess.run(['kicad-cli','sch',*args,'-o',out,'CRU04.kicad_sch'],check=True,stdout=subprocess.PIPE)
    actual=parse(out)
check(actual)
check(parse('nets.xml'))
print('ERC clean. Fresh and stored XML match independent contracts:',len(actual),'nets,',sum(map(len,actual.values())),'pins')
for key,pin in [('A_TEST','J1.4'),('POS','D1.2'),('V33','U7.1'),('P_DIV','U6.3'),('A_FB','U6.4'),('V33','C18.1'),('RTN','U8.25'),('OV','U8.16'),('VA','Q1.2'),('CATH','R37.1')]:
    try:check(dict(actual,**{key:actual[key]^{pin}}))
    except ValueError:print('Detected in-memory change',key,pin)
    else:raise RuntimeError('missed mutation')
import csv
with open('BOM.csv') as f:rows=list(csv.reader(f))[1:]
parts={c.get('ref'):c.findtext('value') for c in ET.parse('nets.xml').findall('components/comp')}
if len(parts)!=len(rows) or parts!={r[0]:r[1] for r in rows}:
    raise ValueError("BOM mismatch")
print('Stored XML references and values match BOM:',len(rows))
with tempfile.TemporaryDirectory() as tmp:
    xml=Path(tmp)/'fresh.xml'
    subprocess.run(['kicad-cli','sch','export','netlist','--format','kicadxml','-o',xml,'CRU04.kicad_sch'],check=True)
    fresh=ET.parse(xml)
    values={c.get('ref'):c.findtext('value') for c in fresh.findall('components/comp')}
    if values!=parts:raise ValueError('fresh BOM mismatch')
    for ref in ['U2','U6']:
        lib=fresh.find(f"libparts/libpart[@part='{ref}']")
        names={p.get('num'):p.get('name') for p in lib.findall('pins/pin')}
        if names!=dict(zip('12345',['OUT','V-','IN+','IN-','V+'])):raise ValueError(names)
print('Fresh BOM values and both DBV symbol pin names match')
