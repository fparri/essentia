#!/usr/bin/env python3
"""Local-only ADB snapshots. No log resets, no telemetry, no app data changes."""
import argparse
import datetime as dt
import json
import re
from pathlib import Path
import subprocess
import time

PACKAGE = 'it.essentia.launcher'

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--serial', help='ADB device serial (required if multiple devices)')
    p.add_argument('--out', type=Path, default=Path('performance-reports'))
    p.add_argument('--cold-starts', type=int, default=0, choices=range(0, 11), help='Optional explicit force-stop/start repetitions (0–10); temporarily interrupts the launcher')
    args = p.parse_args()
    stamp = dt.datetime.now(dt.timezone.utc).strftime('%Y%m%dt%H%M%Sz')
    out = args.out / stamp
    out.mkdir(parents=True, exist_ok=False)
    base = ['adb'] + (['-s', args.serial] if args.serial else [])
    def adb(*command):
        return subprocess.check_output(base + list(command), text=True, timeout=60, stderr=subprocess.STDOUT)
    failed = []
    def capture(name, *command):
        try:
            text = adb(*command)
        except (subprocess.CalledProcessError, subprocess.TimeoutExpired) as e:
            failed.append(name)
            text = f'Capture failed: {e}\n' + str(getattr(e, 'output', '') or '')
        (out / (name + '.txt')).write_text(text, encoding='utf-8')
        return text
    if adb('get-state').strip() != 'device':
        raise SystemExit('ADB device not ready')
    if not adb('shell', 'pm', 'path', PACKAGE).strip().startswith('package:'):
        raise SystemExit('Essentia is not installed')
    installed = adb('shell','dumpsys','package',PACKAGE)
    version = re.search(r'(?m)^\s*versionName=(\S+)', installed)
    code = re.search(r'(?m)^\s*versionCode=(\d+)', installed)
    metadata = {'utc': stamp, 'api': adb('shell','getprop','ro.build.version.sdk').strip(),
                'package': PACKAGE, 'version_name': version.group(1) if version else None,
                'version_code': int(code.group(1)) if code else None, 'cold_starts': args.cold_starts}
    if not version or not code:
        failed.append('installed-version')
    (out/'run.json').write_text(json.dumps(metadata, indent=2),encoding='utf-8')
    # Capture current session before optional force-stop, to preserve meaningful graphics stats.
    capture('meminfo','shell','dumpsys','meminfo',PACKAGE)
    capture('gfxinfo','shell','dumpsys','gfxinfo',PACKAGE,'framestats')
    capture('batterystats','shell','dumpsys','batterystats','--charged',PACKAGE)
    def fully_drawn_lines():
        try:
            log=adb('logcat','-d','-t','1500','-s','ActivityTaskManager:I','ActivityManager:I')
            return [line for line in log.splitlines() if 'Fully drawn ' + PACKAGE + '/' in line]
        except (subprocess.CalledProcessError, subprocess.TimeoutExpired):
            return []
    if args.cold_starts:
        print('Optional cold-start measurement: force-stopping Essentia may briefly interrupt your Home. No settings are cleared.')
        for i in range(args.cold_starts):
            before=set(fully_drawn_lines())
            adb('shell','am','force-stop',PACKAGE)
            text=capture(f'cold-start-{i+1:02d}','shell','am','start','-W','-n',PACKAGE+'/.MainActivity')
            if 'Status: ok' not in text:
                if f'cold-start-{i+1:02d}' not in failed: failed.append(f'cold-start-{i+1:02d}')
                break
            time.sleep(2)
            drawn=[line for line in fully_drawn_lines() if line not in before]
            (out / f'fully-drawn-{i+1:02d}.txt').write_text('\n'.join(drawn) if drawn else 'No matching platform log available; fully drawn time unknown.\n',encoding='utf-8')
    (out/'capture-status.json').write_text(json.dumps({'failed': failed}, indent=2), encoding='utf-8')
    print(f'Local reports: {out}. Review before sharing; battery data is an estimate, not a controlled benchmark.')
    if failed:
        raise SystemExit('Incomplete measurement: ' + ', '.join(failed))

if __name__ == '__main__':
    main()
