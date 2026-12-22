#!/usr/bin/env python3
"""Derive the signing certificate constants for Nekogram's own integrity check.

TMessagesProj/jni/colorado/colorado.cpp verifies, while the native library loads, that
the APK is signed with the certificate the build expects, and kills the process when it
is not. The expected values live in colorado.h as CERT_SIZE and CERT_HASH.

This reads the certificate straight out of the keystore that signs the APK and writes
those two values into colorado.h, so they always match the build that ships.
"""
import re
import struct
import sys
import zlib
import pathlib

COLORADO_H = pathlib.Path('TMessagesProj/jni/colorado/colorado.h')


def certs_from_jks(path):
    d = open(path, 'rb').read()
    magic, version, count = struct.unpack_from('>III', d, 0)
    if magic != 0xFEEDFEED:
        raise SystemExit('%s is not a JKS keystore' % path)
    off = 12
    out = []
    for _ in range(count):
        tag = struct.unpack_from('>I', d, off)[0]
        off += 4
        n = struct.unpack_from('>H', d, off)[0]
        off += 2 + n
        off += 8
        if tag == 1:
            n = struct.unpack_from('>I', d, off)[0]
            off += 4 + n
            chain = struct.unpack_from('>I', d, off)[0]
            off += 4
            for _ in range(chain):
                n = struct.unpack_from('>H', d, off)[0]
                off += 2 + n
                n = struct.unpack_from('>I', d, off)[0]
                off += 4
                out.append(d[off:off + n])
                off += n
        elif tag == 2:
            n = struct.unpack_from('>H', d, off)[0]
            off += 2 + n
            n = struct.unpack_from('>I', d, off)[0]
            off += 4
            out.append(d[off:off + n])
            off += n
        else:
            raise SystemExit('unknown JKS entry tag %d' % tag)
    return out


def main():
    keystore = sys.argv[1] if len(sys.argv) > 1 else 'modsign/keystore.jks'
    certs = certs_from_jks(keystore)
    if not certs:
        raise SystemExit('no certificate in %s' % keystore)
    cert = certs[0]
    size = len(cert)
    crc = zlib.crc32(cert) & 0xffffffff
    props = pathlib.Path('gradle.properties').read_text()
    m = re.search(r'^APP_PACKAGE=(\S+)', props, re.M)
    if not m:
        raise SystemExit('APP_PACKAGE not found in gradle.properties')
    package = m.group(1)

    text = COLORADO_H.read_text()
    text = re.sub(r'#define CERT_SIZE\s+0x[0-9a-fA-F]+', '#define CERT_SIZE 0x%x' % size, text)
    text = re.sub(r'#define CERT_HASH\s+0x[0-9a-fA-F]+', '#define CERT_HASH 0x%x' % crc, text)
    text = re.sub(r'#define PACKAGE_NAME\s+"[^"]*"', '#define PACKAGE_NAME "%s"' % package, text)
    COLORADO_H.write_text(text)
    print('certificate from %s: %d bytes, crc32 0x%08x' % (keystore, size, crc))
    print('application id from gradle.properties: %s' % package)
    print('colorado.h now expects CERT_SIZE 0x%x CERT_HASH 0x%x PACKAGE_NAME %s' % (size, crc, package))


if __name__ == '__main__':
    main()
