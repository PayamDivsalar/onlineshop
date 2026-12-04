#!/usr/bin/env python3
"""Print a one-line summary per PDF page (orientation, text length, heading markers)."""
import re
import sys
from pathlib import Path

from pypdf import PdfReader

path = Path(sys.argv[1]) if len(sys.argv) > 1 else Path(__file__).resolve().parents[1] / "System_Modeling_Report.pdf"
reader = PdfReader(str(path))
rows = []
for i, page in enumerate(reader.pages, 1):
    text = page.extract_text() or ""
    orient = "L" if float(page.mediabox.width) > float(page.mediabox.height) else "P"
    marks = ",".join(re.findall(r"§([^§]+)§", text))
    rows.append(f"{i}{orient}:{len(text)}:{marks}")
print(len(reader.pages), "pages,", round(path.stat().st_size / 1e6, 2), "MB")
print(" | ".join(rows))
