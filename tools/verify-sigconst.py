#!/usr/bin/env python3
"""Check that the APK we just built is signed with the certificate colorado.h expects."""
import glob
import pathlib
import re
import struct
import sys
import zlib

COLORADO_H = pathlib.Path('TMessagesProj/jni/colorado/colorado.h')


def cert_of(apk):
    d = open(apk, 'rb').read()
    m = d.rfind(b'APK Sig Block 42')
    if m == -1:
        raise SystemExit('%s has no v2/v3 signing block' % apk)
    size = struct.unpack_from('<Q', d, m - 8)[0]
    p = m + 8 - size + 8
    v2 = None
    while p + 12 <= m - 8:
        ln = struct.unpack_from('<Q', d, p)[0]
        pid = struct.unpack_from('<I', d, p + 8)[0]
        if pid == 0x7109871a:
            v2 = d[p + 12:p + 8 + ln]
        p += 8 + ln
    if v2 is None:
        raise SystemExit('%s has no v2 signature' % apk)
    off = 8
    off += 4
    dig = struct.unpack_from('<I', v2, off)[0]
    off += 4 + dig
    off += 4
    clen = struct.unpack_from('<I', v2, off)[0]
    off += 4
    return v2[off:off + clen]


def main():
    where = sys.argv[1] if len(sys.argv) > 1 else 'TMessagesProj_App/build/outputs/apk/release'
    h = COLORADO_H.read_text()
    want_size = int(re.search(r'#define CERT_SIZE\s+0x([0-9a-fA-F]+)', h).group(1), 16)
    want_hash = int(re.search(r'#define CERT_HASH\s+0x([0-9a-fA-F]+)', h).group(1), 16)
    props = pathlib.Path('gradle.properties').read_text()
    package = re.search(r'^APP_PACKAGE=(\S+)', props, re.M).group(1)
    want_package = re.search(r'#define PACKAGE_NAME\s+"([^"]*)"', h).group(1)
    print('gradle application id: %s, colorado.h expects: %s' % (package, want_package))
    assert package == want_package, 'PACKAGE_NAME does not match the application id'

    apks = sorted(glob.glob(where + '/*.apk'))
    if not apks:
        raise SystemExit('no APK in %s' % where)
    for apk in apks:
        cert = cert_of(apk)
        got = (len(cert), zlib.crc32(cert) & 0xffffffff)
        print('%s: certificate %d bytes, crc32 0x%08x' % (apk, got[0], got[1]))
        assert got == (want_size, want_hash), 'constants do not match the built APK'
    print('MATCH - colorado.h expects exactly what these APKs are signed with')


if __name__ == '__main__':
    main()
