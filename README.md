# Online Shop — Phase 1 (CLI)

An **in-memory online shop** you run in the terminal.  
No database, no web UI, no external APIs — just Java 17, Maven, and a layered domain model.

This README is written for someone who has **never opened this codebase**. By the end you should know what the app does, how the pieces fit together, how a purchase flows through the system, and how to run and explore it yourself.

---

## What this project is

Customers can register, browse products, fill a cart, place an order, pay with a simulated card gateway, and leave a review after a successful purchase.  
Admins can manage products, stock, and orders.

Everything lives in memory for the lifetime of the process. When you quit the app, data is gone (except what you re-seed on the next start).

| Item | Value |
|---|---|
| Language | Java 17 |
| Build | Maven |
| UI | Console menus (CLI) |
| Storage | In-memory `Map` / `List` inside services |
| Spec | [`Domain_Model.md`](Domain_Model.md) — source of truth for names and rules |
| Tests | JUnit 5 |

---

## Prerequisites

1. **JDK 17+** (`java -version`)
2. **Maven 3.8+** (`mvn -version`)

If Maven is not on your `PATH`, use any local Maven installation you already have, or install one from [maven.apache.org](https://maven.apache.org/).

---

## Quick start

From the project root (`online-shop/`):

```bash
# Run all tests
mvn -q clean test

# Start the interactive CLI
mvn -q exec:java
```

You should see a **Guest Menu**. Seeded admin account:

| Field | Value |
|---|---|
| Email | `admin@shop.com` |
| Password | `Admin@123` |

Sample categories (Electronics, Books, Home) and a few products are created automatically on startup.

---

## Mental model in 60 seconds

```text
You (terminal)
    │
    ▼
CLI menus          ← read input, print output, no business rules
    │
    ▼
Services           ← use cases + in-memory storage
    │
    ▼
Model (domain)     ← entities, value objects, validation, stock/money/status rules
```

Dependencies point **downward only**:

```text
Main  →  CLI  →  Service  →  Model
```

- **Model** never imports Service or CLI.
- **Service** never talks to the console.
- **CLI** never changes stock, prices, or order status by itself — it calls services.

---

## Project structure

```text
online-shop/
├── pom.xml                          Maven build (Java 17, JUnit 5 only)
├── Domain_Model.md                  Full domain design (graded source of truth)
├── README.md                        This guide
├── FINAL_REPORT.md                  Build/audit notes for this phase
└── src/
    ├── main/java/org/example/
    │   ├── Main.java                Entry point
    │   ├── AppContext.java          Wires all services (constructor injection)
    │   ├── DataSeeder.java          Admin + sample catalog
    │   ├── model/                   Domain layer
    │   │   ├── enums/
    │   │   ├── valueobject/
    │   │   ├── exception/
    │   │   └── User, Product, Cart, Order, …
    │   ├── service/                 Use-case layer + in-memory maps
    │   │   ├── request/             DTO records (ProfileUpdateRequest, …)
    │   │   └── gateway/             PaymentGateway + simulation
    │   └── cli/                     Console menus and formatting
    └── test/java/org/example/       Model + service scenario tests
```

### What each layer owns

| Layer | Package | Responsibility |
|---|---|---|
| **Main** | `org.example` | Boot the app, seed data, hand control to `MainMenu` |
| **CLI** | `org.example.cli` | Menus, prompts, pretty-printing; catches domain errors and shows them |
| **Service** | `org.example.service` | Orchestrate use cases; hold data in maps/lists; enforce “who may call this” |
| **Model** | `org.example.model` | Business rules: money, stock, statuses, ownership, validation |

---

## Who can do what

After login, the main menu changes by role.

### Guest (not logged in)

- Register / login / recover password  
- Browse catalog (list, search, filter, categories, product details & reviews)

### Customer

Everything a guest can do, plus:

- Profile & addresses  
- Cart  
- Checkout & pay  
- Order history  
- Add a review **only after a paid purchase** of that product  

### Admin

- Inventory overview & stock adjustment (with audit log)  
- Create / edit / deactivate products  
- View and filter all orders by status  

Admin-only checks are enforced in **services** (`User.assertAdmin()`), not only by hiding menu items.

---

## Core business concepts

| Concept | Meaning |
|---|---|
| **Entity** | Has an `id` (UUID). Equality is by id. Examples: `User`, `Product`, `Order` |
| **Value object** | Immutable value, no identity. Examples: `Money`, `Email`, `OrderItem` |
| **Snapshot** | At checkout, product name/price and shipping address are copied into the order. Later catalog edits do **not** rewrite old orders |
| **Session** | `UserSession` opened on login, closed on logout |
| **In-memory store** | Each service keeps its own `Map`/`List`. There is no repository or database layer |

Important enums:

- `UserRole`: `CUSTOMER`, `ADMIN`
- `OrderStatus`: `PENDING_PAYMENT`, `PAID`
- `PaymentStatus`: `PENDING`, `SUCCESSFUL`, `FAILED`

---

## End-to-end flows

### 1) Happy path — buy something

```text
Register / Login
    → Browse / Search catalog
    → Add product to cart
    → Add a shipping address (Profile menu)
    → Checkout (creates Order in PENDING_PAYMENT; cart still kept)
    → Pay order (card details stay temporary — never stored)
    → On success: order → PAID, stock deducted, sales count up, cart cleared
    → Optionally leave a review
```

### 2) Payment outcomes (simulated gateway)

Card numbers are only used for simulation rules:

| Card number ends with | Result |
|---|---|
| `0000` | Payment **fails** (order stays `PENDING_PAYMENT`; you can retry) |
| `9999` | Gateway returns success but **wrong amount** → payment marked failed with `Amount mismatch` |
| anything else | Payment **succeeds** |

Example success card: `4111111111111111`  
Example decline card: `4111111111110000`  
Example mismatch card: `4111111111119999`

### 3) Admin adjusts stock

```text
Login as admin
    → Admin tools → Adjust stock
    → Product.adjustStock (± quantity)
    → InventoryLog recorded (who, before, after, reason)
```

Paid orders also reduce stock automatically via `InventoryService.deductStockForOrder`.

---

## How a request travels through code

Example: customer adds an item to the cart.

```text
CartMenu.addProduct()
    → CartService.addToCart(user, productId, quantity)
        → ProductService.getProductDetails(productId)   // must be active
        → Cart.addProduct(product, quantity)            // stock & merge rules
```

Example: successful payment.

```text
OrderMenu.payOrder()
    → PaymentService.payOrder(user, orderId, card)
        → ownership + PENDING_PAYMENT checks
        → Payment.start(order)
        → SimulatedPaymentGateway.charge(...)
        → PaymentService.confirmPayment(...)
            → markSuccessful
            → Order.markAsPaid
            → InventoryService.deductStockForOrder
            → CartService.clearCart
```

If something violates a rule (empty cart, bad password, insufficient stock, non-admin access), the **model or service** throws a `DomainException` subclass. The CLI catches it and prints `Error: …` — it does not invent business logic.

---

## Services map (use cases)

| Service | Typical responsibility |
|---|---|
| `UserService` | Register customer/admin, profile, find by email/phone |
| `AuthService` | Login, logout, password reset token |
| `AddressService` | CRUD addresses on the user; default address |
| `CategoryService` | Create/list categories |
| `ProductService` | Catalog list/search/filter/sort; admin create/update/deactivate |
| `CartService` | Per-user cart |
| `OrderService` | Place order, customer/admin order queries, purchase check |
| `PaymentService` | Pay + confirm + side effects |
| `InventoryService` | Stock overview, manual adjust, deduct for paid order, logs |
| `ReviewService` | Add review (requires paid purchase), list reviews |
| `PasswordHasher` | SHA-256 + random salt (`salt:hash`) |

Wiring happens once in `AppContext.create()`.

---

## CLI menu map

```text
MainMenu
├── Guest
│   ├── AuthMenu        register / login / recover password
│   └── CatalogMenu     browse as guest
├── Customer
│   ├── CatalogMenu
│   ├── CartMenu
│   ├── OrderMenu       checkout / pay / history
│   ├── ProfileMenu     profile + addresses
│   └── logout
└── Admin
    ├── AdminMenu       inventory / products / orders
    ├── CatalogMenu
    ├── ProfileMenu
    └── logout
```

Supporting CLI types:

- `ConsoleIO` — read line / int / decimal / yes-no; print messages  
- `SessionContext` — who is logged in  
- `ConsoleFormatter` — human-readable product/cart/order/profile text (never prints passwords or full card data)  
- `CliMessages` — English UI strings as named constants  

---

## Try it: guided walkthrough

### A. Shop as a new customer

1. Start: `mvn -q exec:java`
2. **Auth → Register** with email `you@example.com`, leave phone blank or fill a valid phone (`09121234567` style), password at least 8 characters.
3. **Login** with the same identifier and password.
4. **Catalog → List products** and note a product id.
5. **Cart → Add product** with quantity `1`.
6. **Profile → Add address** (postal code must be 5–10 digits).
7. **Orders → Checkout**, paste the address id.
8. **Orders → Pay order**, use card `4111111111111111`, any expiry/CVV.
9. You should see payment successful; cart empty; stock reduced.
10. **Catalog → Add review** for that product.

### B. See a failed payment

Repeat checkout (or pay a still-pending order) with a card ending in `0000`.  
Order remains payable.

### C. Admin view

1. Logout (or restart the app).
2. Login as `admin@shop.com` / `Admin@123`.
3. Open **Admin tools**: inventory, create product, manage orders by status.

---

## Running tests

```bash
mvn -q clean test
```

Tests cover domain rules and user-story alternatives, including:

- duplicate email  
- wrong login  
- empty cart checkout  
- insufficient stock  
- payment failure / amount mismatch  
- non-admin access denied  
- review without purchase  

Optional consistency check against the domain document:

```bash
python scripts/full-signature-audit.py
```

---

## Design rules worth knowing

1. **Business rules live in the model** (stock cannot go negative, money scale is 2 decimals, order status transitions, etc.).
2. **Services orchestrate**; they do not re-implement pricing/stock math.
3. **Passwords are hashed** before storage and never printed.
4. **Card details** exist only as a temporary `CardDetails` argument during payment.
5. **Reviews hide personal data** — display name is first name only (or `"Customer"`).
6. **Deactivating a product** does not delete historical order lines (snapshots).

For the complete class/method/field contract, read [`Domain_Model.md`](Domain_Model.md).

---

## Troubleshooting

| Problem | What to check |
|---|---|
| `mvn` not found | Install Maven or add it to `PATH` |
| Wrong Java version | Project targets **17**; set `JAVA_HOME` to JDK 17+ |
| “Email or phone is required” | Provide at least one valid contact on register/profile |
| “Admin privileges required” | Use the seeded admin account for admin menus |
| Cannot add review | Product must appear on a **PAID** order for that user |
| Empty catalog after restart | Expected — data is in-memory; seeder recreates sample data each start |

---

## Related documents

| File | Purpose |
|---|---|
| [`Domain_Model.md`](Domain_Model.md) | Exact domain API and business rules |
| [`FINAL_REPORT.md`](FINAL_REPORT.md) | Phase deliverable notes, audit, deviations |
| [`CHECKLIST.md`](CHECKLIST.md) | Implementation checklist used during build |

---

## Summary

This phase delivers a complete **layered, testable, in-memory shop** behind a console UI.  
Start at `Main` → menus in `cli` → use cases in `service` → rules in `model`.  
Run `mvn -q exec:java`, walk through register → cart → pay → review, then open the admin account to see the other side of the same domain.
