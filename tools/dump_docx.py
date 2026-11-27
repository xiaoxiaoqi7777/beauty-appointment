import sys
import io
from docx import Document
from docx.table import Table
from docx.text.paragraph import Paragraph
from docx.oxml.ns import qn


def iter_block_items(parent):
    from docx.document import Document as _Doc
    if isinstance(parent, _Doc):
        parent_elm = parent.element.body
    else:
        parent_elm = parent._tc
    for child in parent_elm.iterchildren():
        if child.tag == qn('w:p'):
            yield Paragraph(child, parent)
        elif child.tag == qn('w:tbl'):
            yield Table(child, parent)


def dump(path):
    doc = Document(path)
    out = []
    out.append(f'===== {path} =====')
    i = 0
    for block in iter_block_items(doc):
        if isinstance(block, Paragraph):
            t = block.text.strip()
            if t:
                out.append(f'[P{i}][{block.style.name}] {t}')
            i += 1
        else:
            out.append(f'[TABLE rows={len(block.rows)} cols={len(block.columns)}]')
            for r, row in enumerate(block.rows):
                cells = [' '.join(cell.text.split()) for cell in row.cells]
                out.append(f'  R{r}: ' + ' | '.join(cells))
    for s in doc.sections:
        out.append(f'[SECTION] page={s.page_width}x{s.page_height} margins L{s.left_margin} R{s.right_margin} T{s.top_margin} B{s.bottom_margin}')
    return '\n'.join(out)


src = sys.argv[1]
dst = sys.argv[2]
text = dump(src)
with io.open(dst, 'w', encoding='utf-8', newline='\n') as f:
    f.write(text)
print('written', dst, len(text))
