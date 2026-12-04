#!/usr/bin/env python3
"""Render PDF pages to PNG for visual checks (needs: pip install pymupdf pillow).

Usage:
  python docs/tools/pdf_preview.py [pages e.g. 1,2,7-9 | all] [zoom]      -> page-NN.png
  python docs/tools/pdf_preview.py sheet 9-14 [cols] [zoom]                -> sheet.png (contact sheet)
Output folder: docs/tools/.cache/preview/
"""
import sys
from pathlib import Path

import pymupdf as fitz
from PIL import Image

DOCS = Path(__file__).resolve().parents[1]
pdf = fitz.open(DOCS / "System_Modeling_Report.pdf")
out = DOCS / "tools" / ".cache" / "preview"
out.mkdir(parents=True, exist_ok=True)


def parse(spec: str) -> list[int]:
    if spec == "all":
        return list(range(1, len(pdf) + 1))
    pages: list[int] = []
    for part in spec.split(","):
        if "-" in part:
            a, b = part.split("-")
            pages += list(range(int(a), int(b) + 1))
        else:
            pages.append(int(part))
    return pages


def render(n: int, zoom: float) -> Image.Image:
    pix = pdf[n - 1].get_pixmap(matrix=fitz.Matrix(zoom, zoom))
    return Image.frombytes("RGB", (pix.width, pix.height), pix.samples)


if len(sys.argv) > 1 and sys.argv[1] == "sheet":
    pages = parse(sys.argv[2])
    cols = int(sys.argv[3]) if len(sys.argv) > 3 else 3
    zoom = float(sys.argv[4]) if len(sys.argv) > 4 else 0.75
    imgs = [render(n, zoom) for n in pages]
    cw = max(i.width for i in imgs)
    ch = max(i.height for i in imgs)
    rows = (len(imgs) + cols - 1) // cols
    sheet = Image.new("RGB", (cols * cw + (cols + 1) * 8, rows * ch + (rows + 1) * 8), (120, 120, 120))
    for idx, im in enumerate(imgs):
        r, c = divmod(idx, cols)
        sheet.paste(im, (8 + c * (cw + 8), 8 + r * (ch + 8)))
    sheet.save(out / "sheet.png")
    print("sheet", pages, sheet.size)
else:
    spec = sys.argv[1] if len(sys.argv) > 1 else "all"
    zoom = float(sys.argv[2]) if len(sys.argv) > 2 else 1.3
    pages = parse(spec)
    for n in pages:
        render(n, zoom).save(out / f"page-{n:02d}.png")
    print("rendered", len(pages), "pages to", out)
