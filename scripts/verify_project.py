from pathlib import Path
import re, xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1]
main = root / 'app/src/main'
ns = '{http://schemas.android.com/apk/res/android}'
manifest = ET.parse(main / 'AndroidManifest.xml').getroot()
permissions = {x.get(ns+'name') for x in manifest.findall('uses-permission')}
assert not permissions.intersection({'android.permission.INTERNET','android.permission.CALL_PHONE','android.permission.SYSTEM_ALERT_WINDOW','android.permission.REQUEST_INSTALL_PACKAGES','android.permission.SCHEDULE_EXACT_ALARM','android.permission.RECEIVE_BOOT_COMPLETED'})
assert not any('LOCATION' in x for x in permissions)
assert manifest.find('application').get(ns+'allowBackup') == 'false'
assert re.search(r'dependencies\s*\{\s*\}', (root/'app/build.gradle').read_text())
resources={p.stem for p in (main/'res/drawable').glob('*.xml')}
# Resolve local drawable, mipmap, color, style and string references across qualifiers.
known = {k:set() for k in ('drawable','mipmap','color','style','string','xml')}
for path in (main/'res').rglob('*.xml'):
    node=ET.parse(path).getroot()
    folder=path.parent.name.split('-')[0]
    if folder in known: known[folder].add(path.stem)
    if folder=='values':
        for child in node:
            if child.tag in known and child.get('name'): known[child.tag].add(child.get('name'))
for path in main.rglob('*.xml'):
    ET.parse(path)
    for kind,name in re.findall(r'@(?:\+)?(drawable|mipmap|color|style|string|xml)/([\w.]+)',path.read_text()):
        assert name in known[kind], (path,kind,name)
for p in main.rglob('*.java'):
    content=p.read_text()
    for x in re.findall(r'^import\s+([\w.]+)',content,re.M):
        assert x.startswith(('android.','java.','org.json.')), (p,x)
    assert 'Intent.ACTION_CALL' not in content, p
    assert not re.search(r'\b(HttpURLConnection|URLConnection|openConnection)\b',content), p
    for x in re.findall(r'\bR\.drawable\.(\w+)',content):
        assert x in resources,(p,x)
    assert p.name not in {'ReminderReceiver.java','ReminderStore.java','RescheduleReceiver.java'}
for component in manifest.find('application'):
    if component.tag in ('activity','receiver','service'):
        name = component.get(ns+'name').split('.')[-1]
        assert list(main.rglob(name+'.java')), name
print('OK: XML, manifest, resource references, component files, no runtime dependencies and privacy policy')
