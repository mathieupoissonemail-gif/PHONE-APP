import csv,json
from pathlib import Path
def read(name):
    with open(name,encoding='utf-8-sig') as f:return list(csv.DictReader(f))
rows=read('tests.csv')
if [r['ID'] for r in rows]!=[f'T{i:02}' for i in range(1,24)]:raise ValueError('Missing or reordered test')
if [r['Gate'] for r in rows]!=[f'G{i}' for i,n in enumerate([3,4,7,4,2,3]) for _ in range(n)]:raise ValueError('Gate changed')
for r in rows:
    if not all(r[k].strip() for k in ('Area','Method','Acceptance','Record')):raise ValueError(r['ID'])
    if r['Status'] not in ('OPEN','FAIL','PASS'):raise ValueError(r['ID'])
    if r['Status']=='PASS':
        p=Path(r['Evidence'])
        if not r['Reviewer'].strip() or not p.is_file() or not p.stat().st_size:raise ValueError('Missing evidence or reviewer '+r['ID'])
vehicles=read('vehicles.csv')
if len(vehicles)!=17 or any(r['CRU-06']!='HOLD' for r in vehicles):raise ValueError('Baseline vehicle list changed')
if json.load(open('profile.json'))['status']!='BLOCKED':raise ValueError('Template must remain blocked')
pending=[r for r in rows if r['Status']!='PASS']
print(len(rows),'checks,',len(pending),'unresolved. 17 baseline configurations on hold.')
print('First incomplete gate '+pending[0]['Gate'] if pending else 'Ready for human review only')
