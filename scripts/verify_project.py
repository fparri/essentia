from pathlib import Path
import re, xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1]
main = root / 'app/src/main'
ns = '{http://schemas.android.com/apk/res/android}'
manifest = ET.parse(main / 'AndroidManifest.xml').getroot()
permissions = {x.get(ns+'name') for x in manifest.findall('uses-permission')}
assert not permissions.intersection({'android.permission.INTERNET','android.permission.READ_CONTACTS','android.permission.READ_CALL_LOG','android.permission.CALL_PHONE','android.permission.SYSTEM_ALERT_WINDOW','android.permission.REQUEST_INSTALL_PACKAGES'})
assert manifest.find('application').get(ns+'allowBackup') == 'false'
assert re.search(r'dependencies\s*\{\s*\}', (root/'app/build.gradle').read_text())
for p in main.rglob('*.xml'): ET.parse(p)
for p in main.rglob('*.java'):
    for x in re.findall(r'^import\s+([\w.]+)',p.read_text(), re.M):
        assert x.startswith(('android.','java.','org.json.')), (p,x)
    assert 'Intent.ACTION_CALL' not in p.read_text(), p
for component in manifest.find('application'):
    if component.tag in ('activity','receiver','service'):
        name = component.get(ns+'name').split('.')[-1]
        assert list(main.rglob(name+'.java')), name
print('OK: XML, manifest, component files, dependency and privacy policy')
