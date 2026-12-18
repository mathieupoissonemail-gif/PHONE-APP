from reportlab.pdfgen.canvas import Canvas
from reportlab.pdfbase import pdfmetrics as f
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.colors import HexColor as C
for n,v in [('r',''),('b','-Bold')]:f.registerFont(TTFont(n,'/usr/share/fonts/truetype/dejavu/DejaVuSans'+v+'.ttf'))
p=Canvas('Sophie-Vehicle.pdf',pagesize=(600,850))
p.setTitle('Sophie | Car Reading Unit • CRU-05')
D='#102f39'; T='#10685f'; M='#86d9bf'; O='#f68c43'; W='#fffdf4'; S='#d9ece5'; B='#395a60'
def fill(c):p.setFillColor(C(c))
def box(x,y,w,h,c,r=0):fill(c);p.roundRect(x,y,w,h,r,fill=1,stroke=0)
def circ(x,y,r,c):fill(c);p.circle(x,y,r,stroke=0,fill=1)
def poly(c,*points):
 fill(c);q=p.beginPath();q.moveTo(*points[0])
 for a in points[1:]:q.lineTo(*a)
 q.close();p.drawPath(q,stroke=0,fill=1)
def line(x,y,u,v,c,w=1):p.setStrokeColor(C(c));p.setLineWidth(w);p.line(x,y,u,v)
def txt(x,y,t,s=12,c=D,b='r'):
 fill(c);p.setFont(b,s);p.drawString(x,y,t)
 if p.getPageNumber()==1 and x>160:assert x+f.stringWidth(t,b,s)<584,t
def car(x,y,k,angle):
 p.saveState();p.translate(x,y);p.rotate(angle);p.scale(k,k)
 box(4,15,222,23,D,5);box(30,86,113,4,D);box(38,79,4,8,D);box(128,79,4,8,D)
 box(-6,28,14,40,D,5)
 poly(W,(3,30),(5,77),(12,82),(145,82),(174,57),(216,52),(222,45),(222,29))
 poly(O,(3,24),(4,52),(174,54),(221,49),(222,24))
 poly(D,(11,56),(13,76),(69,76),(69,56));box(74,56,39,20,D)
 poly(D,(118,56),(118,76),(142,76),(166,56))
 for a in [16,79,123]:poly(B,(a,58),(a+10,74),(a+17,74),(a+7,58))
 box(3,30,213,4,'#b54829');box(4,39,8,12,'#b54829');box(207,39,14,9,W);box(214,21,14,9,B)
 for a in [72,116,169]:line(a,24,a,54,D,.7)
 for a in [78,121]:box(a,45,10,2,D)
 box(157,51,12,9,D,2)
 for a in (43,181):
  for r,c in [(26,D),(21,'#203e46'),(13,W),(9,B),(4,D)]:circ(a,18,r,c)
 p.restoreState()
box(0,0,600,850,W);box(0,450,600,400,S);circ(344,637,48,'#ffc377')
poly('#a6cec3',(0,595),(65,650),(114,616),(212,685),(305,610),(365,656),(545,550),(600,599),(600,450),(0,450))
poly(W,(170,655),(212,685),(255,650),(221,664),(212,659),(202,669))
poly('#548e86',(0,570),(95,620),(226,550),(340,620),(462,549),(600,634),(600,450),(0,450))
for x,h in [(0,93),(20,64),(37,54),(375,91),(401,117),(574,72),(600,99)]:
 for a in [0,18,34]:poly(T,(x-23+a*.22,505+a),(x,505+h*.65+a),(x+23-a*.22,505+a))
poly(D,(0,450),(0,497),(397,538),(600,510),(600,450))
line(0,501,400,542,M,2)
car(60,518,1.33,5.9)
txt(34,815,'S O P H I E     /     CAR READING UNIT',10,T,'b')
txt(449,815,'CRU–05   •   CONCEPT',10,T,'b')
txt(32,758,'Your Surf, on your phone',37,D,'b')
txt(34,728,'A small reader would bring your Surf’s gauges, warnings and',14)
txt(34,707,'service history together in Sophie over Bluetooth.',14)
txt(34,469,'1993 Toyota Hilux Surf   /   3.0 turbo diesel   /   Automatic',10,W,'b')
box(417,464,149,237,D,21);box(424,471,135,223,W,16);box(473,682,36,5,D,3)
def label(x,y,t,s=12,c=D,b='r'):
 assert x+f.stringWidth(t,b,s)<583,t
 fill(c);p.setFont(b,s);p.drawString(x,y,t)
def block(x,y,title,rows):
 label(x,y,title,16,D,'b')
 for i,t in enumerate(rows):label(x,y-23-i*18,t,12)
def foot(a,b):
 box(0,0,600,96,D);label(34,61,a,15,M,'b');label(34,32,b,11,W)
def head(n,title,sub):
 p.showPage();box(0,0,600,850,W);box(0,688,600,162,S)
 label(34,813,'S O P H I E     /     CAR READING UNIT',10,T,'b');label(484,813,n+'   /   03',11,T,'b')
 label(32,756,title,29,D,'b');label(34,720,sub,13)
label(437,656,'My Surf',16,T,'b')
for i,(a,b) in enumerate([('Coolant','87 °C'),('Speed','42 km/h'),('Engine','1,850 rpm'),('Alerts','1 saved')]):
 y=624-i*33;label(436,y,a,10);label(494,y,b,10,T,'b');line(437,y-10,543,y-10,S)
box(431,482,121,27,S,8);label(442,492,'Example readings',9,T,'b')
label(34,406,'One app for the life of the car',24,D,'b')
for i,(a,b) in enumerate([('Check live readings',['See engine and gearbox readings that your Surf supports.','When parked, check the slope from front to back and side to side.']),('Catch changes early',['A warning would explain what changed and when. Sophie','would save the readings around the event for later review.']),('Keep a vehicle history',['Review past trips, recurring warnings and fault reports. Add','service dates, odometer readings and repair notes in one place.'])]):
 y=355-i*90;block(117,y,a,b);circ(66,y-14,29,S)
 if i==0:
  p.setStrokeColor(C(T));p.setLineWidth(4);p.arc(48,y-34,84,y+2,0,180);line(66,y-16,76,y-6,D,3);circ(66,y-16,3,D)
 elif i==1:
  poly(O,(47,y-28),(66,y+5),(85,y-28));box(64,y-17,4,12,D);circ(66,y-22,2,D)
 else:
  line(56,y-30,56,y+1,T,2)
  for j in range(3):circ(56,y-14*j,3,T);line(63,y-14*j,79,y-14*j,D,2)
foot('Designed to leave the original wiring intact','The proposed removable harness would listen to signals without controlling the car.')
head('02','Where the readings come from','Our goal is to capture every signal we can safely verify on this Surf.')
for i,(title,rows) in enumerate([
('Engine computer (ECU)',['A removable harness would pick up signals near the ECU.','We’ll check engine speed, coolant, intake air and fuel','temperatures, intake pressure and accelerator position.']),
('Automatic gearbox and dashboard',['We’ll check road speed, gearbox speed, selector position,','overdrive, low range, transmission temperature and the','engine warning light. Availability varies by vehicle.']),
('Under-bonnet diagnostic socket',['We’ll check whether the socket exposes readable fault','codes or test signals. The lid alone cannot tell us. Sophie','could also store a code entered from a workshop report.']),
('Tilt sensor on the board',['When the Surf is still, the sensor could measure pitch','and roll. Motion can distort these readings, so Sophie','would hide the angles while driving.'])]):
 y=644-134*i;block(148,y,title,rows);circ(79,y-32,42,S)
 if i==0:
  for j in range(6):
   line(59+j*8,y-59,59+j*8,y-5,T,3);line(52,y-52+j*8,106,y-52+j*8,T,3)
  box(56,y-55,46,46,D,4);label(65,y-36,'ECU',11,M,'b')
 if i==1:
  box(50,y-46,58,28,D,5);label(54,y-36,'P R N D',11,M,'b');box(89,y-43,14,22,O,3);label(92,y-36,'D',11,D,'b')
 if i==2:
  box(48,y-52,62,40,D,5)
  for j in range(3):
   for k in range(3):box(54+j*9,y-46+k*10,6,6,W,1)
   for k in range(2):box(89+k*9,y-46+j*10,6,6,M,1)
  box(80,y-30,5,7,O,1)
 if i==3:line(45,y-48,112,y-48,B);line(45,y-54,112,y-42,T,2);car(49,y-49,.27,10)
label(36,134,'The 40-pin board connector has two test inputs. The other 38 pins are unused.',12,T,'b')
foot('The diagnostic socket stays free for now','CRU-05 has no diagnostic decoder. No vehicle signals or connections are approved yet.')
head('03','From warning to repair','A sample week in Sophie’s Vehicle tab, using fictional readings.')
for x,title in [(34,'Warnings'),(313,'History')]:
 box(x,358,252,299,D,22);box(x+8,366,236,283,W,16);box(x+103,634,46,6,D,3);label(x+23,599,title,19,D,'b')
box(55,531,210,50,'#ffe3cb',9);label(65,561,'Coolant rising',13,D,'b');label(65,542,'12 MAY   /   10:24',10,B)
for j in range(3):line(60,465+j*23,260,465+j*23,S)
a=[87,87,88,89,91,95,99,102]
for j in range(7):line(61+j*28,465+(a[j]-87)*3,89+j*28,465+(a[j+1]-87)*3,T,3)
circ(257,510,4,O);label(58,443,'87 °C to 102 °C in 7 min',12,T,'b')
label(58,414,'Check the factory gauge.',12);label(58,395,'Follow the owner’s manual.',12)
line(343,407,343,566,S,3)
for j,(date,event,note) in enumerate([('12 MAY','Warning saved','Coolant trend attached'),('13 MAY','Workshop visit','Cooling system checked'),('16 MAY','Follow-up trip','No repeat alert recorded')]):
 y=563-74*j;circ(343,y,5,T if j else O);label(358,y-3,date,10,T,'b');label(358,y-22,event,13,D,'b');label(358,y-40,note,11)
block(34,310,'What triggers a warning?',['Sophie would check fresh readings against limits verified for this vehicle.','If a signal drops out, the app would say “Unavailable” and stop using it.'])
block(34,208,'What stays in the log?',['Each vehicle would have its own timeline of trips, dated alerts, diagnostic','reports, repairs and service reminders. A saved alert could help a mechanic','see what happened before the visit.'])
foot('Illustration only • no real vehicle data','These values are examples. Always follow the vehicle’s gauges, warning lights and manual.')
p.save()
