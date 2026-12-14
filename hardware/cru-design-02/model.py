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
for vs,z,ms in [(60,10,1),(60,2,100),(100,1,400)]:
    # 25C, ideal 36.7..53.3 clamp conditional on pulse rating
    i=(vs-36.7)/z
    vc=min(53.3,max(36.7,vs/2))
    p=vc*(vs-vc)/z
    report('Vs Z ms clamp-only A W J I2t',vs,z,ms,i,p,p*ms/1000,i*i*ms/1000)
f=3.228*2500/33.2*1000
report('kHz, CA min nF, CB min pF for 75us',f/1000,1e10/(f*parallel(169000,100000)),75e6/(3*169000))
for v in [7.6,12,53.3,80]:
    t=3.228/v/f
    report('BUS V, ton ns, ramp mV, ripple A, Cmin uF at 0.5%',v,t*1e9,t*(v-3.228)/330e-9,t*(v-3.228)/68e-6,1e6*t*(v-3.228)/68e-6/(8*f*.005*3.228))
for dt in [25,75,100,200]:
    report('0.4 A step us, droop V, from 3.23 V',dt,.4*(dt/240+.02),3.23-.4*(dt/240+.02))
report('Start A, 372uF 3.45V 1.75ms + 50mA',372e-6*3.45/.00175+.05)
for vref,a,b in [(1.181,.994,1.006),(1.218,1.006,.994)]:
    report('Vout before ramp, FB pair 0.6% total',vref*(1+1.69*a/b))
for v in (1.35,1.44,1.45,1.55):
    report('EN V and BUS range',v,v*(1+4.7*lo/hi),v*(1+4.7*hi/lo))
for eff in [.8,.7]:
    loss=3.3*.65*(1/eff-1)
    i=3.3*.65/(eff*8)
    report('eff, loss W, IC Tj at 85C/60K/W, Ibus at 8V, diode W, filter W',eff,loss,85+60*loss,i,1.2*i,i*i)
# RC hot plug and surge. Ideal 1 V rectifier, 40 V TVS knee, no wiring L.
# 0.05 us zero-order input, Euler updates. Includes filter charging.
for vs,z,us,initial in [(16,.5,200,0),(60,10,1000,12),(60,2,100000,12)]:
    bus=initial
    i2t=energy=heat=peak=0
    dt=5e-8
    for _ in range(us*20):
        pos=min(40,(vs-1+bus*z)/(1+z))
        current=(vs-1-pos)/z
        ic=pos-bus
        bus+=dt*ic/4.5e-6
        peak=max(peak,current)
        i2t+=dt*current**2
        heat+=dt*ic**2
        energy+=dt*pos*max(current-ic,0)
    report('Ideal no-load, V Z us peakA finalBUS I2t TVS_J R25_J',vs,z,us,peak,bus,i2t,energy,heat)
