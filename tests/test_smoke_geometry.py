#!/usr/bin/env python3
"""Check smoke geometry assertions with synthetic UI XML, not an emulator."""
from pathlib import Path
import runpy
import xml.etree.ElementTree as ET

helper=runpy.run_path(str(Path(__file__).resolve().parents[1] / 'scripts/smoke_device.py'))
def fixture(gap=8, height=56):
    root=ET.Element('hierarchy')
    for index,key in enumerate('123456789*0#'):
        row,col=divmod(index,3)
        x=col*(80+gap); y=row*(height+gap)
        ET.SubElement(root,'node',{'package':helper['PACKAGE'],'text':key,'clickable':'true',
            'bounds':f'[{x},{y}][{x+80},{y+height}]'})
    return root
helper['dial_geometry'](fixture(),160)
for root in (fixture(gap=0),fixture(height=40)):
    try:helper['dial_geometry'](root,160)
    except AssertionError:pass
    else:raise AssertionError('Geometry regression was not detected')
print('PASS: synthetic smoke geometry acceptance and two rejection cases')
