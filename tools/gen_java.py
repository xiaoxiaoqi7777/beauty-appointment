# -*- coding: utf-8 -*-
"""Generate MyBatis-Plus entities and mappers from the schema script.

Reads docs/beauty_appointment.sql (the file that was executed against MySQL), so
the Java classes always mirror the DDL that is actually deployed.
"""
import io
import os
import re

SQL = r'D:\WorkSpace\beauty-appointment\docs\beauty_appointment.sql'
ROOT = r'D:\WorkSpace\beauty-appointment\src\main\java\com\lsy\beautyappointment'
PKG = 'com.lsy.beautyappointment'

CLASS_OVERRIDES = {'orders': 'Order'}

TYPE_MAP = [
    ('BIGINT', 'Long'),
    ('INT', 'Integer'),
    ('TINYINT', 'Integer'),
    ('DECIMAL', 'BigDecimal'),
    ('VARCHAR', 'String'),
    ('TEXT', 'String'),
    ('DATETIME', 'LocalDateTime'),
    ('DATE', 'LocalDate'),
    ('TIME', 'LocalTime'),
]

IMPORTS = {
    'BigDecimal': 'java.math.BigDecimal',
    'LocalDate': 'java.time.LocalDate',
    'LocalDateTime': 'java.time.LocalDateTime',
    'LocalTime': 'java.time.LocalTime',
}


def camel(name):
    parts = name.split('_')
    return parts[0] + ''.join(p.capitalize() for p in parts[1:])


def java_type(sql_type):
    base = sql_type.split('(')[0].upper()
    for key, val in TYPE_MAP:
        if base == key:
            return val
    raise ValueError(f'unknown type {sql_type}')


def parse(sql_path):
    text = io.open(sql_path, encoding='utf-8').read()
    tables = []
    for m in re.finditer(r'CREATE TABLE `(\w+)` \((.*?)\n\) ENGINE[^;]*?COMMENT = \'([^\']*)\'', text, re.S):
        name, body, comment = m.group(1), m.group(2), m.group(3)
        cols = []
        for line in body.split('\n'):
            line = line.strip().rstrip(',')
            cm = re.match(r'^`(\w+)`\s+([A-Z]+(?:\(\s*\d+(?:\s*,\s*\d+)?\s*\))?)\s*(.*)$', line)
            if not cm:
                continue
            col, sql_type, rest = cm.group(1), cm.group(2), cm.group(3)
            note = ''
            nm = re.search(r"COMMENT '([^']*)'", rest)
            if nm:
                note = nm.group(1)
            cols.append({'col': col, 'type': sql_type, 'note': note})
        tables.append({'table': name, 'comment': comment, 'cols': cols})
    return tables


def entity_source(t):
    cls = CLASS_OVERRIDES.get(t['table'], ''.join(p.capitalize() for p in t['table'].split('_')))
    used = {java_type(c['type']) for c in t['cols']}
    other_imports = sorted(IMPORTS[u] for u in used if u in IMPORTS)

    lines = [
        f'package {PKG}.entity;',
        '',
        'import com.baomidou.mybatisplus.annotation.IdType;',
        'import com.baomidou.mybatisplus.annotation.TableId;',
        'import com.baomidou.mybatisplus.annotation.TableName;',
        'import lombok.Data;',
        '',
        'import java.io.Serializable;',
    ]
    for imp in other_imports:
        lines.append(f'import {imp};')
    lines += [
        '',
        '/**',
        f' * {t["comment"]}（{t["table"]}）',
        ' *',
        ' * <p>对应数据库表结构，字段与表一一映射。</p>',
        ' */',
        '@Data',
        f'@TableName("{t["table"]}")',
        f'public class {cls} implements Serializable {{',
        '',
        '    private static final long serialVersionUID = 1L;',
        '',
    ]
    for c in t['cols']:
        jt = java_type(c['type'])
        fld = camel(c['col'])
        note = c['note'] or fld
        if c['col'] == 'id':
            lines.append(f'    /** {note} */')
            lines.append('    @TableId(value = "id", type = IdType.AUTO)')
            lines.append(f'    private {jt} id;')
        else:
            lines.append(f'    /** {note} */')
            lines.append(f'    private {jt} {fld};')
        lines.append('')
    lines[-1] = '}'
    lines.append('')
    return cls, '\n'.join(lines)


def mapper_source(cls, comment):
    return '\n'.join([
        f'package {PKG}.mapper;',
        '',
        'import com.baomidou.mybatisplus.core.mapper.BaseMapper;',
        f'import {PKG}.entity.{cls};',
        'import org.apache.ibatis.annotations.Mapper;',
        '',
        '/**',
        f' * {comment} Mapper',
        ' */',
        '@Mapper',
        f'public interface {cls}Mapper extends BaseMapper<{cls}> {{',
        '}',
        '',
    ])


def main():
    tables = parse(SQL)
    ent_dir = os.path.join(ROOT, 'entity')
    map_dir = os.path.join(ROOT, 'mapper')
    os.makedirs(ent_dir, exist_ok=True)
    os.makedirs(map_dir, exist_ok=True)

    for t in tables:
        cls, src = entity_source(t)
        io.open(os.path.join(ent_dir, f'{cls}.java'), 'w', encoding='utf-8', newline='\n').write(src)
        io.open(os.path.join(map_dir, f'{cls}Mapper.java'), 'w', encoding='utf-8',
                newline='\n').write(mapper_source(cls, t['comment']))
    print(f'generated {len(tables)} entities + {len(tables)} mappers')
    for t in tables:
        print('  ', t['table'], '->', CLASS_OVERRIDES.get(t['table'], t['table']), len(t['cols']), 'columns')


if __name__ == '__main__':
    main()
