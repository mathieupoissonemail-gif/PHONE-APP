"""Verify the exported CRU07 netlist against the two CSV tables."""
import csv
from pathlib import Path
import xml.etree.ElementTree as ET

root = ET.parse('nets.xml')
def pins(tree):
    return {(n.get('ref'),int(n.get('pin'))):net.get('name') for net in tree.findall('.//net') for n in net}
p = pins(root)
rows = list(csv.DictReader(open('J3-pinout.csv')))
assert [int(r['Contact']) for r in rows] == list(range(1,41))
assert sum(k[0]=='J3' for k in p)==40
for i,row in enumerate(rows,1):
    net = {1:'A_DIV',3:'P_DIV'}.get(i,'NC')
    assert row['Net']==net
    if net=='NC':
        assert p['J3',i].startswith('unconnected-') and list(p.values()).count(p['J3',i])==1
    else:
        assert p['J3',i]=='/'+net
for net, contacts in {
    'IGN':'J1.1','RTN':'J1.2 U9.5 U9.10 U9.12 U9.13 U9.15 U9.16 C30.2 C31.2 C32.2 U3.1',
    'V33':'U9.1 U9.7 U9.8 U9.14 C30.1 C31.1 C32.1 R15.1 R16.1',
    'SCL':'U9.4 U5.17 U3.10 R16.2','SDA':'U9.6 U5.12 U3.9 R15.2',
    'A_TEST':'H1.1 R10.1','A_MID':'R10.2 R11.1','A_DIV':'R11.2 U2.3 J3.1',
    'P_TEST':'H1.2 R17.1','P_MID':'R17.2 R18.1','P_DIV':'R18.2 U6.3 J3.3'
}.items():
    for contact in contacts.split():
        ref,num=contact.split('.')
        assert p[ref,int(num)]=='/'+net,contact
for i in (2,3,9,11):
    assert p['U9',i].startswith('unconnected-')
assert {k for k in p if k[0]=='J1'}=={('J1',1),('J1',2)}
bom={r['Ref']:r for r in csv.DictReader(open('BOM.csv'))}
assert all(c.get('ref') in bom for c in root.findall('.//comp'))
for r in ('R10','R11','R17','R18'):
    assert bom[r]['Location']=='Harness only'
print('PASS: 40 header contacts, 38 isolated, 2 measurement paths, separate power, sensor and BOM')
base=Path('../cru-design-06/nets.xml')
if base.exists():
    for key,net in pins(ET.parse(base)).items():
        if not net.startswith('unconnected-'):
            assert p[key]==net,(key,net)
    print('PASS: all previously connected pins outside J1 retain CRU-06 nets')
for contact,net in {('R41',1):'/V33',('R41',2):'/BIAS_MID',('R42',1):'/BIAS_MID',('R42',2):'/A_DIV'}.items():
    assert p[contact]==net
for ref,value in {'R26':'270k','R21':'270k','R22':'4k7','R41':'1M8','R42':'1M8','R27':'1k','R23':'330k','R24':'10k','R28':'100k','R29':'1k','R30':'33k','R31':'10k'}.items():
    assert root.find(f".//comp[@ref='{ref}']/value").text == value == bom[ref]['Value or role']
print('PASS: bias chain, gain and pulse network values')
added={'J4','U10','R43','R44','R45','R46','C33'}
for ref in added:
    c=root.find(f".//comp[@ref='{ref}']")
    assert c.find("property[@name='dnp']") is not None and bom[ref]['Fit']=='DNP'
for ref,nets in {
    'J4':'EXT_A RTN EXT_B RTN','U10':'IN_A RTN IN_B RX_B V33 RX_A',
    'C33':'V33 RTN','R43':'EXT_A IN_A','R44':'EXT_B IN_B',
    'R45':'IN_A RTN','R46':'IN_B RTN'}.items():
    assert [p[ref,i] for i in range(1,len(nets.split())+1)]==['/'+n for n in nets.split()]
for index,side in enumerate('AB',5):
    assert p['U5',index]=='/RX_'+side
    for name,count in [('RX_',2),('IN_',3),('EXT_',2)]:
        assert list(p.values()).count('/'+name+side)==count
print('PASS: seven optional parts DNP, two distinct buffered RX paths, no J4 supply')
