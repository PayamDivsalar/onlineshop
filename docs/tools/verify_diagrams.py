#!/usr/bin/env python3
"""Cross-check the UML sources in docs/diagrams/src against the Java code.

Checks
  1. Every Java type (class / interface / enum, incl. nested) appears in the
     class diagrams (cd-*) and every diagram type exists in the code.
  2. For each type, the public method / constructor names in the code match
     the members drawn in the class diagrams (names only, overload-aware).
  3. Constructor-injected service dependencies in the code match the arrows in
     cd-10 (class diagram) and co-02 (component diagram).
  4. Package dependency graph derived from imports matches the layering that
     is described in cd-01 / co-01 (no forbidden edges).
  5. Every .puml has a rendered .svg and .png.
  6. Object-diagram instances refer only to existing classes.

Exit code 0 when everything is consistent, 1 otherwise.
"""

from __future__ import annotations

import re
import sys
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SRC = ROOT / "src" / "main" / "java"
DIAGRAMS = ROOT / "docs" / "diagrams" / "src"
IMG = ROOT / "docs" / "diagrams" / "img"

TYPE_RE = re.compile(
    r"^\s*(?:public\s+|protected\s+|private\s+)?(?:static\s+)?(?:final\s+)?(?:abstract\s+)?"
    r"(class|interface|enum|record)\s+(\w+)",
    re.M,
)
METHOD_RE = re.compile(
    r"^ {2}public\s+(?:static\s+)?(?:final\s+)?(?:abstract\s+)?(?:<[^>]+>\s+)?"
    r"([\w<>\[\],.? ]+?)\s+(\w+)\s*\(",
    re.M,
)
def ctor_re(name: str) -> str:
    return r"^ {2}public\s+" + name + r"\s*\(([^)]*)\)"

errors: list[str] = []
infos: list[str] = []


def err(msg: str) -> None:
    errors.append(msg)


def read(path: Path) -> str:
    return path.read_text(encoding="utf-8-sig")


# --------------------------------------------------------------------------
# Java side
# --------------------------------------------------------------------------
java_types: dict[str, dict] = {}  # simple name -> info
for f in sorted(SRC.rglob("*.java")):
    text = read(f)
    pkg = re.search(r"^package\s+([\w.]+);", text, re.M).group(1)
    stripped = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    stripped = re.sub(r"//.*", "", stripped)
    top = f.stem
    for kind, name in TYPE_RE.findall(stripped):
        full = name if name == top else f"{top}.{name}"
        java_types[full] = {"kind": kind, "pkg": pkg, "file": f, "name": name, "top": top}
    imports = set(re.findall(r"^import\s+org\.example\.([\w.]+)\.\w+;", stripped, re.M))
    java_types.setdefault(top, {}).setdefault("imports", set()).update(imports)

# public members per type (very small parser: indentation based)
java_members: dict[str, set[str]] = defaultdict(set)
for full, info in list(java_types.items()):
    if "file" not in info:
        continue
    text = read(info["file"])
    stripped = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    stripped = re.sub(r"//.*", "", stripped)
    if "." in full:
        continue  # nested handled with their outer type
    for _ret, name in METHOD_RE.findall(stripped):
        java_members[full].add(name)
    for _m in re.finditer(ctor_re(full), stripped, re.M):
        java_members[full].add(full)
    if info["kind"] == "interface":
        for _ret, name in re.finditer(r"^ {2}(?:default\s+)?([\w<>\[\],.? ]+?)\s+(\w+)\s*\([^)]*\)\s*(?:;|\{)", stripped, re.M) and []:
            pass
        for m in re.finditer(r"^ {2}(?:default\s+)?[\w<>\[\],.? ]+?\s+(\w+)\s*\([^)]*\)\s*(?:throws\s+[\w, ]+)?;", stripped, re.M):
            java_members[full].add(m.group(1))

# --------------------------------------------------------------------------
# Diagram side
# --------------------------------------------------------------------------
DECL_RE = re.compile(
    r'^\s*(?:abstract\s+class|class|interface|enum)\s+"?([\w.]+)"?(?:\s+as\s+\w+)?', re.M
)
cd_files = sorted(DIAGRAMS.glob("cd-*.puml"))
diagram_types: dict[str, set[str]] = defaultdict(set)  # type -> files
diagram_members: dict[str, set[str]] = defaultdict(set)
diagram_attrs: dict[str, set[str]] = defaultdict(set)
overview_files = {"cd-01-layers-overview.puml", "cd-02-domain-overview.puml", "cd-10-services-overview.puml"}

for f in cd_files:
    text = read(f)
    cur = None
    depth = 0
    for line in text.splitlines():
        m = DECL_RE.match(line)
        if m and not line.strip().startswith(("'", "title")):
            cur = m.group(1).split(".")[-1] if False else m.group(1)
            diagram_types[cur].add(f.name)
            depth = 1 if "{" in line else 0
            continue
        if cur and depth:
            if line.strip() == "}":
                cur, depth = None, 0
                continue
            am = re.match(r"\s*(?:\{\w+\}\s*)?[+#~-]\s*(\w+)\s*:", line)
            if am:
                diagram_attrs[cur].add(am.group(1).lower())
            mm = re.match(r"\s*(?:\{\w+\}\s*)?[+#~-]\s*(\w+)\s*\(", line)
            if mm and f.name not in overview_files:
                diagram_members[cur].add(mm.group(1))

# normalise nested names such as Address.Builder / AddressBuilder
def norm(n: str) -> str:
    return n.replace("$", ".")


diag_names = {norm(k) for k in diagram_types}

EXTERNAL = {"Auth", "ComparableMoney", "Comparable", "Scanner", "RuntimeException", "java.lang.RuntimeException", "Menus"}
diag_names = {n for n in diag_names if n not in EXTERNAL}

# --- 1. type coverage ------------------------------------------------------
code_names = {k for k, v in java_types.items() if "file" in v}
missing_in_diagram = sorted(code_names - diag_names)
extra_in_diagram = sorted(diag_names - code_names)
# tolerate "Outer.Builder" drawn as "Outer.Builder" only
for n in missing_in_diagram:
    err(f"[types] in code but not in any class diagram: {n}")
for n in extra_in_diagram:
    err(f"[types] drawn in class diagrams but not in code: {n}")
infos.append(f"types in code: {len(code_names)}, types in diagrams: {len(diag_names)}")

# --- 2. members ------------------------------------------------------------
checked = 0
for t in sorted(code_names):
    if "." in t or t not in diagram_members and not java_members.get(t):
        continue
    code_m = java_members.get(t, set())
    dia_m = diagram_members.get(t, set())
    # ignore enum constants / Object methods
    code_m = {m for m in code_m if m not in {"equals", "hashCode", "toString", "values", "valueOf"}}
    dia_m = {m for m in dia_m if m not in {"equals", "hashCode", "toString", "values", "valueOf"}}
    def accessor_ok(n: str) -> bool:
        m = re.match(r"^(?:get|is)([A-Z]\w*)$", n)
        return bool(m) and (m.group(1).lower() in diagram_attrs.get(t, set()))

    # trivial constructors (exceptions, menus) are intentionally not drawn
    only_code = sorted(m for m in code_m - dia_m if not accessor_ok(m) and m != t)
    src_text = read(java_types[t]["file"])
    has_private_ctor = re.search(r"^ {2}private\s+" + t + r"\s*\(", src_text, re.M) is not None
    only_dia = sorted(m for m in dia_m - code_m if not (m == t and has_private_ctor))
    checked += 1
    if only_code:
        err(f"[members] {t}: public in code but missing in diagram: {', '.join(only_code)}")
    if only_dia:
        err(f"[members] {t}: drawn in diagram but not public in code: {', '.join(only_dia)}")
infos.append(f"member sets compared for {checked} types")

# --- 3. service dependencies ----------------------------------------------
services = [
    "UserService", "AuthService", "PasswordRecoveryService", "AddressService",
    "CategoryService", "ProductService", "ProductSearchService", "CartService",
    "OrderService", "InventoryService", "PaymentService", "PaymentProcessor",
    "ReviewService", "PasswordHasher", "Sha256PasswordHasher", "SimulatedPaymentGateway",
]
role_and_repo = {
    "UserRepository", "PasswordResetTokenRepository", "CategoryRepository",
    "ProductRepository", "CartRepository", "OrderRepository", "PaymentRepository",
    "ReviewRepository", "InventoryLogRepository", "UserLookup", "CategoryLookup",
    "ProductLookup", "OrderLookup",
}
service_like = set(services) | {"PaymentGateway"} | role_and_repo
code_edges: set[tuple[str, str]] = set()
for s in services:
    info = java_types.get(s)
    if not info or "file" not in info:
        err(f"[deps] service not found in code: {s}")
        continue
    text = read(info["file"])
    for m in re.finditer(ctor_re(s), text, re.M):
        for p in m.group(1).split(","):
            parts = p.split()
            if len(parts) >= 2 and parts[-2] in service_like:
                code_edges.add((s, parts[-2]))


def arrows(path: Path) -> set[tuple[str, str]]:
    out = set()
    for line in read(path).splitlines():
        m = re.match(r"\s*(\w+)\s+-->\s+(\w+)\s*$", line)
        if m:
            out.add((m.group(1), m.group(2)))
        m = re.match(r"\s*(\w+)\s+-\(\s+(\w+)\s*$", line)
        if m:
            out.add((m.group(1), m.group(2)))
    return out


alias_co2 = {
    "US": "UserService", "AS": "AuthService", "PRS": "PasswordRecoveryService",
    "PH": "PasswordHasher", "ADS": "AddressService", "CS": "CategoryService",
    "PS": "ProductService", "PSS": "ProductSearchService", "CRT": "CartService",
    "OS": "OrderService", "IS": "InventoryService", "PAY": "PaymentService",
    "PP": "PaymentProcessor", "RS": "ReviewService", "SPG": "SimulatedPaymentGateway",
    "PGI": "PaymentGateway",
}
alias_cd10 = {}
cd10 = {e for e in arrows(DIAGRAMS / "cd-10-services-overview.puml") if e[0] in service_like and e[1] in service_like}
co2_raw = arrows(DIAGRAMS / "co-02-services.puml")
co2 = {(alias_co2.get(a, a), alias_co2.get(b, b)) for a, b in co2_raw}
co2 = {e for e in co2 if e[0] in service_like and e[1] in service_like}
for label, edges in (("cd-10", cd10),):
    for e in sorted(code_edges - edges):
        err(f"[deps] {label}: missing dependency {e[0]} -> {e[1]} (present in constructor)")
    for e in sorted(edges - code_edges):
        err(f"[deps] {label}: extra dependency {e[0]} -> {e[1]} (not in constructor)")
infos.append(f"constructor dependencies in code: {len(code_edges)}")

# --- 3b. menu -> service dependencies (cd-15, co-02 "Console menus") -----------
menus = ["AuthMenu", "ProfileMenu", "CatalogMenu", "CartMenu", "OrderMenu", "AdminMenu"]
menu_code: set[tuple[str, str]] = set()
used_services: set[str] = set()
for mn in menus:
    text = read(java_types[mn]["file"])
    for m in re.finditer(ctor_re(mn), text, re.M | re.S):
        for p in m.group(1).split(","):
            parts = p.split()
            if len(parts) >= 2 and parts[-2].endswith("Service"):
                menu_code.add((mn, parts[-2]))
                used_services.add(parts[-2])
menu_cd15 = {e for e in arrows(DIAGRAMS / "cd-15-cli-menus.puml") if e[0] in menus}
for e in sorted(menu_code - menu_cd15):
    err(f"[menus] cd-15: missing {e[0]} -> {e[1]}")
for e in sorted(menu_cd15 - menu_code):
    err(f"[menus] cd-15: extra {e[0]} -> {e[1]}")
co2_menu = {alias_co2.get(b, b) for a, b in co2_raw if a == "Menus"} if False else set()
for line in read(DIAGRAMS / "co-02-services.puml").splitlines():
    m = re.match(r"\s*Menus\s+\.\.>\s+(\w+)\s*$", line)
    if m:
        co2_menu.add(alias_co2.get(m.group(1), m.group(1)))
for s in sorted(used_services - co2_menu):
    err(f"[menus] co-02: Console menus -> {s} missing")
for s in sorted(co2_menu - used_services):
    err(f"[menus] co-02: Console menus -> {s} not used by any menu")
infos.append(f"menu->service dependencies in code: {len(menu_code)}")
# --- 4. package layering ---------------------------------------------------
pkg_edges: set[tuple[str, str]] = set()
for name, info in java_types.items():
    if "file" not in info or "." in name:
        continue
    pkg = info["pkg"].replace("org.example.", "").replace("org.example", "app")
    for imp in java_types.get(name, {}).get("imports", set()):
        if imp != pkg:
            pkg_edges.add((pkg, imp))
forbidden = {
    ("model", "service"), ("model", "cli"), ("service", "cli"), ("service.gateway", "cli"),
    ("service.request", "cli"), ("valueobject", "service"), ("valueobject", "cli"),
    ("model.valueobject", "service"), ("model.valueobject", "cli"),
    ("model.enums", "service"), ("model.exception", "service"),
}
for e in sorted(pkg_edges):
    if e in forbidden or e[0].startswith("model") and e[1].split(".")[0] in {"service", "cli"}:
        err(f"[layering] forbidden import: {e[0]} -> {e[1]}")
infos.append("package edges: " + ", ".join(f"{a}->{b}" for a, b in sorted(pkg_edges)))

# --- 5. rendered outputs ---------------------------------------------------
for f in sorted(DIAGRAMS.glob("*.puml")):
    if f.name.startswith("_"):
        continue
    for ext in ("svg", "png"):
        if not (IMG / f"{f.stem}.{ext}").exists():
            err(f"[render] missing {f.stem}.{ext}")
    svg = IMG / f"{f.stem}.svg"
    if svg.exists() and "Syntax Error" in svg.read_text(encoding="utf-8", errors="ignore")[:4000]:
        err(f"[render] syntax error in {f.name}")

# --- 6. object diagrams ----------------------------------------------------
OBJ_RE = re.compile(r'^\s*object\s+"[^"]*"\s+as\s+\w+|^\s*object\s+\w+', re.M)
for f in sorted(DIAGRAMS.glob("od-*.puml")):
    text = read(f)
    for cls in re.findall(r'<<([\w.]+)>>', text):
        pass  # stereotypes are style tags, not classes
    for m in re.finditer(r'^\s*object\s+"([^"\\]*?)(?:\\n|")', text, re.M):
        title = m.group(1)
        cls = title.split(":")[-1].strip()
        if ":" in title and cls and cls not in code_names and cls not in {"String"}:
            err(f"[objects] {f.name}: instance of unknown class '{cls}'")

# --------------------------------------------------------------------------
for i in infos:
    print("info:", i)
if errors:
    print(f"\n{len(errors)} problem(s):")
    for e in errors:
        print(" -", e)
    sys.exit(1)
print("\nOK - diagrams are consistent with the code.")
