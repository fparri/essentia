from pathlib import Path
import hashlib, zipfile, json
root=Path(__file__).resolve().parents[1]
reports=[]
for p in sorted(root.glob('app/build/outputs/apk/**/*.apk')):
    assert p.name == p.name.lower(), f'APK filename must be lowercase: {p.name}'
    with zipfile.ZipFile(p) as z:
        libs=[n for n in z.namelist() if n.startswith('lib/') and n.endswith('.so')]
        assert not libs, f'Unexpected native libraries: {libs}'
        dex=[n for n in z.namelist() if n.endswith('.dex')]
    reports.append({'file':str(p.relative_to(root)),'bytes':p.stat().st_size,'sha256':hashlib.sha256(p.read_bytes()).hexdigest(),'dex':dex,'native_libraries':libs})
assert reports,'No APK built'
out=root/'app/build/reports/apk-report.json';out.parent.mkdir(parents=True,exist_ok=True);out.write_text(json.dumps(reports,indent=2))
print(out.read_text())
