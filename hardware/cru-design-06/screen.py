"""DC and timing screens, no vehicle drive, no device guarantees."""
from itertools import product
from math import exp,pi,inf
def dc(v,supply,delta,leak,offset,top,bottom,bias,fb,ground,new=True):
    series=1020000*top
    feed=3600000*bias if new else inf
    node=((v+delta)/series+supply/feed+leak)/(1/series+1/(1500*bottom)+1/feed)
    return (node+offset)*(1+(270 if new else 300)*fb/ground)
for v in (0,.1,.2,.5,.8,1,3.4,4.6,5):
    for new in (False,True):
        cases=[(dc(v,rail,d,l,o,*r,new),rail) for rail,d,l,o in product((3,3.6),(-.25,.25),(-1e-7,1e-7),(-30e-6,30e-6)) for r in product((.99,1.01),repeat=5)]
        low=min(x for x,s in cases)
        margin=min(s-x for x,s in cases)
        print('06' if new else '05','source',v,'min out / min upper headroom V',round(low,4),round(margin,4))
        if new:assert min(low,margin)>.085
        if not new and v==.1:assert low<.085
print('Nominal 06 output V for 0 and 5 V:',*[round(dc(v,3.3,0,0,0,1,1,1,1,1),5) for v in (0,5)])
# High output via 10k pull-up. Ignore input bias and parasitics.
def pulse(volts,frequency,duty,gbw,new):
    top,bottom=(270000,4700) if new else (130000,6800)
    half=500000//frequency
    high=True
    x=y=edges=0
    for tick in range(10*half):
        src=volts if tick%(2*half)<2*half*duty else 0
        x+=(src*1500/1021500-x)*(1-exp(-1e-6*(1/1020000+1/1500)/1e-8))
        y+=(101*x-y)*(1-exp(-2*pi*gbw/101*1e-6))
        rh=340000 if high else 330000
        ref=(3.3/top+(3.3 if high else .1)/rh)/(1/top+1/bottom+1/rh)
        if (y*10/43>ref)==high:
            high=not high
            edges+=1
    return edges
for test in [(5,1000,.5,350000),(12,1000,.5,350000),(5,1000,.05,245000),(12,25000,.5,350000),(3.3,1000,.5,350000)]:
    old,new=[pulse(*test,k) for k in [False,True]]
    print('V Hz duty GBW',test,'edges of 10, 05 / 06:',old,new)
    if test[:3]==(5,1000,.5):assert old==0 and new==10
    if test[:3]==(12,1000,.5):assert old==new==10
