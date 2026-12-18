"""Synthetic module contract v1. No vehicle I/O or live profiles."""
from dataclasses import dataclass
import struct
import zlib

# version, profile, module, channel, sequence, signed milli-units, CRC32
body = struct.Struct('>BHBBIi')
crc = struct.Struct('>I')
@dataclass(frozen=True)
class Signal:
    module: int
    channel: int
    name: str
    unit: str
    low: int
    high: int
    expiry_ms: int

class Receiver:
    def __init__(self, profile, signals):
        self.profile = profile
        self.signals = dict(signals)
        self.last = {}
        self.samples = {}

    def accept(self, port, packet, now_ms):
        # Each port can carry multiple channels from one module.
        def reject():
            for key in list(self.samples):
                if key[0] == port:
                    del self.samples[key]
            return False

        if len(packet) != body.size + crc.size:
            return reject()
        if crc.unpack_from(packet,body.size)[0] != zlib.crc32(packet[:body.size]):
            return reject()
        version, profile, module, channel, seq, value = body.unpack_from(packet)
        key = port,channel
        spec = self.signals.get(key)
        if (version != 1 or profile != self.profile or not spec or
            (module,channel) != (spec.module,spec.channel) or
            not spec.low <= value <= spec.high or seq <= self.last.get(key,-1)):
            return reject()
        self.last[key] = seq
        self.samples[key] = now_ms,value
        return True

    def read(self, port, channel, now_ms):
        key = port,channel
        if key not in self.samples:
            return None
        spec = self.signals[key]
        start,value = self.samples[key]
        if not 0 <= now_ms-start < spec.expiry_ms:
            del self.samples[key]
            return None
        return spec.name,value/1000,spec.unit
