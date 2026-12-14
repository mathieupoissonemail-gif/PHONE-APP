"""CRU-02 screening only. SI internally. No device or harness models."""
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
for freq in (100,1000,5000,10000,25000):
    half=500000//freq
    x=y=0
    high=True
    edges=[]
    for us in range(10*half):
        x+=((12 if us//half%2==0 else 0)*g-x)*(1-exp(-1e-6/(parallel(1020e3,1500)*1e-8)))
        y+=(x*101-y)*(1-exp(-2*pi*350000/101*1e-6))
        rh=340000 if high else 330000
        ref=(3.3/130000+(3.3 if high else .1)/rh)/(1/130000+1/6800+1/rh)
        if (y*10/43>ref)==high:
            high=not high
            edges.append(us+1)
    print('Pulse Hz, edges/10, first us',freq,len(edges),edges[:4])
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
a,b=code(.5),code(4.5)
report('Calibration codes at .5/4.5, test 2.345 V, recovered V',a,b,code(2.345),.5+4*(code(2.345)-a)/(b-a))
# Alternative shunts/gains. Keep protection pair.
for bottom in [3000,3900,5100]:
    report('shunt each, worst open pin V, source uV per uV offset',bottom,(60.25/1009800+1e-7)*parallel(bottom*hi,1009800),1+2040000/bottom)
# Independent voltage screens. Treat Q1 as fully enhanced until abrupt cutoff.
# Maximum step with no losses, no load, no assistance from D2 or post-capacitance.
print('Surge: Vs Rs ms | full-on peak A, VA12us VA20us, time65_us, R32_J, line_I2t, max_Q1_W, max_Q1_J12us')
for vs,z,ms in [(60,2,100),(100,1,400)]:
    r=3.3*.94
    t=(r+z)*6.6e-6
    i=vs/(z+r) # initial VA=0 for current envelope
    def va(us):return vs-(vs-24)*exp(-us*1e-6/t)
    pm=vs**2/(4*(r+z))
    report('step',vs,z,ms,i,va(12),va(20),-1e6*t*log((vs-65)/(vs-24)) if vs>65 else -1,i*i*r*12e-6,i*i*12e-6,pm,pm*12e-6)
    report('R33 W J / Zener W J / off Q1 J at 250uA',*((p,p*ms*.001)[k] for p in [(vs-44)**2/4950,vs**2/(4*4950)] for k in range(2)),vs*.00025*ms/1000)
    # Integration stress scenario. Q1 0.18 ohm then linear conductance ramp down.
    # Peak VDS*I pairs obey the load line. Flat 24 V initial VA, no load.
    for dt in [2e-8,1e-8]:
        v=24.
        energy=peak=0
        for n in range(round(12e-6/dt)):
            gq=min(1.,(12e-6-n*dt)/5e-6)/.18
            cur=(vs-v)/(r+z+1/gq)
            power=cur**2/gq
            energy+=power*dt
            peak=max(peak,power)
            v+=cur*dt/6.6e-6
        report('simulation ns VApeak Q1_peak_W Q1_mJ',dt*1e9,v,peak,energy*1000)
for threshold in [.533,.573,.585,.63]:
    report('OV pin, RAW min/max',threshold,threshold*(1+50*lo/hi)-.021,threshold*(1+50*hi/lo)+.021)
for v in [11,12,16,24]:
    # BUS high root for constant power. Includes lead, F1, R32, hot FETs, shunt, R25.
    r=.5+.1+3.3*1.06+.72+.011+1.06
    for eff in [.7,.8]:
        a=v-1.2
        d=a*a-4*r*3.4*.65/eff
        if d<0:print('no equilibrium',v,eff);continue
        bus=(a+d**.5)/2
        i=(a-bus)/r
        report('input V eff BUS I R32_W buck_Tj85_60K/W',v,eff,bus,i,i*i*3.498,85+60*3.4*.65*(1/eff-1))
f=3.336*2500/33.2*1000
report('FSW kHz CAmin nF CBmin pF',f/1000,1e10/(f*parallel(178000,100000)),75e6/(3*178000))
for v in [7.57,12,24,53.3,80]:
    ton=3.336/v/f
    report('BUS, ton ns, ramp mV, ripple A at -20% L',v,ton*1e9,ton*(v-3.336)/330e-9,ton*(v-3.336)/54.4e-6)
vmin=1.181*(1+1.78*.994/1.006)
vmax=(1.218+.024)*(1+1.78*1.006/.994)
report('FB min, max incl 48mV pp ramp on high side',vmin,vmax)
for c,esr in [(300,.015),(240,.02),(210,.04),(180,.08)]:
    report('uF ohm, Vmin for +0.4A at 25/75/100/200us, release Vmax at 100us, reset budget us',c,esr,*[vmin-.4*(esr+d/c) for d in [25,75,100,200]],vmax+.4*(esr+100/c),c*((vmin-3.07*1.015)/.4-esr))
report('startup A 372uF 1.75ms',372e-6*vmax/.00175+.05)
# NZD illustrative planning prices, see COST.md
for a,p in [(4,2),(8,4),(16,8)]:
    n=a+p
    base=72+7*a/4+1.5*p/2+1.6*a+1.9*p
    report('analog pulse, NZD single dual economy_quad precision_quad, dual +/-30%',a,p,base+4*n,base+5*n/2,base+6*((n+3)//4),base+12*((n+3)//4),.7*(base+5*n/2),1.3*(base+5*n/2))
# Approximate COT response after two switching periods, no feedback-loop simulation
for c,esr in [(240,.02),(180,.08)]:
    for delay in [8,25]:
        for direction,vl in [('apply',7.57-3.6),('release',3.0)]:
            ramp=81.6*.4/vl # microseconds at +20% L, continuous drive
            delta=.4*(esr+(delay+ramp/2)/c)
            report(direction+' uF delay_us ramp_us extreme_V',c,delay,ramp,vmin-delta if direction=='apply' else vmax+delta)
for v in (10,25,50,75,100):
    report('100V load line Vds A W',v,(100-v)/4.102,v*(100-v)/4.102)
