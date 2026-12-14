"""Run with Python 3 from this directory. Idealized RC model, SI units."""
import csv, math, subprocess, tempfile, xml.etree.ElementTree as ET
from pathlib import Path
with tempfile.TemporaryDirectory() as tmp:
    xml = Path(tmp)/'nets.xml'
    for args in [['erc','--exit-code-violations','-o',tmp+'/erc.txt'],
                 ['export','netlist','--format','kicadxml','-o',xml]]:
        subprocess.run(['kicad-cli','sch',*args,'CRU01.kicad_sch'],check=True,stdout=subprocess.PIPE)
    root=ET.parse(xml)
    actual={n.get('name').removeprefix('/'):sorted(p.get('ref')+'.'+p.get('pin') for p in n)
            for n in root.findall('nets/net') if not n.get('name').startswith('unconnected-')}
expected={}
with open('BOM.csv') as f:
    rows=list(csv.reader(f))[1:]
for ref,value,nets in rows:
    for i,name in enumerate(nets.split(),1):
        if name!='-':
            expected.setdefault(name,[]).append(f'{ref}.{i}')
expected={k:sorted(v) for k,v in expected.items()}
def check(n):
    assert n['A_TEST']==['J1.3','R10.1'] and n['P_TEST']==['J1.4','R17.1']
    assert n['ADC0']==['C16.1','R14.2','U3.4']
    assert n['CAPTURE']==['R23.1','R24.2','U4.1','U5.4']
    assert n==expected
check(actual)
try:
    check(dict(actual,A_TEST=actual['A_TEST']+actual['P_TEST']))
except AssertionError:
    print('Negative control: synthetic input bridge rejected in memory')
else:
    raise RuntimeError('missed bridge')
print('ERC clean;',len(rows),'parts;',len(actual),'connected nets agree with BOM')
for name in sorted(actual):
    print(name,*actual[name])
top=1020000
for name,bottom,c,vin in [('A',820000,10e-9,5),('P',68000,220e-12,16)]:
    gain=bottom/(bottom+top)
    tau=gain*top*c
    print('%s: Rin %.0f ohm, Vnode %.5f V, tau %.3f us, 17ln2 settling %.4f ms'%
          (name,top+bottom,gain*vin,tau*1e6,17000*math.log(2)*tau))
    for v,rail in [(vin,0),(60,3.3),(-60,3.3)]:
        cl=min(max(v*gain,-.6),rail+.6)
        print(' Vin %g rail %g source %.3f uA clamp %.3f uA'%(v,rail,1e6*(v-cl)/top,1e6*((v-cl)/top-cl/bottom)))
# Numerical transient, ideal comparator with output feedback, 1 us samples.
for f in [100,1000,10000,25000,100000]:
    high=True
    node=0
    events=[]
    half=500000//f
    for us in range(10*half):
        target=12*gain if us//half%2==0 else 0
        node=target+(node-target)*math.exp(-1e-6/tau)
        ref=(3.3/100000+(3.3 if high else .1)/470000)/(1/100000+1/10000+1/470000)
        if (node>ref)==high:
            high=not high
            events.append(us+1)
    print(f,'Hz, transitions',len(events),'of 10, first us',events[:4])
    if f<=1000:
        assert len(events)==10
