"""Apply the QuietScroll source changes to a fresh, pinned checkout."""
from pathlib import Path
import json, re, shutil, subprocess

HERE=Path(__file__).resolve().parent
root=HERE.parent/'engine'
pin='49eaa978bbc0e62544365d7b65521055b390ecc3'
assert subprocess.check_output(['git','rev-parse','HEAD'],cwd=root,text=True).strip()==pin
kt=root/'patches/src/main/kotlin'
java=root/'extensions/tiktok/src/main/java/app/morphe/extension/tiktok'
allowed=set(json.loads((HERE/'catalog.json').read_text()))
def edit(p,old,new):
    src=p.read_text()
    if src.count(old)!=1: raise ValueError(f'{p}: expected one {old!r}, found {src.count(old)}')
    p.write_text(src.replace(old,new))
def write(p,s):
    p.write_text(s)
edit(root/'gradle.properties','version = 0.90.0','version = 0.3.0')
gradle=root/'patches/build.gradle.kts'
src=gradle.read_text().replace('https://github.com/SysAdminDoc/hushfeed','https://github.com/RealJabran/quietscroll-patches')
src=src.replace('name = "Hushfeed"','name = "QuietScroll"').replace('author = "SysAdminDoc"','author = "RealJabran and Hushfeed contributors"')
# The pinned checkout ships a different patch list. Regenerate it before verification.
src=src.replace('finalizedBy(verifyBundle)', 'dependsOn("generatePatchesList")\n        finalizedBy(verifyBundle)')
write(gradle,re.sub(r'description = "Hushfeed patches for TikTok [^"\n]*"', 'description = "QuietScroll for TikTok 48.3.3 and TikTok Lite 47.8.2, built for Morphe. Independent development build based on Hushfeed."',src))
manifest=json.loads((root/'patches-list.json').read_text())
excluded={x['name'] for x in manifest['patches']} - allowed
print('Filtering source catalog',len(allowed),len(excluded))
# Remove excluded initializers before compiling. A no-op unnamed dependency keeps
# the type of the symbol for code that references optional patches.
found=set()
for file in kt.rglob('*.kt'):
    s=file.read_text()
    for m in reversed(list(re.finditer(r'(?m)^(?P<decl>(?:(?:public|internal|private) +)?val +\w+\s*(?::[^=\n]+)?=\s*(?P<kind>bytecodePatch|resourcePatch|rawResourcePatch|patch)\()\s*(?://[^\n]*\n\s*)*name\s*=\s*"([^"]+)"',s))):
        name=m[3]
        if name not in excluded: continue
        end=re.search(r'(?m)^\}\s*$',s[m.end():])
        if not end: raise ValueError(file)
        s=s[:m.start()]+m['decl']+') {}\n'+s[m.end()+end.end():]
        found.add(name)
    s=s.replace("made with Morphe's Clone app patch", "including QuietScroll Test").replace("unless Clone app renamed the package", "on the original package")
    # Preserve attribution, URLs, Java symbols and preference keys.
    s=s.replace('Hushfeed settings','QuietScroll settings').replace('"Hushfeed"','"QuietScroll"')
    write(file,s)
for name in sorted(excluded-found):
    for file in kt.rglob('*.kt'):
        if '"'+name+'"' in file.read_text():
            print('Unmatched registration',name,file.name)
print('Removed',len(found),'unmatched',sorted(excluded-found))
for f in java.rglob('*.java'):
    s=f.read_text()
    t=s.replace('"Hushfeed"','"QuietScroll"').replace('Hushfeed settings','QuietScroll settings').replace('"About Hushfeed"','"About QuietScroll"')
    if s!=t:write(f,t)
assert not excluded-found
if (HERE/'integrate.py').exists():
    import runpy
    runpy.run_path(str(HERE/'integrate.py'),init_globals=dict(root=root, java=java, edit=edit, HERE=HERE, kt=kt))

# Resolve Robolectric's signed-off Gradle module metadata directly. Processing
# its legacy Maven POM first requests an unpinned, older BOM before Gradle
# can select the reviewed 1.87 platform. Keep strict artifact verification.
with (root/'settings.gradle.kts').open('a') as settings:
    settings.write('''
dependencyResolutionManagement.repositories {
    exclusiveContent {
        forRepository {
            maven {
                name = "QuietScrollTestModules"
                url = uri("https://repo.maven.apache.org/maven2/")
                metadataSources { gradleMetadata() }
            }
        }
        filter {
            includeVersion("org.robolectric", "robolectric", "4.17")
            includeVersion("org.robolectric", "shadows-framework", "4.17")
        }
    }
}
''')
