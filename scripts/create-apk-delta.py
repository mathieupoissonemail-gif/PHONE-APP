"""Generate a byte-exact copy/literal patch for signed APKs; no APK rewriting."""
import hashlib
import struct
import sys
from pathlib import Path

BLOCK = 4096
LIMIT = 200 * 1024 * 1024

def create(base, target):
    index = {}
    for i in range(0, len(base)-BLOCK+1, BLOCK):
        index.setdefault(base[i:i+BLOCK], i)
    out = bytearray(b'SPD1' + struct.pack('>Q', len(target)))
    pos = 0
    literal = bytearray()
    def flush():
        if literal:
            out.extend(b'L' + struct.pack('>I', len(literal)) + literal)
            literal.clear()
    while pos < len(target):
        offset = index.get(target[pos:pos+BLOCK])
        if offset is None:
            literal.append(target[pos])
            pos += 1
            if len(literal) >= 65536:
                flush()
            continue
        flush()
        n = BLOCK
        while pos+n+BLOCK <= len(target) and offset+n+BLOCK <= len(base) and target[pos+n:pos+n+BLOCK] == base[offset+n:offset+n+BLOCK]:
            n += BLOCK
        out.extend(b'C' + struct.pack('>QI', offset, n))
        pos += n
    flush()
    out.extend(b'E')
    return out

if __name__ == '__main__':
    base, target, output = map(Path, sys.argv[1:4])
    if not (0 < base.stat().st_size <= LIMIT and 0 < target.stat().st_size <= LIMIT):
        raise ValueError('APK size outside bounds')
    patch = create(base.read_bytes(), target.read_bytes())
    output.write_bytes(patch)
    print('patch bytes:', len(patch), 'sha256:', hashlib.sha256(patch).hexdigest())
