from pathlib import Path
import re, xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1]
main = root / 'app/src/main'
ns = '{http://schemas.android.com/apk/res/android}'
manifest = ET.parse(main / 'AndroidManifest.xml').getroot()
permissions = {x.get(ns+'name') for x in manifest.findall('uses-permission')}
assert not permissions.intersection({'android.permission.INTERNET','android.permission.SYSTEM_ALERT_WINDOW','android.permission.REQUEST_INSTALL_PACKAGES','android.permission.SCHEDULE_EXACT_ALARM','android.permission.RECEIVE_BOOT_COMPLETED'})
assert not any('LOCATION' in x for x in permissions)
assert 'android.permission.RECORD_AUDIO' not in permissions
assert 'android.permission.ACCESS_NETWORK_STATE' not in permissions
assert not list(main.rglob('AssistantDiagnostics.java'))
assert not any(re.search(r'AssistantDiagnostics|assistant_diagnostics|openWithReport|EssentiaAssistant|OpaActivity', p.read_text()) for p in main.rglob('*.java'))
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
    if 'Intent.ACTION_CALL' in content: assert p.name == 'MainActivity.java'
    assert not re.search(r'\b(HttpURLConnection|URLConnection|openConnection)\b',content), p
    for x in re.findall(r'\bR\.drawable\.(\w+)',content):
        assert x in resources,(p,x)
    assert p.name not in {'ReminderReceiver.java','ReminderStore.java','RescheduleReceiver.java'}
for component in manifest.find('application'):
    if component.tag in ('activity','receiver','service'):
        name = component.get(ns+'name').split('.')[-1]
        assert list(main.rglob(name+'.java')), name
print('OK: XML, manifest, resource references, component files, no runtime dependencies and privacy policy')

# Colorful UI: verify gradient endpoints (all RGB channels interpolate monotonically).
art=(main/'java/it/essentia/launcher/ColorfulArt.java').read_text()
for a,b in re.findall(r'\{0xff([0-9A-Fa-f]{6}),0xff([0-9A-Fa-f]{6})\}',art):
    def lum(rgb):
        channels=[int(rgb[i:i+2],16)/255 for i in (0,2,4)]
        return sum(w*(v/12.92 if v<=0.04045 else ((v+0.055)/1.055)**2.4) for w,v in zip((.2126,.7152,.0722),channels))
    brightest=''.join(f'{max(int(a[i:i+2],16),int(b[i:i+2],16)):02x}' for i in (0,2,4))
    assert 1.05/(lum(brightest)+.05)>=4.5,(a,b)
base=re.search(r'BASE=\{([^}]+)\}',art).group(1).split(',')
images=re.search(r'ART=\{([^}]+)\}',art).group(1).split(',')
colors=re.search(r'COLORS=\{(.*?)\};',art,re.S).group(1)
assert len(base)==len(images)==len(re.findall(r'\{0xff',colors))
print('OK: illustrated icon mapping and white text contrast >= 4.5:1 on colorful tile gradients')

# Current emulator flow must not depend on the removed assistant diagnostic page.
smoke=(root/'scripts/smoke_device.py').read_text()
assert "tap('Assistant diagnostics')" not in smoke
assert "tap('Notification diagnostics')" in smoke
assert "tap('Refresh report')" in smoke
print('OK: current smoke diagnostic flow')

# LocaleConfig must match actual language catalogs, including the regional overlays.
locale_map = {'in':'id', 'b+zh+Hant':'zh-Hant', 'b+es+419':'es-419', 'es-rUS':'es-US', 'pt-rPT':'pt-PT'}
expected = {'en'} | {locale_map.get(f.parent.name[7:],f.parent.name[7:]) for f in (main/'res').glob('values-*/strings.xml')}
locale_file=ET.parse(main/'res/xml/locales_config.xml').getroot()
assert {x.get(ns+'name') for x in locale_file.findall('locale')} == expected
assert len(locale_file.findall('locale')) == len(expected)
assert manifest.find('application').get(ns+'localeConfig') == '@xml/locales_config'
print(f'OK: {len(expected)} system locale tags match resource catalogs')

# Less is More regression guards. Keep Android's normal input methods, but no Essentia IME.
assert not list(main.rglob('ItalianKeyboardService.java'))
assert not list(main.rglob('input_method.xml'))
assert not any(c.get(ns+'permission')=='android.permission.BIND_INPUT_METHOD' for c in manifest.find('application'))
activity=(main/'java/it/essentia/launcher/MainActivity.java').read_text()
assert 'void keyboardSettings(' not in activity and 'void permissionsSettings(' not in activity
assert 'R.string.ess_backup_restore' in activity
assert 'shortcuts.styleCustom(b,key)' in activity
transfer=(main/'java/it/essentia/launcher/SettingsTransfer.java').read_text()
assert 'tile_auto:' in transfer and 'tile_color:' in transfer and 'IconColor.valid(n)' in transfer
print('OK: no IME or preventive permission page; unified backup and custom color keys')

# Cold-start regression: initialize decor before edge-to-edge; use the attached View controller.
assert 'getWindow().getInsetsController()' not in activity
start = activity.split('void start(String name, String title)', 1)[1].split('LinearLayout.LayoutParams navParams', 1)[0]
assert start.index('getWindow().getDecorView()') < start.index('setDecorFitsSystemWindows(false)') < start.index('setContentView(root)') < start.index('applySystemBarAppearance()')
assert 'decor.getWindowInsetsController()' in activity and 'if(controller==null)return;' in activity
assert 'else applySystemBarAppearance();' in activity
assert all(re.search(r'^package it\.essentia\.launcher;', p.read_text(), re.M) for p in main.rglob('*.java'))
assert "namespace 'it.essentia.launcher'" in (root/'app/build.gradle').read_text()
assert "applicationId 'it.essentia.launcher'" in (root/'app/build.gradle').read_text()
print('OK: startup decor ordering and independent application identity')

assert all('it.essentia.launcher' in p.read_text() for p in (root/'tests').glob('*.java'))

# Network status must remain optional, permission-aware and API 26 compatible.
network=(main/'java/it/essentia/launcher/NetworkStatus.java').read_text()
assert network.index('checkSelfPermission(Manifest.permission.READ_PHONE_STATE)') < network.index('manager.getActiveSubscriptionInfoList()')
assert 'Build.VERSION.SDK_INT>=29 ? SubscriptionManager.isValidSubscriptionId(id) : id>=0' in network
assert 'tm.getServiceState(' not in network
assert 'catch(SecurityException' in network
print('OK: network permission guard, API 26 fallback and no direct location-gated service state query')

# Native Back routing and API-scoped telephony listener (no AndroidX).
assert 'android:enableOnBackInvokedCallback="true"' in (main/'AndroidManifest.xml').read_text()
assert re.search(r'if\s*\(Build\.VERSION\.SDK_INT\s*>=\s*33\)\s*\{\s*getOnBackInvokedDispatcher\(\)\.registerOnBackInvokedCallback\(', activity)
assert re.search(r'@android\.annotation\.SuppressLint\("GestureBackNavigation"\)\s+@Override\s+public void onBackPressed\(\)\s*\{\s*if\s*\(Build\.VERSION\.SDK_INT\s*<\s*33\) navigateBack\(\);\s*\}', activity)
assert re.search(r'@android\.annotation\.TargetApi\(31\)\s+private final class Modern extends TelephonyCallback', network)
assert re.search(r'if\s*\(Build\.VERSION\.SDK_INT\s*>=\s*31\)\s*\{\s*try\s*\{\s*callback=new Modern\(\);', network)
assert network.count('new Modern()') == 1
assert 'Build.VERSION.SDK_INT>=31&&callback!=null' in network
print('OK: native Back dispatcher and guarded API 31 telephony callback')
