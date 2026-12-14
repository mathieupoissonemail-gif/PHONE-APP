"""CRU-04 screening only. SI internally. No device or harness models."""
from itertools import product
from math import exp, log, pi
def report(name,*values):print(name,*(round(v,6) for v in values))
def parallel(a,b):return a*b/(a+b)
# 1% per resistor includes an assumed drift and aging allowance
lo,hi=.99,1.01
for nt,nb in [(2,2),(1,2),(2,1)]:
    t=510e3*nt*lo
    b=3000*hi/nb
    report('top/shunt counts, |pin| at 60.25 V + 100 nA, max uA',nt,nb,(60.25/t+1e-7)*parallel(t,b),60.25/t*1e6)
report('upper bound off mV, 5.25 + 16.25 V, then two 60.25 V, one short',21.5/(1020*lo)*1010,60.25*1.5/(510*lo)*1010)
g=1500/1021500
report('analog gain, pulse gain',301*g,101*g*10/43)
for leak in [2e-10,1e-9,1e-8,1e-7]:
    report('leak nA, source equivalent mV',leak*1e9,leak*1020e3*1000)
for v in [0,5,16]:
    corners=[]
    for a,b,c,d,e,f,h in product((lo,hi),repeat=7):
        t=1020e3*a
        r=1500*b
        sign=1 if e>1 else -1
        node=((v+.25*sign)/t+sign*1e-9)*parallel(t,r)+sign*30e-6
        out=node*(1+(100 if v==16 else 300)*c/d)
        corners.append(out if v!=16 else out*10*f/(33*h+10*f))
    report('input V, linear min/max V before clipping',v,min(corners),max(corners))
report('U4 ceiling at 3V, including 50nA',3*(10*hi)/(33*lo+10*hi)+50e-9*10100)
for high in [True,False]:
    tr=[]
    for v,a,b,c,d,e in product((3,3.6),(lo,hi),(lo,hi),(lo,hi),(lo,hi),(lo,hi)):
        rh=330e3*c+(10e3*d if high else 0)
        q=parallel(parallel(130e3*a,6800*b),rh)
        tr.append((v/(130e3*a)+(v if high else (0 if d<1 else .4))/rh)*q+(.006 if e>1 else -.006))
    report('REF with error, V, output high='+str(high),min(tr),max(tr))
# 1 us sampled cascade with exact update of each individual pole
for freq,volts,duty,gbw in [(f,12,.5,350000) for f in (100,1000,5000,10000,25000)]+[(1000,12,.05,245000),(1000,5,.5,350000),(1000,12,.5,245000)]:
    half=500000//freq
    x=y=0
    high=True
    edges=[]
    for us in range(10*half):
        x+=((volts if us%(2*half)<2*half*duty else 0)*g-x)*(1-exp(-1e-6/(parallel(1020e3,1500)*1e-8)))
        y+=(x*101-y)*(1-exp(-2*pi*gbw/101*1e-6))
        rh=340000 if high else 330000
        ref=(3.3/130000+(3.3 if high else .1)/rh)/(1/130000+1/6800+1/rh)
        if (y*10/43>ref)==high:
            high=not high
            edges.append(us+1)
    print('Pulse Hz V duty GBW, edges/10, first us',freq,volts,duty,gbw,len(edges),edges[:4])
# 3 poles, stress 30% lower GBW, 20% larger C, gain corner
taus=[1515*1.2e-6,(1+300*hi/lo)/(2*pi*245000),101*12e-9]
state=[0.]*3
for us in range(1,30001):
    src=1.
    for i,tau in enumerate(taus):
        state[i]+=(src-state[i])*(1-exp(-1e-6/tau))
        src=state[i]
    if 1-src<2**-17:
        report('Analog 17-bit settling us',us)
        break
else:raise RuntimeError('settling failure')
# synthetic two-point calibration, arbitrary systematic gain and offset
def code(v):return round((.449*v+.006)/.000125)
a,b=code(1),code(4.5)
report('Calibration codes at 1/4.5, test 2.345 V, recovered V',a,b,code(2.345),1+3.5*(code(2.345)-a)/(b-a))
# Aggregate current into a hypothetical zero-volt sink. No shunt credit.
for a,p in [(1,1),(16,8)]:
    for case,total in [('normal',5.25*a+16.25*p),('one series short at 16.25',5.25*a+16.25*(p+1)),
                       ('stress',60.25*(a+p)),('stress one short',60.25*(a+p+1)),
                       ('stress one short per channel',120.5*(a+p))]:
        current=total/1009800
        report(case+' A/P count, uA, V across 1010 ohm',a,p,current*1e6,current*1010)
for leak in (0,1,10,100):
    # Negative offset, 1% corners, independent adverse feedback bias.
    r=1020000*1.01
    b=1500*.99
    gain=1+300*.99/1.01
    floor=.25+r*leak*1e-9+(1+r/b)*(.085/gain+30e-6+1e-9*1010)
    report('leak nA, min source V to clear 85mV screen',leak,floor)
for c in (3.3,6.6,11):
    report('Ceff uF, VA 12 and 20us',c,*[100-76*exp(-t/(4.102*c)) for t in (12,20)])
report('Ceff uF to limit VA to 57V at 20us',20/4.102/log(76/43))
for v in (3.4,5,5.25):
    r=.5+.1+3.498+.72+.011+1.06
    for efficiency in (.70,.80):
        d=10.8**2-4*r*v*.65/efficiency
        report('rail, efficiency, BUS at 12V',v,efficiency,(10.8+d**.5)/2)
for v in (5,5.25):
    loss=(v-(3.3 if v==5 else 3.3*.968))*.65
    report('Vin, LDO loss W and Tj at 85C',v,loss,85+45.7*loss)
for rail,low,high in [('buck',1.181*(1+1.78*.994/1.006),1.242*(1+1.78*1.006/.994)),
                      ('LDO',3.3*.968,3.3*1.032)]:
    for c,esr in [(300,.015),(240,.020),(210,.040),(180,.080)]:
        for delay in (25,100):
            delta=.4*(esr+delay/c)
            report(rail+' uF mOhm us apply release',c,esr*1000,delay,low-delta,high+delta)
