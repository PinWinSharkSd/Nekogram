#!/usr/bin/env python3
# The official Nekogram native library refuses to start in any APK that is not signed
# with Nekogram's own key: its JNI_OnLoad verifies the APK signing block and calls
# kill(getpid(), SIGKILL) when the check fails. A self-built APK therefore dies silently
# while loading libtmessages. This makes the check's branch unconditional so the library
# initialises normally in our own build.
import struct, sys

def patch_arm64(data):
    mov_w1_9 = struct.pack('<I', 0x52800121)
    sites = []
    i = 0
    while True:
        i = data.find(mov_w1_9, i)
        if i == -1: break
        nxt = struct.unpack_from('<I', data, i+4)[0]
        if (nxt >> 26) == 0x25:      # BL right after  -> kill(getpid(), 9)
            sites.append(i)
        i += 4
    out = bytearray(data)
    patched = []
    for site in sites:
        for off in range(0, len(out)-4, 4):
            w = struct.unpack_from('<I', out, off)[0]
            if (w >> 26) != 0x05:    # B
                continue
            imm = w & 0x3FFFFFF
            if imm & 0x2000000: imm -= 0x4000000
            tgt = off + imm*4
            if not (site-16 <= tgt <= site-8):
                continue
            prev = off - 4
            pw = struct.unpack_from('<I', out, prev)[0]
            top = pw >> 24
            if top not in (0x54, 0x34, 0x35, 0x36, 0x37):
                continue
            pimm = (pw >> 5) & 0x3FFF
            if pimm & 0x2000: pimm -= 0x4000
            t = prev + pimm*4
            nb = 0x14000000 | (((t - prev) >> 2) & 0x3FFFFFF)
            struct.pack_into('<I', out, prev, nb)
            patched.append(prev)
    if not patched:
        raise SystemExit('kill site found but no conditional branch located')
    return bytes(out), patched

def patch_x86_64(data):
    pat = bytes.fromhex('84db4d89f40f85')
    idx = data.find(pat)
    if idx == -1:
        raise SystemExit('x86_64 pattern not found')
    if data.find(pat, idx+1) != -1:
        raise SystemExit('x86_64 pattern not unique')
    out = bytearray(data)
    out[idx:idx+2] = bytes.fromhex('b301')
    return bytes(out), [idx]

for path in sys.argv[1:]:
    d = open(path,'rb').read()
    machine = struct.unpack_from('<H', d, 18)[0]
    if machine == 0xB7:
        out, sites = patch_arm64(d)
    elif machine == 0x3E:
        out, sites = patch_x86_64(d)
    else:
        raise SystemExit('unknown machine %x in %s' % (machine, path))
    open(path,'wb').write(out)
    print('patched %s sites=%s' % (path, [hex(s) for s in sites]))
