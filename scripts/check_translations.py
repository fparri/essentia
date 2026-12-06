#!/usr/bin/env python3
"""Validate native Android translations; show real coverage, never invent translations."""
from pathlib import Path
import argparse, re, xml.etree.ElementTree as ET

root=Path(__file__).resolve().parents[1]
res=root/'app/src/main/res'
base=res/'values/strings.xml'
# Supported full catalogs; English is the unqualified fallback.
REQUIRED_LOCALES=set('it es fr pt de zh hi ar ru b+id ja bn ur tr ko vi pl th uk b+zh+Hant'.split())
REGIONAL_PARENTS={'b+es+419':'es','es-rUS':'es','pt-rPT':'pt'}

def catalog(path):
    d={}
    for e in ET.parse(path).getroot():
        if e.tag not in ('string','plurals'): continue
        k=(e.tag,e.get('name'))
        assert k[1] and k not in d,(path,'duplicate or missing key',k)
        d[k]=e
    return d

def placeholders(text):
    return sorted(re.findall(r'%(?:\d+\$)?[dsf]',text or ''))

def validate(default,localized,path):
    for k,e in localized.items():
        assert k in default,(path,'unknown key',k)
        b=default[k]
        assert b.get('translatable')!='false',(path,'non-translatable key',k)
        if e.tag=='string':
            assert (e.text or '').strip(),(path,'empty translation',k)
            assert placeholders(e.text)==placeholders(b.text),(path,'format parameters',k)
        else:
            qs=[i.get('quantity') for i in e]
            assert 'other' in qs and len(qs)==len(set(qs)) and set(qs)<={'zero','one','two','few','many','other'},(path,'plural forms',k)
            expected=placeholders(b.find("item[@quantity='other']").text)
            for i in e:assert placeholders(i.text)==expected,(path,'plural parameters',k)

def main():
    a=argparse.ArgumentParser();a.add_argument('--strict',action='store_true');a.add_argument('--init');a.add_argument('--report',action='store_true');args=a.parse_args()
    default=catalog(base); required={k for k,e in default.items() if e.get('translatable')!='false'}
    if args.init:
        loc=args.init
        assert re.fullmatch(r'(?:[a-z]{2,3}(?:-r[A-Z]{2})?|b\+[a-zA-Z0-9+]+)',loc),'Invalid locale qualifier'
        f=res/('values-'+loc)/'strings.xml';assert not f.exists(),'Translation file exists';f.parent.mkdir(exist_ok=True)
        text='<!-- Uncomment and translate individual entries. Missing entries use English. -->\n<resources>\n'
        for k in sorted(required):text+='    <!-- '+ET.tostring(default[k],encoding='unicode').strip().replace('--','—')+' -->\n'
        f.write_text(text+'</resources>\n',encoding='utf-8');print(f);return
    code='\n'.join(f.read_text() for f in (root/'app/src/main/java').rglob('*.java'))
    for typ,k in re.findall(r'(?<!android\.)\bR\.(string|plurals)\.(\w+)',code):assert (typ,k) in default,('Missing Java resource',typ,k)
    catalogs={f.parent.name[7:]:catalog(f) for f in sorted(res.glob('values-*/strings.xml'))}
    if args.strict:
        assert REQUIRED_LOCALES<=catalogs.keys(), ('missing locale files',sorted(REQUIRED_LOCALES-catalogs.keys()))
        assert REGIONAL_PARENTS.keys()<=catalogs.keys(), ('missing regional files',sorted(REGIONAL_PARENTS.keys()-catalogs.keys()))
    rows=[('en (default)',len(required),len(required),len(required),'')]
    for loc,d in catalogs.items():
        f=res/('values-'+loc)/'strings.xml';validate(default,d,f)
        parent=REGIONAL_PARENTS.get(loc)
        if parent is None and '-r' in loc: parent=loc.split('-r',1)[0]
        explicit=required & set(d)
        effective=required & (set(d)|set(catalogs.get(parent,{})))
        count=len(explicit); covered=len(effective); missing=required-effective
        rows.append((loc,count,len(required),covered,parent or ''))
        print(f'{loc:15s} {count:3d}/{len(required)} explicit; {covered}/{len(required)} effective'+(f' (inherits {parent})' if parent else ''))
        if loc=='it' or args.strict: assert not missing,(loc,'missing',sorted(missing))
    if args.report:
        s='# Translation coverage\n\nCounts reflect resource entries, not native-speaker review or device testing. Regional overrides inherit their base-language resources; effective coverage excludes English fallback. English is the complete default catalog.\n\n| Locale | Explicit entries | Catalog | Effective entries | Coverage | Inherits |\n|---|---:|---:|---:|---:|---|\n'
        for loc,c,n,e,parent in rows:s+=f'| {loc} | {c} | {n} | {e} | {e/n:.1%} | {parent or "—"} |\n'
        (root/'docs/TRANSLATION_COVERAGE.md').write_text(s,encoding='utf-8')
    print('OK: XML, unique keys, Java references, format arguments and catalog coverage.')
if __name__=='__main__':main()
