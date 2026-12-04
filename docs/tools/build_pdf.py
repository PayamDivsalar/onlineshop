#!/usr/bin/env python3
"""Build docs/System_Modeling_Report.pdf from docs/System_Modeling_Report.md.

Pipeline
  Markdown (python-markdown)  ->  HTML (RTL, Vazirmatn, named landscape pages)
  ->  Microsoft Edge / Chrome (puppeteer-core)  ->  PDF with outline + page numbers
  ->  second pass: TOC page numbers are measured from the first PDF (pypdf).

Requirements: Python 3.9+, `pip install markdown pypdf`, Node 18+, and in docs/tools:
`npm install` (puppeteer-core, vazirmatn).  A Chromium-based browser (Edge is on every
Windows 10/11 machine) is located automatically or via the BROWSER env variable.

Usage:  python docs/tools/build_pdf.py
"""

from __future__ import annotations

import html
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

import markdown

TOOLS = Path(__file__).resolve().parent
DOCS = TOOLS.parent
SRC_MD = DOCS / "System_Modeling_Report.md"
OUT_PDF = DOCS / "System_Modeling_Report.pdf"
IMG_DIR = DOCS / "diagrams" / "img"
CACHE = TOOLS / ".cache"
CACHE.mkdir(exist_ok=True)

COVER = {
    "kicker": "درس طراحی نرم‌افزار — فاز دوم",
    "title": "مدل‌سازی معماری سیستم فروشگاه آنلاین",
    "subtitle": "نمودارهای UML کلاس، شیء، فعالیت، کامپوننت و استقرار<br>استخراج‌شده از کد پیاده‌سازی فاز قبل",
    "rows": [
        ("دانشجو", "پیام دیوسالار"),
        ("شماره دانشجویی", "۴۰۲۱۳۰۱۲"),
        ("پروژه", "online-shop — برنامه کنسولی Java 17 / Maven"),
        ("ابزار نمودار", "PlantUML (خروجی SVG برداری)"),
    ],
    "stats": [("۱۶", "Class"), ("۴", "Object"), ("۱۲", "Activity"), ("۲", "Component"), ("۲", "Deployment")],
    "foot": "کد منبع نمودارها: docs/diagrams/src — راستی‌آزمایی با کد: docs/tools/verify_diagrams.py",
}

LANDSCAPE_MIN_RATIO = 1.12   # width / height
TALL_MIN_RATIO = 1.45        # height / width


# ----------------------------------------------------------------------------
def find_browser() -> str:
    env = os.environ.get("BROWSER")
    if env and Path(env).exists():
        return env
    candidates = [
        r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
        r"C:\Program Files\Microsoft\Edge\Application\msedge.exe",
        r"C:\Program Files\Google\Chrome\Application\chrome.exe",
        r"C:\Program Files (x86)\Google\Chrome\Application\chrome.exe",
        "/usr/bin/google-chrome", "/usr/bin/chromium", "/usr/bin/chromium-browser",
        "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
        "/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge",
    ]
    for c in candidates:
        if Path(c).exists():
            return c
    for name in ("msedge", "google-chrome", "chromium", "chrome"):
        p = shutil.which(name)
        if p:
            return p
    sys.exit("No Chromium-based browser found. Set the BROWSER environment variable.")


def svg_size(name: str) -> tuple[float, float]:
    svg = IMG_DIR / name
    head = svg.read_text(encoding="utf-8", errors="ignore")[:1500]
    m = re.search(r'width="(\d+(?:\.\d+)?)px"\s+height="(\d+(?:\.\d+)?)px"', head) or re.search(
        r'viewBox="0 0 (\d+(?:\.\d+)?) (\d+(?:\.\d+)?)"', head
    )
    if not m:
        return (1000.0, 700.0)
    return float(m.group(1)), float(m.group(2))


def to_persian_digits(s: str) -> str:
    return s.translate(str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹"))


# ----------------------------------------------------------------------------
def md_to_html_body() -> tuple[str, list[tuple[int, str, str]]]:
    """Return (body_html, headings[(level, id, text)])."""
    text = SRC_MD.read_text(encoding="utf-8")
    # drop the title block (replaced by a designed cover): everything before the first "## "
    first_h2 = text.index("\n## ")
    text = text[first_h2 + 1 :]

    md = markdown.Markdown(extensions=["tables", "fenced_code", "sane_lists", "toc"],
                           extension_configs={"toc": {"permalink": False, "toc_depth": "2-3"}})
    body = md.convert(text)

    headings: list[tuple[int, str, str]] = []
    for m in re.finditer(r'<h([23]) id="([^"]+)">(.*?)</h\1>', body, flags=re.S):
        plain = re.sub(r"<[^>]+>", "", m.group(3))
        headings.append((int(m.group(1)), m.group(2), html.unescape(plain)))

    # invisible markers so that page numbers can be found in the PDF text layer
    def add_marker(m: re.Match) -> str:
        return f'<h{m.group(1)} id="{m.group(2)}">{m.group(3)}<span class="marker">§{m.group(2)}§</span></h{m.group(1)}>'

    body = re.sub(r'<h([23]) id="([^"]+)">(.*?)</h\1>', add_marker, body, flags=re.S)

    # keep diagram identifiers such as "CD-12" on one line (text nodes only, never attributes)
    def nowrap_ids(chunk: str) -> str:
        if chunk.startswith("<"):
            return chunk
        return re.sub(r"\b((?:CD|OD|AD|CO|DD)-\d+)\b", r'<span class="nw">\1</span>', chunk)

    body = "".join(nowrap_ids(c) for c in re.split(r"(<[^>]+>)", body))

    # diagrams: <p><img alt=".." src=".." /></p>  ->  <figure>, grouped with their h3
    def figure_html(m: re.Match) -> tuple[str, str]:
        alt, src = m.group(1), m.group(2)
        w, h = svg_size(Path(src).name)
        if w / h >= LANDSCAPE_MIN_RATIO:
            kind = "land"
        elif h / w >= TALL_MIN_RATIO:
            kind = "tall"
        else:
            kind = "norm"
        fig = (
            f'<figure class="diagram"><img alt="{alt}" src="{src}"><figcaption>{html.escape(alt)} — '
            f'{Path(src).name} ({int(w)}×{int(h)} px, vector)</figcaption></figure>'
        )
        return kind, fig

    def wrap(m: re.Match) -> str:
        h3 = m.group(1)
        kind, fig = figure_html(re.match(r'.*?alt="([^"]*)"\s+src="([^"]*)"', m.group(2), flags=re.S))
        return f'<section class="fig {kind}">{h3}{fig}</section>'

    body = re.sub(r"(<h3 id=[^>]*>(?:(?!</h3>).)*</h3>)\s*(<p><img [^>]*/?></p>)", wrap, body, flags=re.S)

    # move a chapter heading (+ intro paragraphs) into the following landscape/tall page,
    # so that the chapter title is never stranded alone on a page
    body = re.sub(
        r'(<h2 id=[^>]*>(?:(?!</h2>).)*</h2>(?:\s*<p>(?:(?!</p>|<img).)*</p>)*)\s*'
        r'(<section class="fig (?:land|tall)">)',
        lambda m: m.group(2).replace('">', ' withh2">') + m.group(1),
        body,
        flags=re.S,
    )
    return body, headings


def build_cover() -> str:
    rows = "".join(f"<tr><td>{a}</td><td>{b}</td></tr>" for a, b in COVER["rows"])
    stats = "".join(f'<div class="stat"><b>{n}</b><span>{label}</span></div>' for n, label in COVER["stats"])
    return f"""
<div class="cover">
  <div class="band">
    <div class="kicker">{COVER['kicker']}</div>
    <h1>{COVER['title']}</h1>
    <div class="sub">{COVER['subtitle']}</div>
  </div>
  <div class="meta"><table>{rows}</table></div>
  <div class="stats">{stats}</div>
  <div class="foot">{COVER['foot']}</div>
</div>"""


def build_toc(headings: list[tuple[int, str, str]], pages: dict[str, int]) -> str:
    items = []
    for level, hid, title in headings:
        pg = pages.get(hid)
        pg_txt = str(pg) if pg else "&nbsp;"
        items.append(
            f'<li class="l{level}"><a href="#{hid}">{html.escape(title)}</a><span class="dots"></span>'
            f'<span class="pg">{pg_txt}</span></li>'
        )
    return '<div class="toc"><h2>فهرست مطالب</h2><ol>' + "".join(items) + "</ol></div>"


def build_html(pages: dict[str, int]) -> Path:
    body, headings = md_to_html_body()
    css = (TOOLS / "style.css").read_text(encoding="utf-8")
    base = DOCS.as_uri().rstrip("/") + "/"
    doc = f"""<!doctype html>
<html lang="fa" dir="rtl"><head><meta charset="utf-8">
<base href="{base}">
<title>گزارش مدل‌سازی معماری سیستم — فروشگاه آنلاین</title>
<style>{css}</style></head>
<body>
{build_cover()}
{build_toc(headings, pages)}
{body}
</body></html>"""
    out = CACHE / "report.html"
    out.write_text(doc, encoding="utf-8")
    return out


def print_pdf(html_path: Path, pdf_path: Path) -> None:
    node = shutil.which("node")
    if not node:
        sys.exit("Node.js is required (puppeteer-core).")
    if not (TOOLS / "node_modules" / "puppeteer-core").exists():
        subprocess.run([shutil.which("npm") or "npm", "install", "--no-audit", "--no-fund"], cwd=TOOLS, check=True,
                       shell=(os.name == "nt"))
    env = dict(os.environ, BROWSER=find_browser())
    subprocess.run([node, str(TOOLS / "print_pdf.js"), str(html_path), str(pdf_path)], cwd=TOOLS, check=True, env=env)


def measure_pages(pdf_path: Path, headings: list[tuple[int, str, str]]) -> dict[str, int]:
    try:
        from pypdf import PdfReader
    except ImportError:
        print("pypdf not installed: TOC will have no page numbers")
        return {}
    reader = PdfReader(str(pdf_path))
    found: dict[str, int] = {}
    for i, page in enumerate(reader.pages, start=1):
        txt = page.extract_text() or ""
        for _lvl, hid, _t in headings:
            if hid not in found and f"§{hid}§" in txt:
                found[hid] = i
    missing = [h for _l, h, _t in headings if h not in found]
    if missing:
        print("warning: no page found for", missing[:5], "...")
    return found


def main() -> None:
    _body, headings = md_to_html_body()
    tmp_pdf = CACHE / "pass1.pdf"
    print("pass 1: layout")
    print_pdf(build_html({}), tmp_pdf)
    pages = measure_pages(tmp_pdf, headings)
    print(f"measured {len(pages)} / {len(headings)} headings")
    print("pass 2: final PDF")
    print_pdf(build_html(pages), OUT_PDF)
    # the TOC has the same height in both passes, so the numbers stay valid
    pages2 = measure_pages(OUT_PDF, headings)
    if pages2 != pages:
        print("page numbers shifted; running a third pass")
        print_pdf(build_html(pages2), OUT_PDF)
    print("written", OUT_PDF)


if __name__ == "__main__":
    main()
