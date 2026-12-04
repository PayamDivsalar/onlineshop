#!/usr/bin/env python3
"""Non-interactive CLI smoke through customer + admin flows."""

from __future__ import annotations

import re
import subprocess
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MVN = (
    Path.home()
    / ".m2/wrapper/dists/apache-maven-3.8.1-bin/2l5mhf2pq2clrde7f7qp1rdt5m/apache-maven-3.8.1/bin/mvn.cmd"
)


def main() -> int:
    mvn = str(MVN) if MVN.exists() else "mvn.cmd"
    env = dict(**{k: v for k, v in __import__("os").environ.items()})
    env["JAVA_HOME"] = r"C:\Program Files\Java\jdk-17"
    proc = subprocess.Popen(
        [mvn, "-q", "exec:java", "-Dexec.classpathScope=compile"],
        cwd=str(ROOT),
        stdin=subprocess.PIPE,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        text=True,
        bufsize=1,
        env=env,
        shell=False,
    )
    assert proc.stdin and proc.stdout
    output: list[str] = []

    def send(line: str) -> None:
        proc.stdin.write(line + "\n")
        proc.stdin.flush()

    def read_until(predicate, timeout: float = 20.0) -> str:
        start = time.time()
        buf = []
        while time.time() - start < timeout:
            line = proc.stdout.readline()
            if line == "" and proc.poll() is not None:
                break
            if line:
                output.append(line)
                buf.append(line)
                if predicate("".join(buf)):
                    return "".join(buf)
        return "".join(buf)

    # Guest: list products to capture an id
    read_until(lambda t: "Guest Menu" in t or "Choice:" in t)
    send("2")  # browse catalog
    read_until(lambda t: "Catalog" in t or "Choice:" in t)
    send("1")  # list products
    chunk = read_until(lambda t: "Choice:" in t)
    product_ids = re.findall(
        r"([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})",
        chunk,
    )
    if not product_ids:
        print("FAILED: no product id found")
        print("".join(output[-80:]))
        proc.kill()
        return 1
    product_id = product_ids[0]
    send("0")  # back catalog
    read_until(lambda t: "Guest Menu" in t or "Choice:" in t)

    # Register + login
    send("1")  # auth
    read_until(lambda t: "Register" in t or "Choice:" in t)
    send("1")  # register
    send("cli.smoke@shop.com")
    send("")  # phone blank
    send("Password1")
    read_until(lambda t: "Registration successful" in t or "Error:" in t or "Choice:" in t)
    send("2")  # login
    send("cli.smoke@shop.com")
    send("Password1")
    read_until(lambda t: "Login successful" in t or "Customer Menu" in t or "Choice:" in t)

    # Search / filter
    send("1")  # catalog
    read_until(lambda t: "Catalog" in t)
    send("3")  # search
    send("Wireless")
    read_until(lambda t: "Choice:" in t)
    send("4")  # filter/sort
    send("")  # category
    send("")  # min
    send("")  # max
    send("")  # brand
    send("")  # rating
    send("n")  # in stock
    send("3")  # newest
    read_until(lambda t: "Choice:" in t)
    send("0")

    # Address + cart + checkout + fail pay + success pay + review
    send("4")  # profile
    read_until(lambda t: "Profile" in t)
    send("3")  # add address
    send("Home")
    send("Smoke User")
    send("09121234567")
    send("Iran")
    send("Tehran")
    send("Street 1")
    send("1234567890")
    addr_chunk = read_until(lambda t: "Address added" in t or "Error:" in t or "Choice:" in t)
    address_ids = re.findall(
        r"([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})",
        addr_chunk,
    )
    address_id = address_ids[-1] if address_ids else ""
    send("0")

    send("2")  # cart
    read_until(lambda t: "Cart" in t)
    send("1")  # add
    send(product_id)
    send("1")
    read_until(lambda t: "Cart updated" in t or "Error:" in t or "Choice:" in t)
    send("0")

    send("3")  # orders
    read_until(lambda t: "Orders" in t)
    send("1")  # checkout
    if address_id:
        # list may reprint addresses; send address id
        read_until(lambda t: "Address id" in t or address_id[:8] in t or "Choice:" in t)
        send(address_id)
    order_chunk = read_until(lambda t: "Order placed" in t or "Error:" in t or "Choice:" in t)
    order_ids = re.findall(
        r"([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})",
        order_chunk,
    )
    order_id = order_ids[-1] if order_ids else ""

    send("2")  # pay fail
    send(order_id)
    send("4111111111110000")
    send("12/30")
    send("123")
    read_until(lambda t: "Payment failed" in t or "Error:" in t or "Choice:" in t)

    send("2")  # pay success
    send(order_id)
    send("4111111111111111")
    send("12/30")
    send("123")
    read_until(lambda t: "Payment successful" in t or "Error:" in t or "Choice:" in t)
    send("0")

    send("1")  # catalog review
    read_until(lambda t: "Catalog" in t)
    send("6")
    send(product_id)
    send("5")
    send("Great product after purchase")
    read_until(lambda t: "Review submitted" in t or "Error:" in t or "Choice:" in t)
    send("0")

    send("5")  # logout
    read_until(lambda t: "Logged out" in t or "Guest Menu" in t)

    # Admin flow
    send("1")
    read_until(lambda t: "Choice:" in t)
    send("2")
    send("admin@shop.com")
    send("Admin@123")
    read_until(lambda t: "Login successful" in t or "Admin Menu" in t)

    send("1")  # admin tools
    read_until(lambda t: "Admin Menu" in t or "Inventory" in t or "Choice:" in t)
    send("1")  # inventory
    read_until(lambda t: "stock=" in t or "Choice:" in t or "(none)" in t)
    send("2")  # adjust stock
    send(product_id)
    send("1")
    read_until(lambda t: "Stock adjusted" in t or "Error:" in t or "Choice:" in t)
    send("6")  # manage orders
    read_until(lambda t: "All orders" in t or "Choice:" in t)
    send("2")  # pending
    read_until(lambda t: "Choice:" in t or "Pending" in t or "(none)" in t or "PAID" in t)
    send("3")  # paid filter via manageOrders submenu again? already exited - reopen
    # back to admin tools loop
    send("6")
    send("3")  # paid
    read_until(lambda t: "Choice:" in t or "PAID" in t or "(none)" in t)
    send("5")  # deactivate
    send(product_id)
    read_until(lambda t: "deactivated" in t or "Error:" in t or "Choice:" in t)
    send("1")  # inventory again (should still show inactive)
    inv = read_until(lambda t: "active=false" in t or "Choice:" in t)
    send("0")  # back admin tools
    send("4")  # logout
    read_until(lambda t: "Logged out" in t or "Guest Menu" in t)
    send("0")  # exit
    try:
        proc.stdin.close()
    except Exception:
        pass
    try:
        proc.wait(timeout=30)
    except subprocess.TimeoutExpired:
        proc.kill()

    transcript = "".join(output)
    Path("CLI_SMOKE_TRANSCRIPT.txt").write_text(transcript, encoding="utf-8")
    print("--- TRANSCRIPT (trimmed) ---")
    # print informative lines only
    for line in transcript.splitlines():
        if any(
            key in line
            for key in (
                "Menu",
                "successful",
                "failed",
                "Order placed",
                "Payment",
                "Review",
                "Stock",
                "deactivated",
                "Error:",
                "active=",
                "Goodbye",
            )
        ):
            print(line)
    ok = (
        "Registration successful" in transcript
        and "Login successful" in transcript
        and "Payment failed" in transcript
        and "Payment successful" in transcript
        and "Review submitted" in transcript
        and "Logged out" in transcript
        and "Stock adjusted" in transcript
    )
    print("SMOKE_OK" if ok else "SMOKE_FAILED")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
