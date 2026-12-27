from pathlib import Path
import json,shutil,hashlib,zipfile
out=Path('out')
out.mkdir(exist_ok=True)
base=Path('engine')
catalog=base/'patches-list.json'
items=json.loads(catalog.read_text())['patches']
names={x['name'] for x in items}
# The country selector spans both targets. The clone is for global only.
expected=set(json.loads(Path('quietscroll/catalog.json').read_text()))
expected.update(["QuietScroll For You region", "QuietScroll country preferences", "QuietScroll test copy"])
region, = [x for x in items if x["name"]=="QuietScroll For You region"]
assert set(region["compatiblePackages"])=={"com.zhiliaoapp.musically"} and region["use"]
assert "Settings" in region["dependencies"]
clone, = [x for x in items if x["name"]=="QuietScroll test copy"]
assert set(clone["dependencies"]) == {"Fix Google login", "Run beside the store app"}
assert not any("hushfeed" in x["description"].lower() for x in items)
assert set(clone["compatiblePackages"]) == {"com.zhiliaoapp.musically"}
assert any(o["key"]=="packageName" and o["default"]=="app.quietscroll.tiktok" for o in clone["options"])
assert not clone.get("use", False) and not clone.get("default", False)
print('Expected',len(expected),'present',len(names),'missing',sorted(expected-names),'unexpected', sorted(names-expected))
assert names==expected and len(items)==len(expected)
for x in items:
    assert '48.3.3' in x['compatiblePackages']['com.zhiliaoapp.musically'], x['name']
    assert all(dep in names or dep in ('Patch','BytecodePatch','ResourcePatch','RawResourcePatch') for dep in x['dependencies']),x['name']
lite=[x["name"] for x in items if "47.8.2" in (x["compatiblePackages"].get("com.zhiliaoapp.musically.go") or [])]
assert "QuietScroll country preferences" in lite and "Feed filter" in lite and "Settings" in lite
print("Lite catalog",len(lite),sorted(lite))
bundle,=(base/'patches/build/release').glob('*.mpp')
with zipfile.ZipFile(bundle) as z:
    assert not z.testzip()
    assert 'classes.dex' in z.namelist()
    assert 'QuietScroll' in z.read('META-INF/MANIFEST.MF').decode()
    assert not any(n.endswith('.apk') for n in z.namelist())
file=out/'QuietScroll-0.4.0.mpp'
shutil.copy(bundle,file)
for p in [catalog,base/'NOTICE',base/'LICENSE',Path('README.md')]:shutil.copy(p,out/p.name)
(out/'SHA256SUMS').write_text(hashlib.sha256(file.read_bytes()).hexdigest()+'  '+file.name+'\n')
print('Verified',len(items),'entries',file.stat().st_size,'bytes')
