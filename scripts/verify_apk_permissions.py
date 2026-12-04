#!/usr/bin/env python3
"""Compare APK permissions reported by the Android SDK with the source manifest."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1]
ns = '{http://schemas.android.com/apk/res/android}'
manifest = ET.parse(root / 'app/src/main/AndroidManifest.xml').getroot()
expected = {x.get(ns+'name') for x in manifest.findall('uses-permission')}
actual = {line.strip() for line in Path(sys.argv[1]).read_text().splitlines() if line.strip()}
assert actual == expected, f'Unexpected APK permissions: {actual-expected}; missing: {expected-actual}'
print(f'OK: {len(actual)} APK permissions match the source manifest')
