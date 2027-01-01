from pathlib import Path
import re,xml.etree.ElementTree as E
base=Path('app/src/main')
for f in base.rglob('*.xml'): E.parse(f)
for f in (base/'java').rglob('*.kt'):
 s=f.read_text()
 layouts=re.findall(r'R.layout.(\w+)',s)
 if not layouts: continue
 assert len(layouts)==1
 x=(base/'res/layout'/(layouts[0]+'.xml')).read_text()
 ids=re.findall(r'@\+id/(\w+)',x)
 assert len(ids)==len(set(ids))
 missing=set(re.findall(r'R\.id\.(\w+)',s))-set(ids)
 assert not missing,(f,missing)
 print(layouts[0],len(ids))
 for d in re.findall(r'@drawable/(\w+)',x):
  assert list((base/'res/drawable').glob(d+'.*')),d
