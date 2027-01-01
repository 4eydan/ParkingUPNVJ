import sqlite3, re
from pathlib import Path
source = next(Path('app/src/main').rglob('AppDatabase.kt')).read_text()
sql = re.search(r'db.execSQL\("([^"]+)"\)', source)[1]
db = sqlite3.connect(':memory:')
db.execute('create table unit_lahan_parkir(lahan_induk text,nama text,is_used integer)')
rows = [(v,f'{r}-{i:02}',int(i==1)) for v in ['car','motor'] for r in 'AB' for i in range(1,9)]
db.executemany('insert into unit_lahan_parkir values(?,?,?)', rows)
db.execute(sql)
assert db.execute('select * from unit_lahan_parkir order by rowid').fetchall()==rows
try:
    db.execute("insert into unit_lahan_parkir values('car','A-01',0)")
except sqlite3.IntegrityError:
    print('SQLite slot index checks passed')
else:
    raise AssertionError('duplicate allowed')
