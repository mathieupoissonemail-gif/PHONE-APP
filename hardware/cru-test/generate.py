"""Rebuild the disposable divider fixture with Debian KiCad 9."""
from pathlib import Path
from uuid import uuid5, NAMESPACE_URL
import pcbnew as p

def uid(name):
    return str(uuid5(NAMESPACE_URL, 'PHONE-APP/cru-test/'+name))

def symbol(lib, name):
    data = Path('/usr/share/kicad/symbols/'+lib+'.kicad_sym').read_text()
    start = data.index(f'(symbol "{name}"')
    return data[start:data.index('\n\t)', start)+3].replace(f'"{name}"', f'"{lib}:{name}"',1)

root = uid('sheet')
sch = f'''(kicad_sch (version 20231120) (generator "cru")
(uuid {root}) (paper "A5")
(title_block (title "CRU   /   Bench divider") (rev "01"))
(lib_symbols {symbol("Device","R")} {symbol("Connector_Generic","Conn_01x03")})
'''
board = p.BOARD()
def point(x,y):
    return p.VECTOR2I_MM(x,y)

nets = {}
for name in ['VIN','MID','GND']:
    net = p.NETINFO_ITEM(board,'/'+name)
    board.Add(net)
    nets[name] = net

def component(ref,value,part,foot,x,y,bx,by,angle,pins):
    global sch
    sch += f'''(symbol (lib_id "{part}") (at {x} {y} 0) (unit 1)
    (in_bom yes)(on_board yes)(uuid {uid(ref)})
    (property "Reference" "{ref}" (at {x+3} {y-1.27} 0)(effects(font(size 1.27 1.27))(justify left)))
    (property "Value" "{value}" (at {x+3} {y+1.27} 0)(effects(font(size 1.27 1.27))(justify left)))
    (property "Footprint" "{foot}" (at {x} {y} 0)(effects(font(size 1 1)) hide))
    (instances(project "divider" (path "/{root}" (reference "{ref}")(unit 1)))))\n'''
    lib,name = foot.split(':')
    fp = p.FootprintLoad('/usr/share/kicad/footprints/'+lib+'.pretty',name)
    fp.SetFPID(p.LIB_ID(lib,name))
    fp.SetReference(ref)
    fp.SetValue(value)
    fp.SetPosition(point(bx,by))
    fp.SetOrientationDegrees(angle)
    fp.SetPath(p.KIID_PATH('/'+root+'/'+uid(ref)))
    board.Add(fp)
    for pad in fp.Pads():
        pad.SetNet(nets[pins[int(pad.GetNumber())-1]])

res = 'Resistor_THT:R_Axial_DIN0207_L6.3mm_D2.5mm_P7.62mm_Horizontal'
component('R1','10k','Device:R',res,85.09,50.8,105,95,-90,['VIN','MID'])
component('R2','10k','Device:R',res,85.09,71.12,105,106,-90,['MID','GND'])
component('J1','BENCH','Connector_Generic:Conn_01x03',
          'Connector_PinHeader_2.54mm:PinHeader_1x03_P2.54mm_Vertical',
          124.46,60.96,115,101.6,0,['VIN','MID','GND'])
for name,pts in [('VIN',[(85.09,46.99),(85.09,40.64),(110.49,40.64),(110.49,58.42),(119.38,58.42)]),
                 ('MID',[(85.09,54.61),(85.09,60.96),(85.09,67.31)]),
                 ('MID',[(85.09,60.96),(119.38,60.96)]),
                 ('GND',[(85.09,74.93),(85.09,81.28),(110.49,81.28),(110.49,63.5),(119.38,63.5)])]:
    for (x,y),(u,v) in zip(pts,pts[1:]):
        sch += f'(wire(pts(xy {x} {y})(xy {u} {v}))(stroke(width 0)(type default)))\n'
    if len(pts)!=3:
        sch += f'(label "{name}" (at {90.17 if name=="MID" else pts[1][0]} {pts[1][1]} 0)(effects(font(size 1.27 1.27))(justify left bottom)))\n'
sch += '(junction(at 85.09 60.96)(diameter 0)(color 0 0 0 0))'
for y,size,line in [(25,2.5,'CRU  /  01     Bench voltage divider'),(31,1.4,'3.30 V input    /    1.65 V nominal output    /    165 uA unloaded'),(94,1.4,'J1     1   VIN          2   MID          3   GND'),(100,1.4,'Bench use only. Do not connect to vehicle wiring.')]:
    sch += f'(text "{line}" (at 70 {y} 0)(effects(font(size {size} {size}))(justify left)))'
Path('divider.kicad_sch').write_text(sch+'(sheet_instances(path "/"(page "1"))))\n')
edge = p.PCB_SHAPE(board)
edge.SetShape(p.SHAPE_T_RECT)
edge.SetLayer(p.Edge_Cuts)
edge.SetStart(point(100,91))
edge.SetEnd(point(120,118))
edge.SetWidth(50000)
board.Add(edge)
for name,pts in [('VIN',[(105,95),(108.4,95),(115,101.6)]),
                 ('MID',[(105,102.62),(105,104.14),(105,106)]),
                 ('MID',[(105,104.14),(115,104.14)]),
                 ('GND',[(105,113.62),(108.06,113.62),(115,106.68)])]:
    for a,b in zip(pts,pts[1:]):
        track = p.PCB_TRACK(board)
        track.SetStart(point(*a))
        track.SetEnd(point(*b))
        track.SetLayer(p.B_Cu)
        track.SetWidth(400000)
        track.SetNet(nets[name])
        board.Add(track)
p.SaveBoard('divider.kicad_pcb',board)
