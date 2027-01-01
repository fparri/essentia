#!/usr/bin/env python3
"""Smoke test on a dedicated disposable emulator: clears Essentia data and logcat. Standard Python only."""
import argparse
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = 'it.essentia.launcher'
COMPONENT = PACKAGE + '/.MainActivity'

def adb(*args):
    return subprocess.check_output(['adb', *args], text=True, timeout=45).strip()

def start_app():
    result=adb('shell','am','start','-W','-n',COMPONENT)
    assert 'Error:' not in result and 'Exception' not in result and 'Status: ok' in result, result
    wait_node('Settings','content-desc')
    assert any(n.get('package')==PACKAGE for n in tree().iter('node')), 'No launcher UI after start'

def tree():
    adb('shell', 'uiautomator', 'dump', '/sdcard/essentia-smoke.xml')
    return ET.fromstring(adb('shell', 'cat', '/sdcard/essentia-smoke.xml'))

def wait_node(label, attr='text', timeout=30):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        try:
            for node in tree().iter('node'):
                if node.get(attr) == label:
                    return node
        except (subprocess.SubprocessError, ET.ParseError):
            pass
        time.sleep(1)
    raise AssertionError(f'Element not found: {attr}={label}')

def tap(label, attr='text'):
    node = wait_node(label, attr)
    x1,y1,x2,y2 = map(int,re.findall(r'\d+',node.attrib['bounds']))
    adb('shell','input','tap',str((x1+x2)//2),str((y1+y2)//2))

def hold(label, duration=1200, attr='text'):
    node=wait_node(label,attr)
    x1,y1,x2,y2=map(int,re.findall(r'\d+',node.attrib['bounds']))
    x,y=str((x1+x2)//2),str((y1+y2)//2)
    adb('shell','input','swipe',x,y,x,y,str(duration))

def reveal(label, attr='text', attempts=10):
    """Scroll a settings screen until a control becomes visible."""
    for _ in range(attempts):
        root=tree()
        for node in root.iter('node'):
            if node.get(attr)==label:
                b=list(map(int,re.findall(r'\d+',node.attrib['bounds'])))
                if len(b)==4 and b[2]>b[0] and b[3]>b[1]: return
        scroll=next((n for n in root.iter('node') if n.get('scrollable')=='true' and n.get('package')==PACKAGE),None)
        if scroll is None: break
        x1,y1,x2,y2=map(int,re.findall(r'\d+',scroll.attrib['bounds']))
        x=(x1+x2)//2;h=y2-y1
        adb('shell','input','swipe',str(x),str(y1+int(h*.8)),str(x),str(y1+int(h*.25)),'400')
    raise AssertionError(f'Cannot reveal {label}')

def assert_fixed_home():
    root = tree()
    nodes = [n for n in root.iter('node') if n.get('package') == PACKAGE]
    assert nodes, 'No Essentia UI nodes'
    assert not any(n.get('scrollable') == 'true' for n in nodes), 'Home contains a scrollable container'
    assert any(n.get('content-desc','').startswith('More functions') for n in nodes), 'Overflow is not reachable'
    assert not any('SOS' in n.get('text','') for n in nodes), 'SOS is visible by default'
    assert not any(n.get('text') == 'All apps' for n in nodes), 'Duplicate all-apps button on default Home'

def assert_three_columns(labels=True):
    # In the default Home, Phone, Contacts and WhatsApp are the first three tiles.
    attr='text' if labels else 'content-desc'
    names=['Phone','Contacts','WhatsApp']
    bounds=[list(map(int,re.findall(r'\d+',wait_node(n,attr).get('bounds')))) for n in names]
    assert len({b[0] for b in bounds})==3, bounds
    assert len({b[1] for b in bounds})==1, bounds
    assert len({b[3] for b in bounds})==1, bounds
    for b in bounds: assert b[2]>b[0] and b[3]>b[1]

def verify_secondary_pages():
    found_apps = False
    for _ in range(100):
        root = tree()
        nodes = [n for n in root.iter('node') if n.get('package') == PACKAGE]
        assert not any(n.get('scrollable') == 'true' for n in nodes), 'Secondary page scrolls'
        assert any(n.get('content-desc') == 'Home' for n in nodes), 'Home not reachable'
        found_apps |= any(n.get('text') == 'All apps' for n in nodes)
        if any(n.get('content-desc') == 'Choose a function' for n in nodes):
            tap('Choose a function','content-desc')
            wait_node('All apps')
            adb('shell','input','keyevent','4')
            return
        next_nodes = [n for n in nodes if n.get('content-desc') == 'Next page' and n.get('enabled') == 'true']
        if not next_nodes:
            assert found_apps, 'All apps not reachable through pages'
            return
        tap('Next page','content-desc')
    raise AssertionError('Secondary pages did not terminate')

def dial_geometry(root, density):
    """Check positions and visible touch gaps at the standard smoke viewport."""
    grid = []
    for row in ('123', '456', '789', '*0#'):
        cells = []
        for digit in row:
            nodes = [n for n in root.iter('node') if n.get('package') == PACKAGE
                     and n.get('text') == digit and n.get('clickable') == 'true']
            assert len(nodes) == 1, f'Missing or duplicate digit {digit}'
            cells.append(tuple(map(int, re.findall(r'\d+', nodes[0].attrib['bounds']))))
        grid.append(cells)
    minimum_gap = round(8 * density / 160) - 1
    minimum_height = round(56 * density / 160) - 1
    for cells in grid:
        assert len({c[1] for c in cells}) == 1 and len({c[3] for c in cells}) == 1, cells
        for c in cells:
            assert c[2] > c[0] and c[3] - c[1] >= minimum_height, c
        assert all(right[0] - left[2] >= minimum_gap for left, right in zip(cells, cells[1:])), cells
    for upper, lower in zip(grid, grid[1:]):
        assert lower[0][1] - upper[0][3] >= minimum_gap, (upper, lower)
    assert max(c[3]-c[1] for row in grid for c in row) - min(c[3]-c[1] for row in grid for c in row) <= 1

def snapshot(path):
    with path.open('wb') as out:
        subprocess.run(['adb','exec-out','screencap','-p'],stdout=out,check=True,timeout=20)

def main():
    p=argparse.ArgumentParser();p.add_argument('apk',type=Path);p.add_argument('--out',type=Path,default=Path('smoke-results'));args=p.parse_args()
    # Refuse physical phones: test clears logcat and stops the app, and assumes an empty test profile.
    if adb('shell','getprop','ro.kernel.qemu')!='1':
        raise SystemExit('Use a dedicated emulator, not a physical phone.')
    args.out.mkdir(parents=True,exist_ok=True)
    adb('install','-r',str(args.apk.resolve()))
    adb('shell','pm','clear',PACKAGE)
    old_font=adb('shell','settings','get','system','font_scale')
    adb('logcat','-c')
    try:
        adb('shell','wm','size','1080x2160');adb('shell','wm','density','440');adb('shell','settings','put','system','font_scale','1.0')
        adb('shell','am','force-stop',PACKAGE)
        start_app()
        wait_node('Settings','content-desc');wait_node('More functions','content-desc')
        # A header alone is not proof that the asynchronously measured tiles rendered.
        wait_node('Phone');wait_node('Contacts');assert_fixed_home();snapshot(args.out/'home.png')
        # Repeated external round trips (no user data or role changes).
        for _ in range(3):
            adb('shell','am','start','-a','android.settings.SETTINGS')
            start_app()
            wait_node('Phone');wait_node('Contacts');assert_fixed_home()
        snapshot(args.out/'home-return.png')
        before=wait_node('More functions','content-desc').get('bounds');adb('shell','input','swipe','540','1700','540','700','300');assert_fixed_home();assert wait_node('More functions','content-desc').get('bounds')==before, 'Home position changed after swipe'
        tap('Settings','content-desc');wait_node('Appearance');snapshot(args.out/'settings.png')
        reveal('Backup and restore');tap('Backup and restore');wait_node('Export settings');wait_node('Import settings');snapshot(args.out/'backup-dialog.png');adb('shell','input','keyevent','4');wait_node('Appearance')
        tap('Home buttons');wait_node('Custom home apps');reveal('Reorder Home buttons');tap('Reorder Home buttons');wait_node('Move down Phone','content-desc');tap('Move down Phone','content-desc');wait_node('Move up Phone','content-desc');tap('Move up Phone','content-desc');reveal('Done');tap('Done');reveal('Custom home apps');tap('Custom home apps');wait_node('Add an app');snapshot(args.out/'shortcuts.png');tap('Add an app');wait_node('Search apps');tap('Back','content-desc');wait_node('Add an app');tap('Back','content-desc');wait_node('Custom home apps');tap('Back','content-desc');wait_node('Appearance')
        reveal('Advanced settings');tap('Advanced settings');reveal('Notification diagnostics');tap('Notification diagnostics')
        wait_node('Refresh report');wait_node('Copy diagnostic report');snapshot(args.out/'notification-diagnostics.png')
        tap('Refresh report');wait_node('Copy diagnostic report')
        # Read-only: do not activate assistant, clipboard or grant notification access.
        tap('Back','content-desc');wait_node('Advanced settings');tap('Back','content-desc');tap('Home','content-desc');wait_node('Settings','content-desc')
        tap('Phone');wait_node('Phone number','content-desc');wait_node('1');dial_geometry(tree(),440);snapshot(args.out/'phone.png')
        tap('1');tap('2');assert wait_node('Phone number','content-desc').get('text')=='12', 'Dialer input mismatch'
        tap('Delete digit','content-desc');assert wait_node('Phone number','content-desc').get('text')=='1', 'Dialer erase mismatch'
        tap('Delete digit','content-desc');assert wait_node('Phone number','content-desc').get('text') in ('','Phone number'), 'Dialer erase mismatch'
        assert not any(n.get('text') in ('Clear all','Speed dial') for n in tree().iter('node')), 'Removed dialer actions still visible'
        # No call, no SOS action, no permission grant, no media/contact modification.
        adb('shell','input','keyevent','4');wait_node('Settings','content-desc')
        adb('shell','am','force-stop',PACKAGE);start_app()
        wait_node('Settings','content-desc')
        wait_node('More functions','content-desc');tap('More functions','content-desc');wait_node('Home','content-desc');verify_secondary_pages();wait_node('Home','content-desc');tap('Home','content-desc');wait_node('Settings','content-desc')
        # Regression: three columns below 400dp, with and without labels; survive process restart.
        tap('Settings','content-desc');tap('Home buttons');tap('Home layout preview');wait_node('Home columns, Two columns','content-desc');snapshot(args.out/'home-preview.png');tap('Back','content-desc');wait_node('Home buttons');tap('Home columns, Two columns','content-desc');tap('Three columns')
        tap('Home','content-desc');assert_three_columns();snapshot(args.out/'home-three-labels.png')
        tap('Settings','content-desc');tap('Home buttons');tap('Show app names');tap('Home','content-desc')
        assert_three_columns(False);snapshot(args.out/'home-three-icons.png')
        adb('shell','am','force-stop',PACKAGE);start_app()
        assert_three_columns(False)
        tap('Settings','content-desc');tap('Home buttons');tap('Show app names');tap('Home columns, Three columns','content-desc');tap('Two columns');tap('Home','content-desc')
        for label,size,density,font in [('compact','720x1280','320','1.3'),('wide-short','1280x720','320','1.0')]:
            adb('shell','wm','size',size);adb('shell','wm','density',density);adb('shell','settings','put','system','font_scale',font)
            adb('shell','am','force-stop',PACKAGE);start_app()
            wait_node('More functions','content-desc');assert_fixed_home();snapshot(args.out/('home-'+label+'.png'))
            tap('More functions','content-desc');wait_node('Home','content-desc');verify_secondary_pages();tap('Home','content-desc');wait_node('Settings','content-desc')
        print('PASS: launch, settings, navigation, dialer, restart, dialer input and erase, fixed Home after swipe, overflow in 3 viewports')
    finally:
        adb('shell','wm','size','reset');adb('shell','wm','density','reset')
        if old_font=='null': adb('shell','settings','delete','system','font_scale')
        else: adb('shell','settings','put','system','font_scale',old_font)
        log=adb('logcat','-d','-s','AndroidRuntime:E');(args.out/'android-runtime.txt').write_text(log,encoding='utf-8')
        adb('shell','rm','-f','/sdcard/essentia-smoke.xml')
        if re.search(r'Process:\s*'+re.escape(PACKAGE)+r'(?=\s|,|$)',log):
            raise AssertionError('AndroidRuntime reported a crash in Essentia')

if __name__=='__main__':main()
