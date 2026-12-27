"""Check the original and rebuilt 48.3.3 manifests locally without installing them."""
import argparse
from pathlib import Path
from struct import unpack_from
from zipfile import ZipFile

ORIGINAL = "com.zhiliaoapp.musically"


def manifest(path):
    """Read the binary XML node and attribute types used by the global test fixture."""
    with ZipFile(path) as apk:
        data = apk.read('AndroidManifest.xml')
    def word(offset):
        return unpack_from('<I', data, offset)[0]
    def short(offset):
        return unpack_from('<H', data, offset)[0]
    def read_string(n):
        j = pos + word(pos+20) + word(pos+header+4*n)
        if word(pos+16) & 256:
            j += 2 if data[j] & 128 else 1
            j += 2 if data[j] & 128 else 1
            return data[j:data.index(b'\x00', j)].decode()
        size = short(j)
        return data[j+2:j+2+size*2].decode('utf-16-le')

    pos = short(2)
    stack = []
    while pos < len(data):
        kind, header, length = unpack_from('<HHI', data, pos)
        if length < 8 or pos + length > len(data):
            raise ValueError("Invalid manifest chunk")
        if kind == 1:
            names = [read_string(i) for i in range(word(pos+8))]
        if kind == 0x102:
            first = pos + 16 + short(pos+24)
            attrs = {}
            for i in range(short(pos+28)):
                at = first + i * short(pos+26)
                value = word(at+16)
                attrs[names[word(at+4)]] = names[value] if data[at+15] == 3 else value
            tag = names[word(pos+20)]
            # A provider under queries is a visibility request, not a registered authority.
            yield ('provider-query' if tag == 'provider' and stack[-1] == 'queries' else tag), attrs
            stack.append(tag)
        elif kind == 0x103:
            stack.pop()
        pos += length


def check(original, clone, target, label):
    if not __debug__:
        raise SystemExit("Run without -O to enable checks")
    old, new = (list(manifest(p)) for p in (original, clone))
    assert old[0][1]['package'] == ORIGINAL
    assert new[0][1]['package'] == target != ORIGINAL, new[0]
    assert new[0][1]['versionName'] == old[0][1]['versionName'] == '48.3.3'
    assert next(a.get('label') for t, a in new if t == 'application') == label
    assert any(t == 'activity-alias' and a.get('name') == 'com.ss.android.ugc.aweme.splash.SplashActivity'
               and a.get('label') == label for t, a in new), "Launcher label mismatch"
    def providers(nodes):
        return [name for t, a in nodes if t == 'provider' for name in a['authorities'].split(';')]
    def permissions(nodes):
        return {a['name'] for t, a in nodes if t == 'permission'}
    def remap(value):
        if value.startswith(ORIGINAL+'.'):
            return target + value[len(ORIGINAL):]
        return target + '.' + value
    def queried(nodes):
        return {a['authorities'] for t, a in nodes if t == 'provider-query'}
    assert queried(old) == queried(new) == {ORIGINAL + ".identifierprovider"}
    assert len(providers(old)) == len(providers(new)) == len(set(providers(new))) == 23
    assert set(providers(old)).isdisjoint(providers(new))
    assert set(providers(new)) == {remap(p) for p in providers(old)}
    assert len(permissions(old)) == 6
    assert permissions(old).isdisjoint(permissions(new))
    assert permissions(new) == {remap(p) for p in permissions(old)}
    for t, attrs in new:
        for k in ('permission','readPermission','writePermission','name'):
            assert attrs.get(k) not in permissions(old), (t, k)
        assert not attrs.get('taskAffinity', '').startswith(ORIGINAL + '.')
    for t, attrs in old:
        for k, value in attrs.items():
            if value in permissions(old):
                assert any(t == tag and a.get(k) == remap(value) for tag, a in new)
    def classes(nodes):
        return {(t, a.get('name')) for t, a in nodes if t in
                ('application', 'activity', 'activity-alias', 'receiver', 'service', 'provider')}
    assert classes(old) <= classes(new), classes(old)-classes(new)
    with ZipFile(clone) as z:
        assert z.read('assets/quietscroll-copy.txt').decode() == target
    print(f"Verified {label} ({target}), 23 provider authorities, 6 permissions and component names")


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('original', type=Path)
    parser.add_argument('clone', type=Path)
    parser.add_argument('--package', default='app.quietscroll.tiktok')
    parser.add_argument('--label', default='QuietScroll Test')
    args = parser.parse_args()
    check(args.original, args.clone, args.package, args.label)
