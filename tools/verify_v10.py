# -*- coding: utf-8 -*-
"""Verify the live MySQL schema against V1.0 of the design document.

Checks every table's columns (name, order, type, nullability, primary key)
and every index listed in section 五 (fields and unique/non-unique).

Usage: python verify_v10.py <columns.tsv> <indexes.tsv>
"""
import io
import re
import sys

from docx import Document
from docx.oxml.ns import qn
from docx.table import Table
from docx.text.paragraph import Paragraph

DOCX = r'D:\homework\毕设\数据库设计说明书.docx'
COLS_TSV, IDX_TSV = sys.argv[1], sys.argv[2]

problems = []


def norm_type(t):
    return t.upper().replace(' ', '')


def read_doc(path):
    doc = Document(path)
    items = []
    for child in doc.element.body.iterchildren():
        if child.tag == qn('w:p'):
            items.append(('p', Paragraph(child, doc)))
        elif child.tag == qn('w:tbl'):
            items.append(('t', Table(child, doc)))

    tables, order, current = {}, [], None
    for kind, obj in items:
        if kind == 'p':
            if obj.style.name == 'Heading 1':
                current = None
            m = re.match(r'^\s*4\.\d+\s+(.+?)（(\w+)）\s*$', obj.text)
            if obj.style.name == 'Heading 2' and m:
                current = m.group(2)
                order.append(current)
                tables[current] = []
        elif current is not None and obj.rows:
            header = [c.text.strip() for c in obj.rows[0].cells]
            if header[:2] == ['字段名称', '数据类型'] and not tables[current]:
                for row in obj.rows[1:]:
                    c = [x.text.strip() for x in row.cells]
                    tables[current].append({
                        'name': c[0], 'type': c[1], 'pk': c[2] == '是',
                        'nullable': c[3] == '是', 'note': c[4],
                    })

    index_doc = []
    for tbl in doc.tables:
        hdr = [c.text.strip() for c in tbl.rows[0].cells]
        if hdr[:4] == ['数据表', '索引字段', '索引类型', '设计目的']:
            for row in tbl.rows[1:]:
                c = [x.text.strip() for x in row.cells]
                index_doc.append({
                    'table': c[0],
                    'cols': [x.strip() for x in c[1].split('、')],
                    'type': c[2],
                })
            break
    return tables, order, index_doc


def read_tsv(path, keys):
    rows = []
    with io.open(path, encoding='utf-8') as f:
        for line in f:
            parts = line.rstrip('\n').split('\t')
            if len(parts) < len(keys) or parts[0] == keys[0]:
                continue
            rows.append(dict(zip(keys, parts)))
    return rows


# ---------------- columns ----------------
doc_tables, doc_order, doc_index = read_doc(DOCX)
db_cols = read_tsv(COLS_TSV, ['table', 'column', 'type', 'nullable', 'key'])

db_tables = {}
db_order = []
for r in db_cols:
    if r['table'] not in db_tables:
        db_tables[r['table']] = []
        db_order.append(r['table'])
    db_tables[r['table']].append(r)

print(f'doc tables={len(doc_order)}  db tables={len(db_order)}')
if set(doc_order) != set(db_order):
    problems.append(f'table set differs: missing={sorted(set(doc_order)-set(db_order))} '
                    f'extra={sorted(set(db_order)-set(doc_order))}')

for t in doc_order:
    if t not in db_tables:
        continue
    d = doc_tables[t]
    s = db_tables[t]
    if [x['name'] for x in d] != [x['table'] and x['column'] for x in s]:
        problems.append(f'{t}: column order/name differs\n  doc: {[x["name"] for x in d]}\n'
                        f'  db : {[x["column"] for x in s]}')
        continue
    for dc, sc in zip(d, s):
        if norm_type(dc['type']) != norm_type(sc['type']):
            problems.append(f'{t}.{dc["name"]}: type doc={dc["type"]} db={sc["type"]}')
        if dc['nullable'] != (sc['nullable'] == 'YES'):
            problems.append(f'{t}.{dc["name"]}: nullable doc={dc["nullable"]} db={sc["nullable"]}')
        if dc['pk'] != (sc['key'] == 'PRI'):
            problems.append(f'{t}.{dc["name"]}: primary key doc={dc["pk"]} db={sc["key"]}')

# ---------------- indexes ----------------
rows = read_tsv(IDX_TSV, ['table', 'index', 'non_unique', 'seq', 'column'])
groups = {}
for r in rows:
    key = (r['table'], r['index'])
    groups.setdefault(key, {'non_unique': r['non_unique'], 'cols': []})
    groups[key]['cols'].append((int(r['seq']), r['column']))

built = []
for (t, name), info in groups.items():
    cols = [c for _, c in sorted(info['cols'])]
    built.append({'table': t, 'index': name, 'cols': cols,
                  'unique': info['non_unique'] == '0'})

print(f'indexes in db={len(built)}  indexes in doc={len(doc_index)}')
for di in doc_index:
    want_unique = '唯一' in di['type']
    match = [b for b in built if b['table'] == di['table'] and b['cols'] == di['cols']]
    if not match:
        problems.append(f'index missing: {di["table"]}({",".join(di["cols"])}) [{di["type"]}]')
        continue
    if not any(b['unique'] == want_unique for b in match):
        problems.append(f'index uniqueness mismatch: {di["table"]}({",".join(di["cols"])}) '
                        f'doc={di["type"]} db={[b["unique"] for b in match]}')

doc_cols = {(di['table'], c) for di in doc_index for c in di['cols']}
extra_unique = [b for b in built if b['unique'] and
                not any(b['table'] == di['table'] and b['cols'] == di['cols'] for di in doc_index)]
if extra_unique:
    print('note: extra unique indexes beyond the document:',
          [(b['table'], b['cols']) for b in extra_unique])

if problems:
    print('\nPROBLEMS:')
    for p in problems:
        print(' -', p)
    sys.exit(1)
print(f'\nOK: live schema matches V1.0 - {len(doc_order)} tables, '
      f'{sum(len(v) for v in doc_tables.values())} columns, {len(doc_index)} indexes.')
