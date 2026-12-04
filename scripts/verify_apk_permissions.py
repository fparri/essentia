#!/usr/bin/env python3
"""Compare APK permissions and SDK limits reported by apkanalyzer with the source manifest."""
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
ns = '{http://schemas.android.com/apk/res/android}'
manifest = ET.parse(root / 'app/src/main/AndroidManifest.xml').getroot()
expected = {(x.get(ns + 'name'), x.get(ns + 'maxSdkVersion'))
            for x in manifest.findall('uses-permission')}

# apkanalyzer can print a bare name or append an SDK limit, e.g.
# android.permission.READ_EXTERNAL_STORAGE' maxSdkVersion='32
# Accept the optional surrounding quotes as well.
pattern = re.compile(r"(?:uses-permission:\s*name=)?['\"]?([A-Za-z0-9_.]+)['\"]?"
                     r"(?:\s+maxSdkVersion=['\"]?([0-9]+)['\"]?)?")
actual = set()
for line in Path(sys.argv[1]).read_text(encoding='utf-8').splitlines():
    line = line.strip()
    if not line:
        continue
    match = pattern.fullmatch(line)
    if not match:
        raise SystemExit(f'Unrecognized APK permission entry: {line!r}')
    actual.add(match.groups())

if actual != expected:
    raise SystemExit(f'Unexpected APK permissions or SDK limits: {actual - expected}; '
                     f'missing: {expected - actual}')
print(f'OK: {len(actual)} APK permissions and SDK limits match the source manifest')
