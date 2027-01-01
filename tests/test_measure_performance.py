#!/usr/bin/env python3
"""Offline regression for report provenance and incomplete capture detection."""
import json
from pathlib import Path
import runpy
import subprocess
import sys
import tempfile
from unittest.mock import patch

SCRIPT = Path(__file__).resolve().parents[1] / 'scripts/measure_performance.py'

def test(failure):
    with tempfile.TemporaryDirectory() as folder:
        def fake(args, **kwargs):
            if 'get-state' in args: return 'device'
            if 'path' in args: return 'package:/test/base.apk'
            if 'package' in args:
                return '' if failure == 'installed-version' else '    versionCode=53 minSdk=26\n    versionName=0.9.43\n'
            if 'getprop' in args: return '36'
            if failure == 'meminfo' and 'meminfo' in args:
                raise subprocess.CalledProcessError(1, args, output='mock error')
            return 'mock metrics'
        with patch.object(sys, 'argv', [str(SCRIPT), '--out', folder]), patch.object(subprocess, 'check_output', side_effect=fake):
            try:
                runpy.run_path(str(SCRIPT), run_name='__main__')
            except SystemExit as exc:
                assert failure and failure in str(exc)
            else:
                assert not failure
        run = next(Path(folder).iterdir())
        metadata=json.loads((run/'run.json').read_text())
        assert metadata['version_code'] == (None if failure == 'installed-version' else 53)
        assert metadata['version_name'] == (None if failure == 'installed-version' else '0.9.43')
        assert json.loads((run/'capture-status.json').read_text())['failed'] == ([failure] if failure else [])

for scenario in (None, 'meminfo', 'installed-version'):
    test(scenario)
print('PASS: 3 mocked performance report scenarios (not ADB/device measurements)')
