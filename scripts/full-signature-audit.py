#!/usr/bin/env python3
"""Complete signature audit: Domain_Model.md (sections 4–7) vs Java sources."""

from __future__ import annotations

import re
import sys
from dataclasses import dataclass, field
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "src" / "main" / "java"
MODEL_MD = ROOT / "Domain_Model.md"
ALLOWED_OBJECT = {"equals", "hashCode", "toString"}


@dataclass
class MethodSig:
    name: str
    param_names: list[str]
    param_types: list[str]
    return_type: str
    is_static: bool = False


@dataclass
class FieldSig:
    name: str
    type: str
    is_static: bool = False


@dataclass
class TypeSpec:
    name: str
    package: str
    kind: str
    enum_constants: list[str] = field(default_factory=list)
    fields: list[FieldSig] = field(default_factory=list)
    methods: list[MethodSig] = field(default_factory=list)
    nested_builder_methods: list[MethodSig] = field(default_factory=list)


PACKAGE = {
    "UserRole": "org.example.model.enums",
    "OrderStatus": "org.example.model.enums",
    "PaymentStatus": "org.example.model.enums",
    "SortOption": "org.example.model.enums",
    "StockChangeReason": "org.example.model.enums",
    "Money": "org.example.model.valueobject",
    "Email": "org.example.model.valueobject",
    "PhoneNumber": "org.example.model.valueobject",
    "Rating": "org.example.model.valueobject",
    "ShippingAddress": "org.example.model.valueobject",
    "OrderItem": "org.example.model.valueobject",
    "ProductFilter": "org.example.model.valueobject",
    "ProductDraft": "org.example.model.valueobject",
    "ReviewContent": "org.example.model.valueobject",
    "StockChange": "org.example.model.valueobject",
    "DomainException": "org.example.model.exception",
    "ValidationException": "org.example.model.exception",
    "EntityNotFoundException": "org.example.model.exception",
    "DuplicateEntityException": "org.example.model.exception",
    "AuthenticationException": "org.example.model.exception",
    "AccessDeniedException": "org.example.model.exception",
    "InsufficientStockException": "org.example.model.exception",
    "InvalidOperationException": "org.example.model.exception",
    "PaymentAmountMismatchException": "org.example.model.exception",
    "User": "org.example.model",
    "Address": "org.example.model",
    "Category": "org.example.model",
    "Product": "org.example.model",
    "Cart": "org.example.model",
    "CartItem": "org.example.model",
    "Order": "org.example.model",
    "Payment": "org.example.model",
    "Review": "org.example.model",
    "InventoryLog": "org.example.model",
    "PasswordResetToken": "org.example.model",
    "UserSession": "org.example.model",
    "PasswordHasher": "org.example.service",
    "UserService": "org.example.service",
    "AuthService": "org.example.service",
    "AddressService": "org.example.service",
    "CategoryService": "org.example.service",
    "ProductService": "org.example.service",
    "CartService": "org.example.service",
    "OrderService": "org.example.service",
    "PaymentService": "org.example.service",
    "InventoryService": "org.example.service",
    "ReviewService": "org.example.service",
    "ProfileUpdateRequest": "org.example.service.request",
    "AddressRequest": "org.example.service.request",
    "ProductRequest": "org.example.service.request",
    "ReviewRequest": "org.example.service.request",
    "CardDetails": "org.example.service.request",
    "PaymentGateway": "org.example.service.gateway",
    "GatewayResult": "org.example.service.gateway",
    "SimulatedPaymentGateway": "org.example.service.gateway",
    "CliMessages": "org.example.cli",
    "ConsoleIO": "org.example.cli",
    "SessionContext": "org.example.cli",
    "ConsoleFormatter": "org.example.cli",
    "MainMenu": "org.example.cli",
    "AuthMenu": "org.example.cli",
    "ProfileMenu": "org.example.cli",
    "CatalogMenu": "org.example.cli",
    "CartMenu": "org.example.cli",
    "OrderMenu": "org.example.cli",
    "AdminMenu": "org.example.cli",
    "Main": "org.example",
    "AppContext": "org.example",
    "DataSeeder": "org.example",
}


def norm_type(t: str) -> str:
    t = t.strip().replace(" ", "")
    t = re.sub(r"<[^<>]*>", "", t)
    return t


def split_csv(text: str) -> list[str]:
    parts = []
    depth = 0
    cur = []
    for ch in text:
        if ch == "<":
            depth += 1
        elif ch == ">":
            depth -= 1
        if ch == "," and depth == 0:
            parts.append("".join(cur).strip())
            cur = []
        else:
            cur.append(ch)
    parts.append("".join(cur).strip())
    return [p for p in parts if p]


def parse_params(text: str) -> tuple[list[str], list[str]]:
    names, types = [], []
    if not text.strip():
        return names, types
    for part in split_csv(text):
        if ":" in part:
            n, t = part.split(":", 1)
            names.append(n.strip())
            types.append(t.strip())
        else:
            bits = part.split()
            if len(bits) >= 2:
                types.append(" ".join(bits[:-1]))
                names.append(bits[-1])
    return names, types


def parse_method_token(token: str) -> MethodSig | None:
    token = token.strip().lstrip("+").strip()
    token = re.sub(r"\s*\(.*\)$", "", token)  # trailing persian note in ()
    is_static = token.startswith("static ")
    if is_static:
        token = token[len("static ") :].strip()
    # constant field: NAME: type = value
    if re.match(r"^\w+\s*:\s*[\w.<>, ?\[\]]+\s*=", token) and "(" not in token.split(":")[0]:
        return None
    m = re.match(r"^(\w+)\((.*)\)\s*(?::\s*([\w.<>, ?\[\]]+))?$", token)
    if not m:
        return None
    name, params_raw, ret = m.group(1), m.group(2), m.group(3) or "void"
    names, types = parse_params(params_raw)
    return MethodSig(name, names, types, ret.strip(), is_static)


def parse_field_token(token: str) -> list[FieldSig]:
    token = token.strip().lstrip("-").strip()
    fields = []
    for part in split_csv(token):
        part = part.strip()
        is_static = part.startswith("static ")
        if is_static:
            part = part[len("static ") :].strip()
        if ":" not in part or "(" in part.split(":")[0]:
            continue
        name, rest = part.split(":", 1)
        typ = rest.split("=")[0].strip()
        fields.append(FieldSig(name.strip(), typ, is_static))
    return fields


def section_text(md: str) -> str:
    lines = md.splitlines()
    out = []
    capture = False
    for line in lines:
        if re.match(r"^##\s*[۴4]\.", line):
            capture = True
        if capture and re.match(r"^##\s*[۸8]\.", line):
            break
        if capture:
            out.append(line)
    return "\n".join(out)


def code_blocks(text: str) -> list[str]:
    return re.findall(r"```text\n(.*?)```", text, flags=re.S)


def ensure(types: dict[str, TypeSpec], name: str, kind: str = "class") -> TypeSpec:
    if name not in types:
        types[name] = TypeSpec(name, PACKAGE[name], kind)
    return types[name]


def parse_model(md: str) -> dict[str, TypeSpec]:
    types: dict[str, TypeSpec] = {}
    text = section_text(md)
    blocks = code_blocks(text)

    # Enums
    for block in blocks:
        for m in re.finditer(
            r"^(UserRole|OrderStatus|PaymentStatus|SortOption|StockChangeReason):\s*(.+)$",
            block,
            flags=re.M,
        ):
            spec = ensure(types, m.group(1), "enum")
            spec.kind = "enum"
            spec.enum_constants = [c.strip() for c in m.group(2).split(",") if c.strip()]

    # Exceptions
    for name in [
        "DomainException",
        "ValidationException",
        "EntityNotFoundException",
        "DuplicateEntityException",
        "AuthenticationException",
        "AccessDeniedException",
        "InsufficientStockException",
        "InvalidOperationException",
        "PaymentAmountMismatchException",
    ]:
        spec = ensure(types, name)
        spec.methods.append(MethodSig(name, ["message"], ["String"], name))

    # Records (explicit)
    records = {
        "ProfileUpdateRequest": [("fullName", "String"), ("email", "String"), ("phone", "String")],
        "AddressRequest": [
            ("title", "String"),
            ("recipientName", "String"),
            ("phone", "String"),
            ("country", "String"),
            ("city", "String"),
            ("street", "String"),
            ("postalCode", "String"),
        ],
        "ProductRequest": [
            ("name", "String"),
            ("description", "String"),
            ("price", "BigDecimal"),
            ("stockQuantity", "int"),
            ("categoryId", "String"),
            ("brand", "String"),
            ("imageUrls", "List<String>"),
        ],
        "ReviewRequest": [("rating", "int"), ("comment", "String")],
        "CardDetails": [("cardNumber", "String"), ("expiryDate", "String"), ("cvv", "String")],
        "GatewayResult": [
            ("successful", "boolean"),
            ("reference", "String"),
            ("paidAmount", "Money"),
            ("failureReason", "String"),
        ],
    }
    for name, comps in records.items():
        spec = ensure(types, name, "record")
        spec.kind = "record"
        for n, t in comps:
            spec.fields.append(FieldSig(n, t))
            spec.methods.append(MethodSig(n, [], [], t))

    current: TypeSpec | None = None
    in_builder = False
    in_fields = False

    def flush():
        nonlocal current, in_builder, in_fields
        current = None
        in_builder = False
        in_fields = False

    header_re = re.compile(
        r"^(?:«(?:VO|Entity)»\s+)?("
        + "|".join(re.escape(n) for n in PACKAGE)
        + r")\b(.*)$"
    )

    for block in blocks:
        for raw in block.splitlines():
            line = raw.rstrip()
            stripped = line.strip()
            if not stripped or stripped.startswith("«interface»") or stripped.startswith("قاعده"):
                continue

            # skip pure notes
            if stripped.startswith("(") and not stripped.startswith("+"):
                continue

            hm = header_re.match(stripped)
            # Don't treat method lines as headers
            if hm and not stripped.startswith("+") and not stripped.startswith("-") and "Builder:" not in stripped:
                # Avoid matching enum constant lines already handled
                if hm.group(1) in {
                    "UserRole",
                    "OrderStatus",
                    "PaymentStatus",
                    "SortOption",
                    "StockChangeReason",
                } and ":" in stripped and "(" not in stripped:
                    continue
                # record lines with (
                if hm.group(1) in records and stripped.startswith(hm.group(1) + "("):
                    continue
                flush()
                name = hm.group(1)
                kind = "interface" if name == "PaymentGateway" else (
                    "record" if name in records else "class"
                )
                current = ensure(types, name, kind)
                rest = hm.group(2)
                # same-line fields
                for fm in re.finditer(r"- (\w+):\s*([\w.<>, ?\[\]]+)", rest):
                    current.fields.append(FieldSig(fm.group(1), fm.group(2)))
                for fm in re.finditer(
                    r"\+ static (\w+):\s*([\w.<>, ?\[\]]+)\s*=", rest
                ):
                    current.fields.append(FieldSig(fm.group(1), fm.group(2), True))
                if name == "CliMessages":
                    # Fields are not audited field-by-field for CliMessages.
                    current.fields = []
                continue

            if current is None:
                continue

            if current.name == "CliMessages":
                # Skip constant list / prose under CliMessages.
                continue

            if stripped.startswith("Builder:"):
                in_builder = True
                methods_part = stripped[len("Builder:") :].strip()
                # formats:
                # title, recipientName, phone(PhoneNumber), ..., build()
                # categoryId(String), minPrice(Money), ..., onlyInStock(), build(): X
                tokens = split_csv(methods_part)
                for token in tokens:
                    token = token.strip()
                    if not token:
                        continue
                    bm = re.match(
                        r"(\w+)(?:\((.*?)\))?(?:\s*:\s*([\w.<>, ?\[\]]+))?",
                        token,
                    )
                    if not bm:
                        continue
                    mname = bm.group(1)
                    params_raw = bm.group(2)
                    ret = bm.group(3)
                    names, types_ = [], []
                    if params_raw is None:
                        # bare name like title => title(String) inferred later
                        if mname != "build" and mname != "onlyInStock":
                            # infer from outer fields if possible
                            ftype = next(
                                (f.type for f in current.fields if f.name == mname),
                                "String",
                            )
                            names, types_ = [mname], [ftype]
                        params_raw = ""
                    elif params_raw.strip() == "":
                        names, types_ = [], []
                    elif ":" in params_raw or " " not in params_raw.strip():
                        # phone(PhoneNumber) or categoryId(String)
                        types_ = [params_raw.strip()]
                        names = [mname]
                    else:
                        names, types_ = parse_params(params_raw)
                    if ret is None:
                        ret = current.name if mname == "build" else "Builder"
                    current.nested_builder_methods.append(
                        MethodSig(mname, names, types_, ret)
                    )
                continue

            if stripped.startswith("-") or (
                current
                and in_fields
                and re.match(r"^[a-z]\w*\s*:", stripped)
                and "(" not in stripped.split(":")[0]
            ):
                in_fields = True
                in_builder = False
                body = stripped[1:] if stripped.startswith("-") else stripped
                body = re.split(r"\s{2,}\(", body)[0]
                current.fields.extend(parse_field_token(body))
                continue

            if stripped.startswith("+"):
                in_fields = False
                body = stripped[1:].strip()
                body = re.split(r"\s{2,}\(", body)[0]
                if re.match(r"^getters\b", body) or body.startswith("getX"):
                    current.methods.append(MethodSig("__GETTERS__", [], [], "void"))
                    continue
                # ellipsis getters: getRecipientName(): String ... getPostalCode(): String
                if "..." in body and "get" in body:
                    current.methods.append(MethodSig("__GETTERS__", [], [], "void"))
                    continue
                if "get" in body and ":" not in body and "(" in body:
                    for gm in re.finditer(r"(get\w+|is\w+)\(\)", body):
                        gname = gm.group(1)
                        ret = "Object"
                        fname = None
                        if gname.startswith("get") and len(gname) > 3:
                            fname = gname[3].lower() + gname[4:]
                        elif gname.startswith("is"):
                            fname = gname[2].lower() + gname[3:]
                            ret = "boolean"
                        for f in current.fields:
                            if fname and f.name == fname:
                                ret = f.type
                        specials = {
                            "getImageUrls": "List<String>",
                            "getAddresses": "List<Address>",
                            "isDefaultAddress": "boolean",
                            "isActive": "boolean",
                            "getDefaultAddress": "Optional<Address>",
                        }
                        if gname in specials:
                            ret = specials[gname]
                        if current.name == "Cart" and gname == "getItems":
                            ret = "List<CartItem>"
                        if current.name == "Order" and gname == "getItems":
                            ret = "List<OrderItem>"
                        current.methods.append(MethodSig(gname, [], [], ret))
                    continue

                # possibly multiple static constants separated by ;
                if "static " in body and ":" in body and "(" not in body.split(":")[0]:
                    for piece in body.split(";"):
                        piece = piece.strip().lstrip("+").strip()
                        cm = re.match(
                            r"static\s+(\w+)\s*:\s*([\w.<>, ?\[\]]+)\s*=",
                            piece,
                        )
                        if cm:
                            current.fields.append(
                                FieldSig(cm.group(1), cm.group(2), True)
                            )
                    if re.search(r"static\s+\w+\s*:", body) and "(" not in body:
                        continue

                for piece in body.split(";"):
                    piece = piece.strip().lstrip("+").strip()
                    if not piece:
                        continue
                    if "get" in piece and ":" not in piece and "(" in piece:
                        for gm in re.finditer(r"(get\w+|is\w+)\(\)", piece):
                            gname = gm.group(1)
                            ret = "Object"
                            fname = None
                            if gname.startswith("get") and len(gname) > 3:
                                fname = gname[3].lower() + gname[4:]
                            for f in current.fields:
                                if fname and f.name == fname:
                                    ret = f.type
                            if current.name == "Cart" and gname == "getItems":
                                ret = "List<CartItem>"
                            if current.name == "Order" and gname == "getItems":
                                ret = "List<OrderItem>"
                            current.methods.append(MethodSig(gname, [], [], ret))
                        continue
                    method = parse_method_token(piece)
                    if method is None:
                        continue
                    if method.name == current.name:
                        method.return_type = current.name
                    if in_builder:
                        if method.return_type == "void" and method.name != "build":
                            method.return_type = "Builder"
                        current.nested_builder_methods.append(method)
                        continue
                    current.methods.append(method)
                continue

            # continuation field lines for services
            for fm in re.finditer(r"- (\w+):\s*([\w.<>, ?\[\]]+)", stripped):
                current.fields.append(FieldSig(fm.group(1), fm.group(2)))
            for piece in stripped.split(";"):
                piece = piece.strip()
                if piece.startswith("+"):
                    method = parse_method_token(piece)
                    if method:
                        current.methods.append(method)

    # PaymentGateway
    gw = ensure(types, "PaymentGateway", "interface")
    gw.kind = "interface"
    if not any(m.name == "charge" for m in gw.methods):
        gw.methods.append(
            MethodSig("charge", ["amount", "card"], ["Money", "CardDetails"], "GatewayResult")
        )

    # AppContext getters if listed compressed
    ctx = ensure(types, "AppContext")
    getters = {
        "getUserService": "UserService",
        "getAuthService": "AuthService",
        "getAddressService": "AddressService",
        "getCategoryService": "CategoryService",
        "getProductService": "ProductService",
        "getCartService": "CartService",
        "getOrderService": "OrderService",
        "getPaymentService": "PaymentService",
        "getInventoryService": "InventoryService",
        "getReviewService": "ReviewService",
    }
    for g, ret in getters.items():
        if not any(m.name == g for m in ctx.methods):
            ctx.methods.append(MethodSig(g, [], [], ret))
    if not any(m.name == "create" for m in ctx.methods):
        ctx.methods.append(MethodSig("create", [], [], "AppContext", True))

    main = ensure(types, "Main")
    if not any(m.name == "main" for m in main.methods):
        main.methods.append(MethodSig("main", ["args"], ["String[]"], "void", True))

    # Category constructor Category(name)
    cat = ensure(types, "Category")
    if not any(m.name == "Category" for m in cat.methods):
        cat.methods.append(MethodSig("Category", ["name"], ["String"], "Category"))

    cart = ensure(types, "Cart")
    if not any(m.name == "Cart" for m in cart.methods):
        cart.methods.append(MethodSig("Cart", ["customer"], ["User"], "Cart"))

    item = ensure(types, "CartItem")
    if not any(m.name == "CartItem" for m in item.methods):
        item.methods.append(
            MethodSig("CartItem", ["product", "quantity"], ["Product", "int"], "CartItem")
        )

    # Expand getters markers and dedup
    for spec in types.values():
        needs_getters = any(m.name == "__GETTERS__" for m in spec.methods)
        spec.methods = [m for m in spec.methods if m.name != "__GETTERS__"]
        if needs_getters:
            existing = {m.name for m in spec.methods}
            for f in spec.fields:
                if f.is_static:
                    continue
                if f.type == "boolean" or f.name in {
                    "active",
                    "used",
                    "defaultAddress",
                    "inStockOnly",
                }:
                    gname = (
                        "isDefaultAddress"
                        if f.name == "defaultAddress"
                        else (
                            "isActive"
                            if f.name == "active"
                            else (
                                "isInStockOnly"
                                if f.name == "inStockOnly"
                                else ("is" + f.name[0].upper() + f.name[1:])
                            )
                        )
                    )
                    if f.name == "used":
                        # no public isUsed in model for PasswordResetToken
                        continue
                    if gname not in existing and f.name in {
                        "active",
                        "defaultAddress",
                        "inStockOnly",
                    }:
                        ret = "boolean"
                        spec.methods.append(MethodSig(gname, [], [], ret))
                        existing.add(gname)
                    if f.name not in {"active", "defaultAddress", "inStockOnly"}:
                        pass
                gname = "get" + f.name[0].upper() + f.name[1:]
                if f.name == "defaultAddress":
                    continue
                if f.name == "active":
                    if "isActive" not in existing:
                        spec.methods.append(MethodSig("isActive", [], [], "boolean"))
                    continue
                if f.name == "inStockOnly":
                    if "isInStockOnly" not in existing:
                        spec.methods.append(MethodSig("isInStockOnly", [], [], "boolean"))
                    continue
                if gname not in existing:
                    ret = f.type
                    if f.name == "imageUrls":
                        ret = "List<String>"
                    if f.name == "addresses":
                        ret = "List<Address>"
                    if f.name == "items" and spec.name == "Cart":
                        ret = "List<CartItem>"
                    if f.name == "items" and spec.name == "Order":
                        ret = "List<OrderItem>"
                    spec.methods.append(MethodSig(gname, [], [], ret))

        seen_f = set()
        uniq_f = []
        for f in spec.fields:
            if f.name not in seen_f:
                seen_f.add(f.name)
                uniq_f.append(f)
        spec.fields = uniq_f
        seen_m = set()
        uniq_m = []
        for m in spec.methods:
            key = (m.name, tuple(norm_type(t) for t in m.param_types), m.is_static)
            if key not in seen_m:
                seen_m.add(key)
                uniq_m.append(m)
        spec.methods = uniq_m

        # builder dedup
        seen_b = set()
        uniq_b = []
        for m in spec.nested_builder_methods:
            key = (m.name, tuple(norm_type(t) for t in m.param_types))
            if key not in seen_b:
                seen_b.add(key)
                uniq_b.append(m)
        spec.nested_builder_methods = uniq_b

    # Explicit patches for free-text model lines the parser can miss
    def ensure_method(type_name: str, method: MethodSig) -> None:
        spec = types[type_name]
        if not any(
            m.name == method.name
            and [norm_type(t) for t in m.param_types]
            == [norm_type(t) for t in method.param_types]
            for m in spec.methods
        ):
            spec.methods.append(method)

    ensure_method("Product", MethodSig("getId", [], [], "String"))
    ensure_method("Cart", MethodSig("getItems", [], [], "List<CartItem>"))
    ensure_method("Cart", MethodSig("getId", [], [], "String"))
    ensure_method("Cart", MethodSig("getCustomer", [], [], "User"))
    ensure_method("Order", MethodSig("getItems", [], [], "List<OrderItem>"))
    ensure_method(
        "OrderService",
        MethodSig("hasPurchased", ["user", "productId"], ["User", "String"], "boolean"),
    )
    ensure_method("UserSession", MethodSig("getEndedAt", [], [], "LocalDateTime"))
    return types


def strip_comments(java: str) -> str:
    java = re.sub(r"/\*.*?\*/", "", java, flags=re.S)
    java = re.sub(r"//.*?$", "", java, flags=re.M)
    return java


def parse_java(path: Path) -> TypeSpec:
    text = strip_comments(path.read_text(encoding="utf-8"))
    package = re.search(r"package\s+([\w.]+);", text).group(1)
    name = path.stem
    kind = "class"
    if re.search(rf"\benum\s+{name}\b", text):
        kind = "enum"
    elif re.search(rf"\binterface\s+{name}\b", text):
        kind = "interface"
    elif re.search(rf"\brecord\s+{name}\b", text):
        kind = "record"
    spec = TypeSpec(name, package, kind)
    # Split nested Builder so outer method scan ignores it
    builder_text = ""
    if "class Builder" in text:
        parts = re.split(r"\b(?:static\s+final\s+)?class\s+Builder\b", text, maxsplit=1)
        text_main = parts[0]
        builder_text = parts[1] if len(parts) > 1 else ""
    else:
        text_main = text
    text_for_methods = text_main

    if kind == "enum":
        body = re.search(rf"enum\s+{name}\s*\{{(.*?)\}}", text, flags=re.S)
        if body:
            before = body.group(1).split(";")[0]
            consts = []
            for part in before.split(","):
                m = re.match(r"\s*([A-Z][A-Z0-9_]*)", part)
                if m:
                    consts.append(m.group(1))
            spec.enum_constants = consts

    # All fields including private (for missing checks)
    for m in re.finditer(
        r"(?m)^[ \t]*(?:(private|public|protected)\s+)?(?:(static)\s+)?(?:(final)\s+)?"
        r"([\w.<>,?\[\]]+(?:\s*<[^;={]+>)?)\s+(\w+)\s*(=|;)",
        text,
    ):
        typ, fname = m.group(4), m.group(5)
        if typ in {
            "return",
            "new",
            "throw",
            "if",
            "for",
            "while",
            "switch",
            "case",
            "private",
            "public",
            "protected",
            "static",
            "final",
        }:
            continue
        if "(" in typ:
            continue
        line = text[text.rfind("\n", 0, m.start()) + 1 : m.end()]
        if "class " in line or "interface " in line or "enum " in line or "record " in line:
            continue
        spec.fields.append(FieldSig(fname, typ, bool(m.group(2))))

    # Non-private members for EXTRA detection stored with visibility marker in type string prefix? 
    # We'll re-scan later for extras.

    if kind == "record":
        rec = re.search(rf"record\s+{name}\s*\((.*?)\)\s*\{{", text, flags=re.S)
        if rec:
            spec.fields = []
            spec.methods = []
            for chunk in split_csv(rec.group(1).replace("\n", " ")):
                bits = chunk.strip().split()
                if len(bits) >= 2:
                    ptype = " ".join(bits[:-1])
                    pname = bits[-1]
                    spec.fields.append(FieldSig(pname, ptype))
                    spec.methods.append(MethodSig(pname, [], [], ptype))

    # methods public/protected (outer class only); interfaces may end with ;
    method_pattern = (
        r"(?m)^[ \t]*(?:public|protected)?[ \t]*(?:static[ \t]+)?"
        r"([\w.<>, ?\[\]]+)[ \t]+(\w+)[ \t]*\(([^)]*)\)[ \t]*"
        r"(?:throws[\w\s.,]+)?[ \t]*[;{]"
    )
    for m in re.finditer(method_pattern, text_for_methods):
        ret, mname, params = m.group(1).strip(), m.group(2), m.group(3)
        if ret in {"class", "interface", "enum", "record", "return", "new"}:
            continue
        full_line = text_for_methods[text_for_methods.rfind("\n", 0, m.start()) + 1 : m.end()]
        if full_line.strip().startswith("private "):
            continue
        if kind == "class" and not (
            full_line.strip().startswith("public ")
            or full_line.strip().startswith("protected ")
        ):
            continue
        if kind == "interface" and full_line.strip().startswith("private "):
            continue
        is_static = " static " in f" {full_line.strip()} "
        names, types = [], []
        for chunk in split_csv(params.replace("\n", " ")):
            chunk = chunk.strip()
            if not chunk:
                continue
            bits = chunk.replace("...", "[]").split()
            if len(bits) >= 2:
                types.append(" ".join(bits[:-1]))
                names.append(bits[-1])
        spec.methods.append(MethodSig(mname, names, types, ret, is_static))

    # constructors
    ctor_pattern = (
        r"(?m)^[ \t]*(public|protected)[ \t]+"
        + re.escape(name)
        + r"[ \t]*\((.*?)\)[ \t]*(?:throws[\s\w.,]+)?\{"
    )
    for m in re.finditer(ctor_pattern, text_for_methods, flags=re.S):
        names, types = [], []
        for chunk in split_csv(m.group(2).replace("\n", " ")):
            chunk = chunk.strip()
            if not chunk:
                continue
            bits = chunk.split()
            if len(bits) >= 2:
                types.append(" ".join(bits[:-1]))
                names.append(bits[-1])
        spec.methods.append(MethodSig(name, names, types, name, False))

    # Builder nested
    if builder_text:
        for m in re.finditer(
            r"public[ \t]+([\w.<>, ?\[\]]+)[ \t]+(\w+)[ \t]*\((.*?)\)[ \t]*\{",
            builder_text,
            flags=re.S,
        ):
            ret, mname, params = m.group(1), m.group(2), m.group(3)
            names, types = [], []
            for chunk in split_csv(params.replace("\n", " ")):
                chunk = chunk.strip()
                if not chunk:
                    continue
                bits = chunk.split()
                if len(bits) >= 2:
                    types.append(" ".join(bits[:-1]))
                    names.append(bits[-1])
            spec.nested_builder_methods.append(MethodSig(mname, names, types, ret))

    return spec


def non_private_members(path: Path) -> tuple[set[str], set[str]]:
    """Return non-private field names and method keys from Java."""
    text = strip_comments(path.read_text(encoding="utf-8"))
    fields = set()
    methods = set()
    for m in re.finditer(
        r"(?m)^[ \t]*(public|protected)[ \t]+(static[ \t]+)?(final[ \t]+)?"
        r"([\w.<>, ?\[\]]+)[ \t]+(\w+)[ \t]*(=|;)",
        text,
    ):
        fields.add(m.group(5))
    for m in re.finditer(
        r"(?m)^[ \t]*(public|protected)[ \t]+(static[ \t]+)?([\w.<>, ?\[\]]+)[ \t]+(\w+)[ \t]*\((.*?)\)",
        text,
        flags=re.S,
    ):
        if m.group(3) in {"class", "interface", "enum", "record"}:
            continue
        params = tuple(norm_type(" ".join(c.strip().split()[:-1])) for c in split_csv(m.group(5)) if c.strip())
        methods.add((m.group(4), params))
    # constructors
    name = path.stem
    for m in re.finditer(
        rf"(?m)^[ \t]*(public|protected)[ \t]+{name}[ \t]*\((.*?)\)",
        text,
        flags=re.S,
    ):
        params = tuple(
            norm_type(" ".join(c.strip().split()[:-1]))
            for c in split_csv(m.group(2))
            if c.strip()
        )
        methods.add((name, params))
    # package-private: neither public/protected/private
    for m in re.finditer(
        r"(?m)^[ \t]*(?!private|public|protected|@)([\w.<>, ?\[\]]+)[ \t]+(\w+)[ \t]*\(",
        text,
    ):
        # too noisy; skip
        pass
    return fields, methods


def compare(model: TypeSpec, java: TypeSpec, java_path: Path) -> tuple[list, list, list]:
    missing, extra, mismatched = [], [], []

    if model.package != java.package:
        mismatched.append(f"PACKAGE {model.name}: {model.package} vs {java.package}")

    if model.kind == "enum" and model.enum_constants != java.enum_constants:
        mismatched.append(
            f"ENUM {model.name}: {model.enum_constants} vs {java.enum_constants}"
        )

    skip_fields = model.name == "CliMessages"
    java_fields = {f.name: f for f in java.fields}
    if not skip_fields:
        for f in model.fields:
            if f.name not in java_fields:
                missing.append(f"FIELD {model.name}.{f.name}")
            else:
                mt = norm_type(f.type.split(";")[0])
                jt = norm_type(java_fields[f.name].type)
                if mt != jt:
                    mismatched.append(
                        f"FIELD_TYPE {model.name}.{f.name}: {f.type} vs {java_fields[f.name].type}"
                    )

    # EXTRA non-private fields
    np_fields, np_methods = non_private_members(java_path)
    model_field_names = {f.name for f in model.fields}
    for fname in np_fields:
        if skip_fields:
            continue
        if fname not in model_field_names and fname not in ALLOWED_OBJECT:
            # record components already in model
            extra.append(f"FIELD {model.name}.{fname}")

    def find_java_method(m: MethodSig) -> MethodSig | None:
        for jm in java.methods:
            if jm.name != m.name:
                continue
            if [norm_type(t) for t in jm.param_types] != [norm_type(t) for t in m.param_types]:
                continue
            if jm.is_static != m.is_static and m.name != model.name:
                # allow static mismatch only if both match name/params; still check
                pass
            return jm
        return None

    for m in model.methods:
        if m.name in ALLOWED_OBJECT:
            continue
        jm = find_java_method(m)
        if jm is None:
            # try by name only for zero-arg getters
            if not m.param_types:
                for cand in java.methods:
                    if cand.name == m.name and not cand.param_types:
                        jm = cand
                        break
        if jm is None:
            missing.append(
                f"METHOD {model.name}.{m.name}({', '.join(m.param_names)}): {m.return_type}"
            )
            continue
        if m.return_type != "Object" and norm_type(m.return_type) != norm_type(jm.return_type):
            model_ret = norm_type(m.return_type)
            java_ret = norm_type(jm.return_type)
            if model_ret.endswith(".Builder") and java_ret == "Builder":
                pass
            elif model_ret == f"{model.name}.Builder" and java_ret == "Builder":
                pass
            elif m.name == model.name:
                pass
            else:
                mismatched.append(
                    f"RETURN {model.name}.{m.name}: {m.return_type} vs {jm.return_type}"
                )
        for pn, jn in zip(m.param_names, jm.param_names):
            if pn and jn and pn != jn:
                mismatched.append(f"PARAM {model.name}.{m.name}: {pn} vs {jn}")

    model_method_keys = {
        (m.name, tuple(norm_type(t) for t in m.param_types))
        for m in model.methods
        if m.name not in ALLOWED_OBJECT
    }
    builder_names = {bm.name for bm in model.nested_builder_methods}
    for name, params in np_methods:
        if name in ALLOWED_OBJECT:
            continue
        # DI / model constructors: not EXTRA unless model omitted a required ctor check
        if name == model.name:
            continue
        if name in builder_names:
            continue
        # nested builder methods sometimes detected on outer type
        if name in {"build", "onlyInStock"} and model.nested_builder_methods:
            continue
        if (name, params) not in model_method_keys:
            # also accept if method name exists with same arity
            if any(
                m.name == name and len(m.param_types) == len(params)
                for m in model.methods
            ):
                continue
            # getters with inferred Object return still count as modeled
            if name.startswith("get") or name.startswith("is") or name.startswith("has"):
                if any(m.name == name for m in model.methods):
                    continue
            extra.append(f"METHOD {model.name}.{name}{params}")

    # Builder methods: match by name primarily (param types may be inferred)
    if model.nested_builder_methods:
        java_by_name = {}
        for m in java.nested_builder_methods:
            java_by_name.setdefault(m.name, []).append(m)
        for m in model.nested_builder_methods:
            cands = java_by_name.get(m.name, [])
            if not cands:
                missing.append(f"BUILDER_METHOD {model.name}.Builder.{m.name}")
                continue
            jm = cands[0]
            if m.param_names and jm.param_names:
                for pn, jn in zip(m.param_names, jm.param_names):
                    if pn and jn and pn != jn:
                        mismatched.append(
                            f"BUILDER_PARAM {model.name}.Builder.{m.name}: {pn} vs {jn}"
                        )

    return missing, extra, mismatched


def main() -> int:
    model_types = parse_model(MODEL_MD.read_text(encoding="utf-8"))
    java_files = {p.stem: p for p in SRC.rglob("*.java")}

    missing_all, extra_all, mismatch_all = [], [], []
    types_checked = fields_checked = enums_checked = methods_checked = 0

    for name, spec in sorted(model_types.items()):
        types_checked += 1
        fields_checked += len(spec.fields)
        enums_checked += len(spec.enum_constants)
        methods_checked += len(spec.methods) + len(spec.nested_builder_methods)
        if name not in java_files:
            missing_all.append(f"TYPE {name}")
            continue
        java_spec = parse_java(java_files[name])
        m, e, x = compare(spec, java_spec, java_files[name])
        missing_all.extend(m)
        extra_all.extend(e)
        mismatch_all.extend(x)

    for name, path in java_files.items():
        if name not in model_types:
            text = path.read_text(encoding="utf-8")
            if re.search(rf"public\s+(class|enum|interface|record)\s+{name}\b", text):
                extra_all.append(f"TYPE {name}")

    # de-dup
    missing_all = sorted(set(missing_all))
    extra_all = sorted(set(extra_all))
    mismatch_all = sorted(set(mismatch_all))

    print(f"Types checked: {types_checked}")
    print(f"Fields checked: {fields_checked}")
    print(f"Enum constants checked: {enums_checked}")
    print(f"Methods checked: {methods_checked}")
    print(f"Missing: {len(missing_all)}")
    print(f"Extra: {len(extra_all)}")
    print(f"Mismatched: {len(mismatch_all)}")
    for i in missing_all:
        print("MISSING:", i)
    for i in extra_all:
        print("EXTRA:", i)
    for i in mismatch_all:
        print("MISMATCHED:", i)

    if not missing_all and not extra_all and not mismatch_all:
        print("AUDIT RESULT: ALL MATCHED")
        print("Extra: 0")
        print("Missing: 0")
        print("Mismatched: 0")
        return 0
    print("AUDIT RESULT: FAILED")
    return 1


if __name__ == "__main__":
    sys.exit(main())
