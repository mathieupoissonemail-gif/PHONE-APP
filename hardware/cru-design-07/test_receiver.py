import unittest
import zlib
from receiver import Receiver, Signal, body, crc

def packet(module=1,ch=1,value=22000,seq=1,version=1,profile=77):
    data=body.pack(version,profile,module,ch,seq,value)
    return data+crc.pack(zlib.crc32(data))

class Trial(unittest.TestCase):
    def setUp(self):
        self.r=Receiver(77,{
            ('A',1):Signal(1,1,'fixture temperature','degC',-40000,125000,500),
            ('A',2):Signal(1,2,'fixture pressure','kPa',0,1000000,200),
            ('B',1):Signal(2,1,'fixture speed','rpm',0,8000000,150)})
    def test_multiple(self):
        self.assertTrue(self.r.accept('A',packet(),0))
        self.assertTrue(self.r.accept('A',packet(ch=2),0))
        self.assertEqual(self.r.read('A',2,100)[1],22)
        self.assertIsNone(self.r.read('A',2,200))
        self.assertEqual(self.r.read('A',1,499)[1],22)
        self.assertIsNone(self.r.read('A',1,500))
    def test_invalid(self):
        for bad in [packet(module=2),packet(profile=12),packet(version=0),packet(ch=3),
                    packet(value=125001),packet()[:-1],packet()+b'0',bytes(17)]:
            self.setUp()
            self.assertTrue(self.r.accept('A',packet(seq=0),0))
            self.assertFalse(self.r.accept('A',bad,1))
            self.assertIsNone(self.r.read('A',1,2))
    def test_replay_and_isolation(self):
        self.assertTrue(self.r.accept('B',packet(module=2),0))
        self.assertTrue(self.r.accept('A',packet(),0))
        self.assertFalse(self.r.accept('A',packet(),1))
        self.assertIsNone(self.r.read('A',1,2))
        self.assertEqual(self.r.read('B',1,2)[2],'rpm')
    def test_bit_errors(self):
        for i in range(136):
            raw=bytearray(packet(seq=i))
            raw[i//8]^=1<<(i%8)
            self.assertFalse(self.r.accept('A',raw,0))
