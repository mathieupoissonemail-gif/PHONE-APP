"""Planning only. No pin assignments for installation or firmware."""
import csv
from pathlib import Path

# Fixed board input classes. Contact numbers belong to the proposed expansion only.
banks = [('Analog',16),('Pulse',8),('Status',8),('Reserved',8)]
slots = ["Analog","Reserved","Pulse","Reserved"] + ["Analog"]*15 + ["Pulse"]*7 + ["Status"]*8 + ["Reserved"]*6
assert len(slots)==40
with open('planned-40.csv','w',newline='') as f:
    w=csv.writer(f)
    w.writerow(['Contact','Future bank','CRU06 actual','Disposition'])
    for n,kind in enumerate(slots,1):
        w.writerow([n,kind,{1:'Analog',3:'Pulse'}.get(n,'NC'),'No Toyota wiring'])
assert all(slots.count(k)==n for k,n in banks)
pinout=list(csv.DictReader(open('J3-pinout.csv')))
assert len(pinout)==40
for i,r in enumerate(pinout):
    assert r['Net']=={1:'A_DIV',3:'P_DIV'}.get(i+1,'NC')
# KZN130 family terminal references, manual pages 4,8. No electrical qualification.
signals=[
 ('THW','Analog',1,'B4','B4'),
 ('PIM','Analog',5,'B2','B2'),
 ('THA','Analog',6,'B3','B3'),
 ('SP1','Pulse',3,'A9','A11'),
 ('TAC','Pulse',20,'A18','A12'),
 ('W','Status',27,'A5','A8')]
def check(rows):
    for index in (0,2,3,4):
        assert len({row[index] for row in rows})==len(rows)
    for _,kind,n,*_ in rows:
        assert kind!='Reserved' and 1<=n<=40 and slots[n-1]==kind
check(signals)
for bad in [('extra','Analog',21,'Z1','Z2'),('extra','Pulse',3,'Z1','Z2'),('extra','Pulse',21,'A9','Z2'),('extra','Analog',2,'Z1','Z2')]:
    try:check(signals+[bad])
    except AssertionError:continue
    raise RuntimeError('negative test failed')
with open('families.csv','w',newline='') as f:
    w=csv.writer(f)
    w.writerow(['Signal','Input class','Proposed board contact','KZN130 AT document','KZN130 MT document','Vehicle use'])
    for row in signals:w.writerow([*row,'Blocked'])
print('PASS: proposed bank counts, 2 existing positions, 6 signal names, 4 invalid maps rejected')
