"""Independent pin contracts. No BOM input. Python 3.9+, KiCad 9."""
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
    pin('D1','POS FUSED')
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
    for i in [*range(7,15),18]:pin(f'C{i}','V33 RTN')
    for i,pair in enumerate(['BUS UV','UV RTN','TON RTN','V33 PG','V33 FB','FB RTN','SW RAMP','V33 RTN','V33 CHIP_EN'],1):pin(f'R{i}',pair)
    for ch,first,amp,cap,fb,out in [('A',10,2,15,26,'BUF'),('P',17,6,17,28,'P_BUF')]:
        div=ch+'_DIV'
        for i,pair in enumerate(['TEST MID','MID DIV','DIV g','DIV g'],first):
            pin(f'R{i}',' '.join(ch+'_'+a if a!='g' else 'RTN' for a in pair.split()))
        pin(f'C{cap}',div+' RTN')
        pin(f'U{amp}',f'{out} RTN {div} {ch}_FB V33')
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
        subprocess.run(['kicad-cli','sch',*args,'-o',out,'CRU02.kicad_sch'],check=True,stdout=subprocess.PIPE)
    actual=parse(out)
check(actual)
check(parse('nets.xml'))
print('ERC clean. Fresh and stored XML match independent contracts:',len(actual),'nets,',sum(map(len,actual.values())),'pins')
for key,pin in [('A_TEST','J1.4'),('POS','D1.2'),('V33','U7.1'),('P_DIV','U6.3')]:
    try:check(dict(actual,**{key:actual[key]^{pin}}))
    except ValueError:print('Detected in-memory change',key,pin)
    else:raise RuntimeError('missed mutation')
