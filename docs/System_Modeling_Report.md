# گزارش مدل‌سازی معماری سیستم (System Modeling)

**پروژه:** فروشگاه آنلاین کنسولی (`online-shop`) — درس طراحی نرم‌افزار، فاز دوم
**دانشجو:** پیام دیوسالار — ۴۰۲۱۳۰۱۲
**موضوع:** نمودارهای UML کلاس، شیء، فعالیت، کامپوننت و استقرار، استخراج‌شده از کد پیاده‌سازی فاز قبل

---

## ۱. مقدمه

### ۱.۱ هدف

در فاز قبل، سیستم فروشگاه آنلاین به‌صورت یک برنامه کنسولی Java 17 با Maven پیاده‌سازی شد. در این فاز، همان کد مبنای مدل‌سازی است و پنج نوع نمودار UML از آن استخراج شده است: **Class، Object، Activity، Component و Deployment**. نمودار Use Case طبق صورت پروژه الزامی نبود و رسم نشد.

### ۱.۲ اصل راهنما: نمودار = کد

هیچ عنصری در نمودارها «طراحی آرمانی» نیست. نام کلاس‌ها، متدها، فیلدها، وابستگی‌ها، پیام‌های خطا و ترتیب مراحل از روی کد واقعی نوشته شده‌اند. برای اینکه این ادعا قابل راستی‌آزمایی باشد، اسکریپت `docs/tools/verify_diagrams.py` نمودارها را با کد مقایسه می‌کند (بخش ۹).

### ۱.۳ آمار کد مبنا

| مورد | تعداد |
|---|---|
| فایل‌های `src/main/java` | ۶۹ |
| Entity | ۱۲ |
| Value Object | ۱۰ |
| Enum | ۵ |
| Exception | ۹ (یک ریشه + ۸ زیرکلاس) |
| سرویس‌ها (به‌همراه `PasswordHasher`) | ۱۱ |
| Gateway (`PaymentGateway`، `SimulatedPaymentGateway`، `GatewayResult`) | ۳ |
| DTOهای درخواست (`service.request`) | ۵ |
| کلاس‌های CLI (۷ منو + ۴ کلاس زیرساختی) | ۱۱ |
| Bootstrap (`Main`، `AppContext`، `DataSeeder`) | ۳ |
| کلاس‌های تست JUnit 5 | ۹ (۳۱ تست) |

### ۱.۴ فهرست نمودارها

| گروه | نمودارها | تعداد |
|---|---|---|
| Class | CD-1 تا CD-16 | ۱۶ |
| Object | OD-1 تا OD-4 | ۴ |
| Activity | AD-1 تا AD-12 | ۱۲ |
| Component | CO-1، CO-2 | ۲ |
| Deployment | DD-1، DD-2 | ۲ |

هر نمودار هم به‌صورت SVG (برداری، قابل بزرگ‌نمایی) و هم PNG در `docs/diagrams/img/` موجود است و کد منبع آن (PlantUML) در `docs/diagrams/src/`.

### ۱.۵ راهنمای خواندن

- رنگ و استریوتایپ کلاس‌ها: `«entity»` آبی، `«vo»` سبز، `«enum»` نارنجی، `«exception»` قرمز، `«service»` بنفش، `«dto»` خاکستری، `«cli»` سبزآبی، `«boot»` زرد.
- در نمودارهای فعالیت، اکشن‌های قرمزرنگ (`«err»`) پرتاب خطا هستند.
- نام‌ها به انگلیسی و عین کد آمده‌اند تا با جست‌وجو در پروژه قابل ردیابی باشند. توضیح‌ها و قوانین در همین گزارش به فارسی است.
- `+` عمومی، `-` خصوصی، `{static}` ایستا. Getterهای ساده معمولاً رسم نشده‌اند و فیلد متناظرشان دیده می‌شود.

---

## ۲. نمای کلی معماری

برنامه چهار لایه دارد و جهت وابستگی همیشه رو به پایین است:

```
Main (org.example)        ← Bootstrap: AppContext, DataSeeder
   │
   ▼
cli                       ← منوها و ورودی/خروجی کنسول
   │
   ▼
service (+ gateway, request)   ← منطق کاربردی و نگهداری داده در حافظه
   │
   ▼
model (+ valueobject, enums, exception)   ← قواعد دامنه
```

گراف وابستگی پکیج‌ها (از روی `import`های واقعی استخراج و راستی‌آزمایی شده):

| پکیج | به این پکیج‌ها وابسته است |
|---|---|
| `org.example` | `cli`، `model`، `service`، `service.gateway`، `service.request` |
| `cli` | `model`، `model.enums`، `model.exception`، `model.valueobject`، `service`، `service.request` |
| `service` | `model`، `model.enums`، `model.exception`، `model.valueobject`، `service.gateway`، `service.request` |
| `service.gateway` | `model.exception`، `model.valueobject`، `service.request` |
| `model` | `model.enums`، `model.exception`، `model.valueobject` |
| `model.valueobject` | `model`، `model.enums`، `model.exception` |

قواعد معماری که اسکریپت بررسی می‌کند: `model` هرگز به `service` یا `cli` وابسته نیست؛ `service` هرگز به `cli` وابسته نیست. تنها چرخه موجود، چرخه بین entityها و value objectها در داخل `model` است (مثلاً `OrderItem` از `CartItem` ساخته می‌شود و `Order` شامل `OrderItem` است).

ویژگی‌های مهم طراحی:

- **بدون پایگاه داده و شبکه:** هر سرویس داده‌های خود را در `Map`/`List` درون حافظه نگه می‌دارد.
- **Constructor injection:** همه وابستگی‌ها در `AppContext.create()` سیم‌کشی می‌شوند، نه با singleton یا DI framework.
- **برابری entityها بر اساس `id` (UUID)** و **تغییرناپذیری value objectها** (`final` و بدون setter).
- **Builder** برای ساخت‌های پرپارامتر: `Address.Builder`، `ProductDraft.Builder`، `ProductFilter.Builder`.
- **خطاها همگی از `DomainException` (که `RuntimeException` است) ارث می‌برند** و `MainMenu.run()` آن‌ها را می‌گیرد و پیامشان را چاپ می‌کند.

---

## ۳. نمودارهای کلاس (Class Diagram)

نمودارهای کلاس از کلی به جزئی ترتیب یافته‌اند: ابتدا نمای لایه‌ای و روابط، سپس جزئیات هر گروه.

### CD-1 — نمای لایه‌ها و پکیج‌ها

![CD-1](diagrams/img/cd-01-layers-overview.svg)

همه ۶۹ نوع کد (به‌علاوه ۳ کلاس Builder تودرتو) در قالب پکیج‌هایشان نشان داده شده‌اند، بدون عضو. هدف این نمودار نشان دادن لایه‌بندی و مکان هر کلاس است. پیکان‌ها بین پکیج‌ها هستند، نه بین تک‌تک کلاس‌ها، تا نمودار خوانا بماند.

### CD-2 — روابط و چندگانگی (Multiplicity) مدل دامنه

![CD-2](diagrams/img/cd-02-domain-overview.svg)

این نمودار فقط نام کلاس‌ها و روابط مدل دامنه را نشان می‌دهد. جزئیات اعضا در CD-3 تا CD-9 است.

| رابطه | نوع | چندگانگی | توضیح |
|---|---|---|---|
| `User` ◆— `Address` | Composition | ۱ به `0..*` | آدرس‌ها بخشی از کاربرند. اولین آدرس پیش‌فرض می‌شود. |
| `User` → `UserRole` | Association | ۱ | `CUSTOMER` یا `ADMIN` |
| `Cart` → `User` | Association | `0..1` به ۱ | سبد مالک خود را می‌شناسد (کاربر سبد را نمی‌شناسد). |
| `Cart` ◆— `CartItem` | Composition | ۱ به `0..*` | |
| `CartItem` → `Product` | Association | `*` به ۱ | |
| `Product` → `Category` | Association | `*` به ۱ | |
| `Order` → `User` | Association | `*` به ۱ | |
| `Order` ◆— `OrderItem` | Composition | ۱ به `1..*` | هر سفارش حداقل یک قلم دارد. |
| `Order` ◆— `ShippingAddress` | Composition | ۱ به ۱ | رونوشت آدرس در لحظه ثبت سفارش |
| `Payment` → `Order` | Association | `*` به ۱ | یک سفارش می‌تواند چند تلاش پرداخت داشته باشد. |
| `Review` → `Product`، `User` | Association | `*` به ۱ | |
| `Review` ◆— `ReviewContent` | Composition | ۱ به ۱ | |
| `InventoryLog` → `Product`، `User` | Association | `*` به ۱ | |
| `InventoryLog` ◆— `StockChange` | Composition | ۱ به ۱ | |
| `PasswordResetToken`، `UserSession` → `User` | Association | `*` به ۱ | |
| `OrderItem` ⇢ `CartItem` | Dependency «snapshot of» | | با `OrderItem.from(cartItem)` ساخته می‌شود. |
| `ShippingAddress` ⇢ `Address` | Dependency «snapshot of» | | با `ShippingAddress.from(address)` ساخته می‌شود. |
| `Order` ⇢ `Cart` | Dependency | | `Order.place(user, cart, shipping)` |
| `ProductFilter` ⇢ `Product` | Dependency | | `matches(product)` |

### CD-3 — User و Address

![CD-3](diagrams/img/cd-03-entities-user-address.svg)

| کلاس | قاعده / رفتار (مطابق کد) |
|---|---|
| `User` | حداقل یکی از ایمیل یا تلفن لازم است. نقش با `registerCustomer` برابر `CUSTOMER` و با `createAdmin` برابر `ADMIN` است. |
| `User.addAddress` | اولین آدرس کاربر خودکار پیش‌فرض می‌شود. |
| `User.removeAddress` | اگر آدرس پیش‌فرض حذف شود و آدرس دیگری بماند، اولین آدرس باقی‌مانده پیش‌فرض می‌شود. |
| `User.makeDefaultAddress` | پرچم پیش‌فرض را از همه برمی‌دارد و فقط روی آدرس انتخابی می‌گذارد. |
| `User.assertAdmin()` | اگر کاربر ادمین نباشد `AccessDeniedException` پرتاب می‌کند. |
| `Address` | همه فیلدها اجباری‌اند. کد پستی باید با `^[0-9]{5,10}$` مطابق باشد. تلفن به‌صورت `PhoneNumber` نگه‌داری می‌شود. |
| `Address.applyChanges` | محتوای آدرس را عوض می‌کند، ولی `id` و پرچم پیش‌فرض ثابت می‌مانند. |
| `Address.Builder` | ساخت و اعتبارسنجی آدرس. اعتبارسنجی هنگام `build()` انجام می‌شود. |
| `Address.toShippingAddress()` | رونوشت تغییرناپذیر برای ثبت در سفارش می‌سازد. |

### CD-4 — Category، Product، Cart و CartItem

![CD-4](diagrams/img/cd-04-entities-catalog-cart.svg)

| کلاس | قاعده / رفتار |
|---|---|
| `Category` | دارای وضعیت فعال/غیرفعال و امکان تغییر نام. |
| `Product.isPurchasable()` | درست است وقتی `active == true` و `stockQuantity > 0`. |
| `Product.getAverageRating()` | `ratingSum / ratingCount` (اگر `ratingCount == 0` باشد صفر). |
| `Product.recordRating` | `ratingSum += value` و `ratingCount += 1`. |
| `Product.adjustStock(delta)` | اگر موجودی نهایی منفی شود `InsufficientStockException` پرتاب می‌کند. |
| `Product.update(draft)` | نام، توضیح، قیمت، موجودی، دسته، برند و تصاویر را با `ProductDraft` جایگزین می‌کند. |
| `Cart.addProduct` | مقدار باید حداقل ۱ و محصول قابل‌خرید باشد (`ValidationException`). موجودی باید به مجموع «مقدار فعلی خط + مقدار جدید» برسد (`InsufficientStockException`). اگر خط وجود داشته باشد افزایش می‌یابد، وگرنه `CartItem` جدید ساخته می‌شود. |
| `Cart.changeQuantity` | خط باید وجود داشته باشد و مقدار جدید حداقل ۱ باشد، و موجودی کافی باشد. |
| `Cart.removeProduct` | اگر خط وجود نداشته باشد `ValidationException`. |
| `Cart` پس از ثبت سفارش | **خالی نمی‌شود**؛ فقط پس از پرداخت موفق با `CartService.clearCart` خالی می‌شود. |

### CD-5 — Order و Payment

![CD-5](diagrams/img/cd-05-entities-order-payment.svg)

ماشین حالت‌ها:

```
Order:    PENDING_PAYMENT ──markAsPaid(paidAmount)──▶ PAID
Payment:  PENDING ──markSuccessful──▶ SUCCESSFUL
          PENDING ──markFailed─────▶ FAILED
```

| کلاس | قاعده / رفتار |
|---|---|
| `Order.place(user, cart, shipping)` | سبد خالی → `ValidationException`. برای هر خط، اگر محصول قابل‌خرید نباشد یا موجودی کمتر از تعداد باشد → `ValidationException`. هر خط به `OrderItem` (snapshot) تبدیل و جمع کل با `Money.add` محاسبه می‌شود. وضعیت اولیه `PENDING_PAYMENT` است. |
| `Order.markAsPaid(paidAmount)` | فقط از `PENDING_PAYMENT` (در غیر این صورت `InvalidOperationException`) و فقط وقتی مبلغ پرداخت‌شده برابر `totalAmount` است (در غیر این صورت `PaymentAmountMismatchException`). مبلغ تهی → `ValidationException`. |
| `Order.containsProduct` | برای بررسی خرید قبلی (`hasPurchased`) به کار می‌رود. |
| `Payment.start(order)` | فقط برای سفارش در انتظار پرداخت (در غیر این صورت `InvalidOperationException`)؛ مبلغ پرداخت برابر مبلغ سفارش و وضعیت `PENDING` است. هر سفارش می‌تواند چند `Payment` داشته باشد (تلاش مجدد پس از شکست). |
| `Payment.markSuccessful(ref)` / `markFailed(reason)` | فقط از `PENDING`. شناسه مرجع (در موفقیت؛ غیرخالی) یا دلیل شکست و زمان تکمیل ذخیره می‌شود. `getGatewayReference`، `getFailureReason` و `getCompletedAt` از نوع `Optional` هستند. |

### CD-6 — Review، InventoryLog، UserSession و PasswordResetToken

![CD-6](diagrams/img/cd-06-entities-review-inventory-security.svg)

| کلاس | قاعده / رفتار |
|---|---|
| `Review` | از `ReviewContent` (امتیاز + متن) ساخته می‌شود. `getAuthorDisplayName()` فقط **نام کوچک** نویسنده را برمی‌گرداند و اگر نام نداشته باشد `"Customer"`. |
| `InventoryLog` | پس از اعمال تغییر ساخته می‌شود؛ `quantityAfter` موجودی جدید است و `quantityBefore = quantityAfter − change`. |
| `UserSession` | `start(user)` زمان شروع را ثبت می‌کند؛ `end()` زمان پایان را می‌گذارد؛ `isActive()` یعنی هنوز پایان نیافته. |
| `PasswordResetToken` | مقدار توکن UUID تصادفی است. اعتبار ۳۰ دقیقه و یک‌بار مصرف است: `isUsable(now)` یعنی استفاده نشده و منقضی نشده. |

### CD-7 — Value Objectهای پایه

![CD-7](diagrams/img/cd-07-value-objects-basic.svg)

همه value objectها `final` و تغییرناپذیرند و از طریق factory (`of`) ساخته می‌شوند.

| کلاس | قاعده اعتبارسنجی |
|---|---|
| `Money` | `BigDecimal` با scale ۲ و `HALF_UP`؛ غیرمنفی؛ عملیات `add`، `multiply` (ضریب غیرمنفی)، `isGreaterThan`، `isZero`، `compareTo`. |
| `Email` | غیرخالی و مطابق `^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$` |
| `PhoneNumber` | غیرخالی و مطابق `^\+?[0-9]{10,15}$` |
| `Rating` | عدد صحیح ۱ تا ۵ (`MIN_VALUE`، `MAX_VALUE`) |
| `ReviewContent` | امتیاز غیرتهی؛ متن غیرخالی و حداکثر ۵۰۰ نویسه (`MAX_COMMENT_LENGTH`) |
| `StockChange` | مقدار تغییر غیرصفر و دلیل غیرتهی. `forPaidOrder(q)` مقدار `−q` و دلیل `ORDER_PAID`؛ `manual(q)` دلیل `MANUAL_ADJUSTMENT` دارد. |

### CD-8 — Value Objectهای ترکیبی و Builderها

![CD-8](diagrams/img/cd-08-value-objects-composite.svg)

| کلاس | توضیح |
|---|---|
| `OrderItem` | snapshot از خط سبد: `productId`، `productName`، `unitPrice`، `quantity` و `getSubtotal()`. با تغییر بعدی محصول، سفارش‌های گذشته تغییر نمی‌کنند. |
| `ShippingAddress` | snapshot آدرس: گیرنده، تلفن، کشور، شهر، خیابان، کد پستی. |
| `ProductDraft` + `Builder` | داده‌های ساخت/ویرایش محصول. اعتبارسنجی در `build()`: نام غیرخالی، قیمت غیرتهی، موجودی غیرمنفی، دسته غیرتهی. |
| `ProductFilter` + `Builder` | معیارهای فیلتر (دسته، بازه قیمت، برند، حداقل امتیاز، فقط موجود). `build()` بررسی می‌کند حداقل قیمت از حداکثر بیشتر نباشد و امتیاز در بازه ۱ تا ۵ باشد. `matches(product)` برقرار بودن **همه** معیارهای داده‌شده را می‌سنجد. `ProductFilter.none()` فیلتر بدون معیار است. |

### CD-9 — Enumها و سلسله‌مراتب Exception

![CD-9](diagrams/img/cd-09-enums-exceptions.svg)

| Enum | مقادیر |
|---|---|
| `UserRole` | `CUSTOMER`، `ADMIN` |
| `OrderStatus` | `PENDING_PAYMENT`، `PAID` |
| `PaymentStatus` | `PENDING`، `SUCCESSFUL`، `FAILED` |
| `SortOption` | `CHEAPEST`، `MOST_EXPENSIVE`، `NEWEST`، `MOST_POPULAR`، `HIGHEST_RATED` |
| `StockChangeReason` | `MANUAL_ADJUSTMENT`، `ORDER_PAID` |

| Exception | نمونه رخداد |
|---|---|
| `ValidationException` | ورودی نامعتبر (قالب ایمیل، رمز کوتاه‌تر از ۸ نویسه، مقدار منفی، سبد خالی) |
| `EntityNotFoundException` | شناسه محصول/سفارش/دسته/توکن ناموجود |
| `DuplicateEntityException` | ایمیل یا تلفن تکراری؛ نقد دوباره برای یک محصول |
| `AuthenticationException` | ورود ناموفق یا عدم ورود (`"Invalid credentials"`، `"Please log in first."`) |
| `AccessDeniedException` | عملیات ادمین توسط غیرادمین؛ دسترسی به آدرس/سفارش دیگری |
| `InsufficientStockException` | موجودی کافی نیست (افزودن به سبد، تغییر تعداد، کسر موجودی) |
| `InvalidOperationException` | سفارش در وضعیت نامناسب، توکن منقضی/استفاده‌شده، نقد بدون خرید |
| `PaymentAmountMismatchException` | زیرکلاس `InvalidOperationException`؛ مبلغ پرداختی با مبلغ سفارش یکی نیست |

### CD-10 — لایه سرویس: وابستگی‌ها و مخزن‌های درون‌حافظه

![CD-10](diagrams/img/cd-10-services-overview.svg)

وابستگی‌ها همان پارامترهای سازنده (constructor injection) هستند:

| سرویس | وابستگی‌ها | مخزن داده درون‌حافظه |
|---|---|---|
| `UserService` | `PasswordHasher` | `usersById` |
| `AuthService` | `UserService`، `PasswordHasher` | `resetTokensByValue` |
| `AddressService` | — | — (آدرس‌ها داخل `User` هستند) |
| `CategoryService` | — | `categoriesById` |
| `ProductService` | `CategoryService` | `productsById` |
| `CartService` | `ProductService` | `cartsByUserId` |
| `OrderService` | `CartService` | `ordersById` |
| `InventoryService` | `ProductService` | `inventoryLogs` |
| `PaymentService` | `OrderService`، `InventoryService`، `CartService`، `PaymentGateway` | `paymentsById` |
| `ReviewService` | `ProductService`، `OrderService` | `reviewsById` |

### CD-11 — سرویس‌های هویت: User، Auth، PasswordHasher، Address

![CD-11](diagrams/img/cd-11-services-identity.svg)

| کلاس | قاعده / رفتار |
|---|---|
| `UserService.registerCustomer` | رمز حداقل ۸ نویسه؛ ایمیل/تلفن معتبر؛ حداقل یکی از آن دو؛ تکراری نبودن نسبت به کاربران دیگر. رمز با `PasswordHasher.hash` هش می‌شود. |
| `UserService.findByIdentifier` | ایمیل بدون حساسیت به حروف یا تلفن عیناً. |
| `UserService.updateProfile` | ایمیل و تلفن هر دو خالی ممنوع؛ ایمیل/تلفن نباید در اختیار کاربر دیگری باشد. |
| `AuthService.login` | برای «کاربر ناموجود» و «رمز نادرست» **یک پیام یکسان** (`"Invalid credentials"`) برمی‌گردد تا وجود حساب فاش نشود. |
| `AuthService.requestPasswordReset` / `resetPassword` | بخش ۵ (AD-3). |
| `PasswordHasher` | قالب ذخیره `saltHex:hashHex` که `hash = SHA-256(saltHex + password)`؛ salt شانزده بایت تصادفی؛ مقایسه با زمان ثابت (constant-time). |
| `AddressService` | همه عملیات (`addAddress`، `updateAddress`، `deleteAddress`، `makeDefault`) روی آدرس‌های **خود** کاربر؛ مالکیت نادرست → `AccessDeniedException`. |
| DTOها | `ProfileUpdateRequest`، `AddressRequest` ورودی سرویس‌اند. |

### CD-12 — سرویس‌های کاتالوگ و سفارش

![CD-12](diagrams/img/cd-12-services-catalog-order.svg)

| کلاس | قاعده / رفتار |
|---|---|
| `ProductService.searchProducts(keyword, filter, sort)` | کلیدواژه حداکثر ۱۰۰ نویسه (`MAX_SEARCH_QUERY_LENGTH`)؛ فقط محصولات فعال؛ تطبیق در نام، توضیح یا برند بدون حساسیت به حروف؛ ترتیب پیش‌فرض `NEWEST`. |
| `ProductService.createProduct/updateProduct/deactivateProduct` | فقط ادمین (`assertAdmin`). ایجاد: `Product.create(draft)` با `active = true`. غیرفعال‌سازی محصول را از کاتالوگ و سبد پنهان می‌کند ولی `OrderItem`های قبلی دست‌نخورده می‌مانند. |
| `ProductService.getProductDetails` | فقط محصول **فعال**؛ در غیر این صورت `EntityNotFoundException`. |
| `CartService` | سبد هر کاربر هنگام نیاز ساخته می‌شود (lazy). عملیات افزودن/تغییر/حذف را به `Cart` می‌سپارد؛ افزودن ابتدا فعال بودن محصول را می‌سنجد. |
| `OrderService.placeOrder(user, addressId)` | آدرس باید متعلق به کاربر باشد (`AccessDeniedException`)، سپس `Order.place`. سبد خالی نمی‌شود و موجودی کسر نمی‌شود. |
| `OrderService.getOrderDetails` | سفارش دیگری فقط برای ادمین قابل مشاهده است. |
| `OrderService.getAllOrders/getOrdersByStatus/getOrderForAdmin` | فقط ادمین؛ جدیدترین اول. |
| `OrderService.hasPurchased(user, productId)` | درست اگر یکی از سفارش‌های **PAID** کاربر آن محصول را داشته باشد. |

### CD-13 — پرداخت، موجودی، نقد و Gateway

![CD-13](diagrams/img/cd-13-services-payment-inventory-review.svg)

| کلاس | قاعده / رفتار |
|---|---|
| `PaymentGateway` | رابط با یک متد `charge(Money, CardDetails) : GatewayResult`؛ **تنها «رابط» واقعی** در کد (نقطه توسعه). |
| `SimulatedPaymentGateway` | شماره کارت به `0000` ختم شود: رد شده (`"Card declined by simulated gateway"`). به `9999` ختم شود: موفق ولی مبلغ پرداختی = مبلغ + ۱٫۰۰ (برای شبیه‌سازی عدم‌تطابق). در غیر این صورت موفق با مبلغ دقیق. |
| `GatewayResult` | `record(boolean successful, String reference, Money paidAmount, String failureReason)`. |
| `PaymentService.payOrder` | سفارش باید وجود داشته باشد، متعلق به کاربر و در `PENDING_PAYMENT` باشد؛ `Payment.start` → `gateway.charge` → `confirmPayment`. |
| `PaymentService.confirmPayment` | ترتیب: غیر-`PENDING` → `InvalidOperationException`؛ ناموفق → `markFailed`؛ عدم‌تطابق مبلغ → `markFailed("Amount mismatch")`؛ `InsufficientStockException` هنگام کسر موجودی → `markFailed("Out of stock")`؛ در غیر این صورت `markSuccessful`، `order.markAsPaid` و `cartService.clearCart`. |
| `InventoryService` | `getInventoryOverview`، `adjustStock` و `getLogsOf` فقط ادمین (`requireAdmin`). `adjustStock` تغییر دستی با `StockChange.manual` و ثبت `InventoryLog`. `deductStockForOrder` (فراخوانی داخلی از `PaymentService`، بدون بررسی ادمین) برای هر قلم موجودی را کم، `salesCount` را زیاد و لاگ `ORDER_PAID` ثبت می‌کند (کاربر ثبت‌کننده = مشتری سفارش). |
| `ReviewService.addReview` | بخش ۵ (AD-8): خرید قبلی، نقد تکراری، اعتبارسنجی محتوا، ثبت و به‌روزرسانی امتیاز محصول. |

### CD-14 — زیرساخت CLI

![CD-14](diagrams/img/cd-14-cli-infrastructure.svg)

| کلاس | نقش |
|---|---|
| `MainMenu` | حلقه اصلی؛ منو را بر اساس نقش (مهمان / مشتری / ادمین) انتخاب می‌کند و `DomainException` را می‌گیرد. |
| `SessionContext` | نگه‌دارنده نشست جاری: `startSession`، `endSession`، `getCurrentUser`، `isLoggedIn`، `requireUser` (بدون ورود `AuthenticationException`). |
| `ConsoleIO` | بسته‌بندی `Scanner`: `readLine`، `readInt`، `readDecimal`، `readConfirmation`، `printLine/printError/printHeader`. |
| `ConsoleFormatter` | تبدیل entityها به متن: `formatProductRow`، `formatProductDetails`، `formatCart`، `formatOrder`، `formatProfile`، `formatAddress`، `formatInventory`، `formatReview`. |
| `CliMessages` | ثابت‌های متنی مشترک (`ERROR_PREFIX`، `INVALID_INTEGER`، `INVALID_MENU_CHOICE`، `APP_TITLE` و ...). |

### CD-15 — منوهای CLI و سرویس‌های مورد استفاده

![CD-15](diagrams/img/cd-15-cli-menus.svg)

| منو | سرویس‌های تزریق‌شده |
|---|---|
| `AuthMenu` | `AuthService`، `UserService` |
| `ProfileMenu` | `UserService`، `AddressService` |
| `CatalogMenu` | `ProductService`، `CategoryService`، `ReviewService` |
| `CartMenu` | `CartService` |
| `OrderMenu` | `OrderService`، `PaymentService`، `AddressService` |
| `AdminMenu` | `ProductService`، `InventoryService`، `OrderService`، `CategoryService` |

### CD-16 — Bootstrap

![CD-16](diagrams/img/cd-16-bootstrap.svg)

| کلاس | نقش |
|---|---|
| `Main` | سازنده خصوصی؛ `main()` ترتیب راه‌اندازی را اجرا می‌کند (AD-1). |
| `AppContext` | `create()` ترتیب ساخت: `PasswordHasher` ← `UserService` ← `AuthService`؛ `AddressService`؛ `CategoryService` ← `ProductService` ← `CartService` ← `OrderService`؛ `InventoryService`؛ `SimulatedPaymentGateway` ← `PaymentService`؛ `ReviewService`. فقط سرویس‌ها را getter می‌دهد (`PasswordHasher` بیرون داده نمی‌شود). |
| `DataSeeder` | `seed(context)`: ادمین `admin@shop.com` / `Admin@123`؛ دسته‌ها Electronics، Books، Home؛ محصولات Wireless Headphones (۱۲۹٫۹۹، موجودی ۲۵، برند SoundMax)، USB-C Charger (۳۹٫۹۰، ۵۰، Powerly)، Clean Code (۳۴٫۵۰، ۴۰)، Desk Lamp (۲۴٫۰۰، ۳۰). |

---

## ۴. نمودارهای شیء (Object Diagram)

نمودارهای شیء **تصویر لحظه‌ای از حافظه در حین اجرا** هستند. سه سناریوی پیوسته (S1 تا S3) از یک مسیر استفاده واقعی انتخاب شده‌اند تا هر نمودار ادامه قبلی باشد، و OD-1 سیم‌کشی زمان اجراست.

### OD-1 — گراف اشیاء `AppContext` (سیم‌کشی زمان اجرا)

![OD-1](diagrams/img/od-01-runtime-wiring.svg)

نمونه‌های واقعی هر سرویس و ارجاع‌های بین آن‌ها در لحظه‌ای پس از S2 (۲ کاربر، ۳ دسته، ۴ محصول، ۱ سبد، ۱ سفارش، ۲ پرداخت، ۲ لاگ موجودی، ۱ نقد). همان یک نمونه `ProductService` توسط `CartService`، `InventoryService` و `ReviewService` **مشترک** است؛ برای همین تغییر موجودی در یک سرویس بلافاصله در دیگری دیده می‌شود.

### OD-2 — S1: ثبت سفارش و پرداخت ناموفق

![OD-2](diagrams/img/od-02-checkout-failed-payment.svg)

مشتری `Sara Ahmadi` (`sara@example.com`، `09121234567`) با آدرس «Home / Tehran» وارد شده و سه واحد کالا (۲ هدفون و ۱ شارژر) در سبد دارد. سفارش با جمع **۲۹۹٫۸۸** در وضعیت `PENDING_PAYMENT` ثبت شده است؛ شامل دو `OrderItem` و یک `ShippingAddress` (snapshot). اولین پرداخت با کارتی که به `0000` ختم می‌شود **FAILED** با دلیل `"Card declined by simulated gateway"` است. موجودی هنوز تغییر نکرده (هدفون ۲۵، شارژر ۵۰) و سبد دست‌نخورده است.

### OD-3 — S2: پرداخت موفق و نقد

![OD-3](diagrams/img/od-03-paid-order-review.svg)

پرداخت دوم **SUCCESSFUL** می‌شود. اثرها: سفارش `PAID`؛ سبد خالی؛ موجودی هدفون ۲۵→۲۳ (`salesCount = 2`) و شارژر ۵۰→۴۹ (`salesCount = 1`)؛ دو `InventoryLog` با دلیل `ORDER_PAID` و `changedBy = sara`؛ سپس نقد با امتیاز ۵ و متن «Great sound quality» ثبت شده و `ratingSum = 5`، `ratingCount = 1` شده است.

### OD-4 — S3: ادمین و امنیت

![OD-4](diagrams/img/od-04-admin-security.svg)

ادمین وارد شده (نشست جدا)، موجودی هدفون را دستی +۱۰ کرده (۲۳→۳۳، `MANUAL_ADJUSTMENT`) و محصول «Clean Code» را غیرفعال کرده (موجودی ۴۰ حفظ می‌شود). همچنین یک `PasswordResetToken` استفاده‌نشده برای sara وجود دارد.

---

## ۵. نمودارهای فعالیت (Activity Diagram)

هر نمودار یک سناریوی کامل را از ورود تا خروج دنبال می‌کند. شرط‌ها (guard) در نمودار گروه‌بندی شده‌اند تا خوانا بماند؛ جدول زیر هر نمودار، شرط‌ها و خطاهای کامل را به‌صورت تفکیک‌شده می‌آورد.

### AD-1 — راه‌اندازی و حلقه منوی اصلی

![AD-1](diagrams/img/ad-01-startup-main-loop.svg)

ترتیب: `AppContext.create()` ← `DataSeeder.seed` ← ساخت `ConsoleIO`، `SessionContext`، `ConsoleFormatter` و شش منو ← `MainMenu.run()`.

| شرط | نتیجه |
|---|---|
| وارد نشده | منوی مهمان: ثبت‌نام/ورود/بازیابی، مرور کاتالوگ، خروج |
| `role == ADMIN` | منوی ادمین: ابزار ادمین، کاتالوگ، پروفایل، خروج از حساب، خروج |
| `role == CUSTOMER` | منوی مشتری: کاتالوگ، سبد، سفارش‌ها، پروفایل، خروج از حساب، خروج |
| انتخاب `0` | پایان حلقه و چاپ «Goodbye.» |
| گزینه نامعتبر | چاپ «Error: Invalid menu choice.» و ادامه حلقه |
| `DomainException` از هر منو | توسط `MainMenu.run()` گرفته و با `io.printError` چاپ می‌شود؛ برنامه ادامه می‌دهد |

### AD-2 — ثبت‌نام، ورود و خروج

![AD-2](diagrams/img/ad-02-authentication.svg)

| مرحله | شرط | خطا |
|---|---|---|
| ثبت‌نام | رمز ≥ ۸ نویسه؛ ایمیل/تلفن در قالب درست؛ حداقل یکی از آن دو؛ استفاده نشده توسط کاربر دیگر | `ValidationException` / `DuplicateEntityException` |
| ورود | کاربر با ایمیل (بدون حساسیت به حروف) یا تلفن پیدا شود و رمز با هش ذخیره‌شده مطابقت کند | `AuthenticationException("Invalid credentials")` برای هر دو حالت |
| خروج | `AuthService.logout(session)` زمان پایان نشست را ثبت و `SessionContext.endSession()` | — |

### AD-3 — بازیابی رمز عبور

![AD-3](diagrams/img/ad-03-password-recovery.svg)

| گام | شرط | خطا |
|---|---|---|
| ۱: درخواست توکن | شناسه غیرخالی و حساب موجود | `ValidationException` / `EntityNotFoundException` |
| ۱: صدور | `PasswordResetToken.issueFor(user)`؛ UUID تصادفی، انقضا ۳۰ دقیقه بعد، `used = false`؛ توکن روی کنسول چاپ می‌شود (در دمو ایمیل نمی‌شود) | — |
| ۲: رمز جدید | توکن غیرخالی، رمز ≥ ۸ نویسه، توکن موجود | `ValidationException` / `EntityNotFoundException` |
| ۲: قابل‌استفاده | `isUsable(now)`: نه استفاده‌شده، نه منقضی | `InvalidOperationException("Reset token is expired or already used")` |
| ۲: اعمال | رمز جدید هش و جایگزین می‌شود؛ `token.markUsed()` | — |

### AD-4 — مرور کاتالوگ، جست‌وجو، فیلتر و مرتب‌سازی

![AD-4](diagrams/img/ad-04-catalog-search.svg)

| مورد | شرط | خطا |
|---|---|---|
| فهرست | محصولات با `active = true` | — |
| جزئیات | محصول موجود و فعال؛ سپس نقدهای محصول با «نام کوچک: n/5: متن» | `EntityNotFoundException` |
| جست‌وجو | کلیدواژه ≤ ۱۰۰ نویسه؛ تطبیق نام/توضیح/برند؛ مرتب‌سازی `NEWEST` | `ValidationException` |
| فیلتر و مرتب‌سازی | `minPrice ≤ maxPrice` و امتیاز ۱ تا ۵؛ مرتب‌سازی یکی از ۵ گزینه (پیش‌فرض `NEWEST`) | `ValidationException` |
| مرور دسته‌ها | دسته موجود باشد | `EntityNotFoundException` |
| افزودن نقد | ادامه در AD-8 | — |

### AD-5 — مدیریت سبد خرید

![AD-5](diagrams/img/ad-05-cart-management.svg)

(سبد فقط از منوی مشتری/ادمین وارد‌شده در دسترس است، پس شاخه «کاربر وارد نشده» در این نمودار وجود ندارد.)

| عملیات | شرط‌ها (به ترتیب بررسی) | خطا |
|---|---|---|
| افزودن | محصول موجود و فعال | `EntityNotFoundException` |
| | `quantity ≥ 1` و محصول قابل‌خرید | `ValidationException` |
| | موجودی ≥ «مقدار فعلی خط + مقدار جدید» | `InsufficientStockException` |
| | خط موجود → `increaseQuantity`؛ وگرنه `CartItem` جدید | — |
| تغییر تعداد | خط موجود و `newQuantity ≥ 1` | `ValidationException` |
| | موجودی ≥ `newQuantity` | `InsufficientStockException` |
| حذف | خط موجود | `ValidationException` |
| پاک‌سازی | `Cart.clear()` | — |

### AD-6 — ثبت سفارش (Checkout)

![AD-6](diagrams/img/ad-06-checkout.svg)

| گام | شرط | خطا |
|---|---|---|
| ۱ | کاربر حداقل یک آدرس داشته باشد | چاپ «Error: Add an address before checkout.» |
| ۲ | آدرس انتخابی متعلق به کاربر باشد | `AccessDeniedException` |
| ۳ | سبد خالی نباشد | `ValidationException("Cannot place order with an empty cart")` |
| ۴ (برای هر خط) | محصول قابل‌خرید و موجودی ≥ تعداد | `ValidationException` |
| ۵ | ساخت `OrderItem` (snapshot) و جمع‌زدن مبلغ؛ ساخت `Order` با `PENDING_PAYMENT` و `ShippingAddress` | — |

نکته مهم: در این مرحله **سبد خالی نمی‌شود و موجودی کسر نمی‌شود**؛ هر دو فقط پس از پرداخت موفق (AD-7) رخ می‌دهند.

### AD-7 — پرداخت سفارش

![AD-7](diagrams/img/ad-07-payment.svg)

چهار مسیر (swimlane): مشتری/`OrderMenu`، `PaymentService`، `SimulatedPaymentGateway`، `InventoryService`.

| گام | شرط | نتیجه |
|---|---|---|
| پیش‌شرط‌ها | سفارش موجود، متعلق به کاربر و `PENDING_PAYMENT` | وگرنه `EntityNotFoundException` / `AccessDeniedException` / `InvalidOperationException` |
| ایجاد پرداخت | `Payment.start(order)` وضعیت `PENDING` | ذخیره در `paymentsById` |
| درگاه | کارت پایان `0000`: رد؛ پایان `9999`: موفق با مبلغ +۱٫۰۰؛ غیر این‌ها: موفق | `GatewayResult` |
| تأیید | نتیجه ناموفق | `markFailed(reason)` → `FAILED` |
| تأیید | مبلغ پرداختی ≠ مبلغ سفارش | `markFailed("Amount mismatch")` → `FAILED` |
| کسر موجودی | `InsufficientStockException` در هر خط | `markFailed("Out of stock")` → `FAILED` |
| موفقیت | همه شرط‌ها برقرار | `markSuccessful`، `order.markAsPaid` (`PENDING_PAYMENT → PAID`)، `clearCart` |
| پایان | پرداخت موفق/ناموفق | چاپ «Payment successful.» یا «Payment failed: <reason>»؛ در شکست سفارش `PENDING_PAYMENT` می‌ماند و قابل پرداخت مجدد است |

اطلاعات کارت (`CardDetails`) فقط آرگومان موقت است و در هیچ entity‌ای ذخیره نمی‌شود.

### AD-8 — ثبت نقد برای محصول

![AD-8](diagrams/img/ad-08-review.svg)

| شرط (به ترتیب) | خطا |
|---|---|
| کاربر وارد شده باشد (`requireUser`) | `AuthenticationException("Please log in first.")` |
| `OrderService.hasPurchased`: سفارش **PAID** حاوی محصول | `InvalidOperationException` («has not purchased product») |
| کاربر قبلاً برای این محصول نقد ننوشته باشد | `DuplicateEntityException` |
| امتیاز ۱ تا ۵؛ متن غیرخالی و ≤ ۵۰۰ نویسه | `ValidationException` |
| نتیجه | `Review.create` و ذخیره؛ `product.recordRating(rating)` |

بعداً `getAuthorDisplayName()` فقط نام کوچک نویسنده را نشان می‌دهد (یا `"Customer"`).

### AD-9 — موجودی: نمای کلی و تنظیم دستی (ادمین)

![AD-9](diagrams/img/ad-09-admin-inventory.svg)

| عملیات | شرط‌ها | خطا |
|---|---|---|
| نمای کلی | کاربر ادمین باشد؛ همه محصولات (فعال یا نه) به ترتیب نام | `AccessDeniedException` |
| تنظیم موجودی | ادمین؛ محصول موجود؛ `quantityChange ≠ 0` | `AccessDeniedException` / `EntityNotFoundException` / `ValidationException` |
| | `stock + change ≥ 0` | `InsufficientStockException` |
| ثبت لاگ | `InventoryLog.of(product, admin, change)` با `quantityAfter` = موجودی جدید | — |
| تاریخچه | `getLogsOf(admin, productId)`: زمان، قبل → بعد، دلیل | — |

### AD-10 — مدیریت محصول (ایجاد، ویرایش، غیرفعال‌سازی)

![AD-10](diagrams/img/ad-10-admin-products.svg)

| عملیات | شرط‌ها | خطا |
|---|---|---|
| ایجاد/ویرایش | ادمین بودن | `AccessDeniedException` |
| | ویرایش: محصول موجود؛ دسته موجود؛ قیمت ≥ ۰؛ نام غیرخالی؛ موجودی ≥ ۰ | `EntityNotFoundException` / `ValidationException` |
| ایجاد | `Product.create(draft)` با `active = true`، `salesCount = 0`، بدون امتیاز | — |
| ویرایش | `product.update(draft)` | — |
| غیرفعال‌سازی | ادمین و محصول موجود؛ `product.deactivate()` | `AccessDeniedException` / `EntityNotFoundException` |

### AD-11 — سفارش‌ها: تاریخچه مشتری و مدیریت ادمین

![AD-11](diagrams/img/ad-11-orders.svg)

| نقش | عملیات | شرط‌ها / خطا |
|---|---|---|
| مشتری | فهرست سفارش‌ها | فقط سفارش‌های خودش، جدیدترین اول |
| مشتری | جزئیات | سفارش ناموجود: `EntityNotFoundException`؛ سفارش دیگری (و غیرادمین): `AccessDeniedException` |
| ادمین | همه سفارش‌ها / بر اساس وضعیت | فقط ادمین (`AccessDeniedException`) |
| ادمین | جزئیات | سفارش ناموجود: `EntityNotFoundException` |
| ادمین | گزینه نامعتبر | چاپ «Error: Invalid menu choice.» |

### AD-12 — پروفایل و آدرس‌ها

![AD-12](diagrams/img/ad-12-profile-addresses.svg)

| عملیات | شرط‌ها / خطا |
|---|---|
| مشاهده پروفایل | چاپ مشخصات و همه آدرس‌ها |
| ویرایش پروفایل | ایمیل و تلفن هر دو خالی → `ValidationException("Email or phone is required")`؛ ایمیل/تلفن در اختیار دیگری → `DuplicateEntityException` |
| افزودن آدرس | فیلد خالی، تلفن یا کد پستی نامعتبر (`[0-9]{5,10}`) → `ValidationException`؛ اولین آدرس پیش‌فرض می‌شود |
| ویرایش آدرس | مالکیت نادرست → `AccessDeniedException`؛ `applyChanges` (شناسه و پرچم پیش‌فرض ثابت) |
| حذف آدرس | مالکیت نادرست → `AccessDeniedException`؛ اگر پیش‌فرض بود و آدرسی مانده باشد، اولین آدرس باقی‌مانده پیش‌فرض می‌شود |
| پیش‌فرض کردن | مالکیت نادرست → `AccessDeniedException`؛ بقیه آدرس‌ها از حالت پیش‌فرض خارج می‌شوند |

---

## ۶. نمودارهای کامپوننت (Component Diagram)

### CO-1 — زیرسیستم‌ها و رابط‌ها

![CO-1](diagrams/img/co-01-subsystems.svg)

| کامپوننت | محتوا | رابط ارائه‌شده (provided) | وابستگی‌ها |
|---|---|---|---|
| Bootstrap | `Main`، `AppContext`، `DataSeeder` | — | همه کامپوننت‌ها را می‌سازد (`«create»`) |
| Console UI | ۶ منو، `MainMenu`، `ConsoleIO`، `ConsoleFormatter`، `CliMessages`، `SessionContext` | — | Use-case API، Domain Model، Request DTOs، JRE (stdin/stdout) |
| Application Services | ۱۰ سرویس + `PasswordHasher` | **Use-case API** (متدهای عمومی سرویس‌ها) | `PaymentGateway`، Domain Model، Request DTOs، JRE |
| Payment Gateway | `PaymentGateway`، `SimulatedPaymentGateway`، `GatewayResult` | **`PaymentGateway`** | Domain Model، Request DTOs |
| Request DTOs | ۵ کلاس درخواست | — | — |
| Domain Model | ۱۲ entity، ۱۰ value object، ۵ enum، ۹ exception | — | — |
| JUnit 5 test suite | ۹ کلاس تست (۳۱ تست) | — | Bootstrap، Console UI |

نکته: `Application Services` رابط `PaymentGateway` را **می‌خواهد** (required) و `Payment Gateway` آن را **ارائه می‌دهد**؛ بنابراین تعویض درگاه شبیه‌سازی‌شده با درگاه واقعی بدون تغییر در سرویس‌ها ممکن است.

### CO-2 — کامپوننت‌های سطح سرویس

![CO-2](diagrams/img/co-02-services.svg)

هر سرویس یک کامپوننت است و مخزن درون‌حافظه خودش را دارد (استوانه‌ها). پیکان‌ها همان constructor injection در `AppContext` هستند و «Console menus» به ۱۰ سرویس وابسته است. تنها lollipop واقعی `PaymentGateway` است (`SimulatedPaymentGateway` ارائه‌دهنده، `PaymentService` مصرف‌کننده).

---

## ۷. نمودارهای استقرار (Deployment Diagram)

### DD-1 — استقرار در زمان اجرا

![DD-1](diagrams/img/dd-01-runtime-deployment.svg)

سیستم **یک فرایند روی یک ماشین** است:

| گره | توضیح |
|---|---|
| User workstation | رایانه کاربر (Windows / macOS / Linux) |
| Terminal / console | ورودی/خروجی متنی؛ ارتباط با JVM از طریق `System.in` و `System.out` |
| JVM (JDK 17+) | فرایند `org.example.Main` شامل کلاس‌های کامپایل‌شده (`target/classes`)، heap (مخزن‌های درون‌حافظه) و `SimulatedPaymentGateway` درون‌فرایندی |
| Maven 3.8+ (اختیاری) | راه‌اندازی با `mvn -q exec:java` (با `exec-maven-plugin`، `mainClass = org.example.Main`) یا مستقیم با `java -cp target/classes org.example.Main` |

در ابر «خارج از سیستم» عمداً نشان داده شده که **پایگاه داده، وب‌سرور و سرویس پرداخت واقعی وجود ندارند**؛ همه داده‌ها با پایان برنامه از بین می‌روند.

### DD-2 — استقرار محیط ساخت، تست و کنترل کیفیت

![DD-2](diagrams/img/dd-02-build-deployment.svg)

| بخش | توضیح |
|---|---|
| Source tree | `src/main/java` (۶۹ فایل)، `src/test/java` (۹ کلاس)، `pom.xml`، `checkstyle.xml`، `checkstyle-suppressions.xml`، `Domain_Model.md` |
| Maven + JDK 17 | `maven-compiler-plugin 3.13.0` (release 17)، `maven-surefire-plugin 3.2.5` با JUnit Jupiter 5.10.2، `maven-checkstyle-plugin 3.4.0` (Checkstyle 10.17.0)، `exec-maven-plugin 3.3.0` |
| `target/` | `classes/`، `test-classes/`، `surefire-reports/` (۳۱ تست)، `checkstyle-result.xml` |
| `~/.m2/repository` | کش محلی؛ فقط یک بار از Maven Central (HTTPS) دانلود می‌شود |
| اسکریپت‌های کمکی | `scripts/full-signature-audit.py` (تطبیق `Domain_Model.md` با کد)، `proof-rules.ps1`، `consistency-audit.ps1`، `run-cli-smoke.py` |

---

## ۸. سازگاری بین نمودارها

جدول زیر نشان می‌دهد هر مفهوم اصلی در همه نمودارها یکسان ظاهر شده است.

| مفهوم | Class | Object | Activity | Component | Deployment |
|---|---|---|---|---|---|
| ۱۰ سرویس + `PasswordHasher` | CD-10 تا CD-13 | OD-1 (نمونه‌ها) | AD-2 تا AD-12 (فراخوانی‌ها) و lane های AD-7 | CO-2 (۱۲ کامپوننت سرویس/gateway) | DD-1 (کلاس‌های JVM) |
| مخزن‌های درون‌حافظه | CD-10 (فیلدهای `Map`/`List`) | OD-1 | همه عملیات ذخیره | CO-2 (استوانه‌ها) | DD-1 (heap) |
| `PaymentGateway` | CD-13 | OD-1 | مسیر AD-7 | CO-1، CO-2 (lollipop) | DD-1 (درون‌فرایندی) |
| `SimulatedPaymentGateway` (`0000`/`9999`) | CD-13 | OD-2 (پرداخت FAILED) | AD-7 | CO-2 | DD-1 |
| ماشین حالت `Order` | CD-5، CD-9 | OD-2 → OD-3 | AD-6، AD-7 | — | — |
| ماشین حالت `Payment` | CD-5، CD-9 | OD-2 (FAILED)، OD-3 (SUCCESSFUL) | AD-7 | — | — |
| `OrderItem`/`ShippingAddress` (snapshot) | CD-8 | OD-2 | AD-6 | — | — |
| کسر موجودی و `InventoryLog` | CD-6، CD-13 | OD-3، OD-4 | AD-7، AD-9 | — | — |
| ۶ منوی CLI | CD-14، CD-15 | — | AD-1 و همه | CO-1 (Console UI) | DD-1 (Terminal) |
| `AppContext` و ترتیب ساخت | CD-16 | OD-1 | AD-1 | CO-1 (Bootstrap) | DD-1 |
| لایه‌بندی (`cli → service → model`) | CD-1 | — | — | CO-1 | — |
| دسترسی ادمین (`assertAdmin` / `requireAdmin`) | CD-3، CD-12، CD-13 | OD-4 | AD-9، AD-10، AD-11 | — | — |
| ابزار ساخت/تست | — | — | — | CO-1 (JUnit 5) | DD-2 |

---

## ۹. راستی‌آزمایی نمودارها با کد

اسکریپت `docs/tools/verify_diagrams.py` (فقط Python 3 استاندارد) نمودارها را با سورس Java مقایسه می‌کند:

1. **انواع:** هر کلاس/رابط/enum کد (۷۲ مورد با Builderهای تودرتو) در نمودارهای کلاس هست و برعکس.
2. **اعضا:** نام متدهای عمومی (و سازنده‌های رسم‌شده) هر نوع با نمودار یکی است؛ getterها با فیلدهای رسم‌شده معادل‌اند.
3. **وابستگی سرویس‌ها:** پارامترهای سازنده سرویس‌ها = پیکان‌های CD-10 = پیکان‌های CO-2.
4. **وابستگی منوها:** سرویس‌های تزریق‌شده به هر منو = CD-15 و CO-2.
5. **لایه‌بندی:** هیچ `import` ممنوعی (`model → service/cli` یا `service → cli`) وجود ندارد.
6. **خروجی‌ها:** برای هر `.puml` فایل `.svg` و `.png` ساخته شده و خطای نحوی ندارد.
7. **نمودارهای شیء:** هر نمونه به کلاسی موجود اشاره دارد.

اجرا:

```powershell
python docs\tools\verify_diagrams.py
```

نتیجه آخرین اجرا: `OK - diagrams are consistent with the code.`

---

## ۱۰. نکات مشاهده‌شده در کد (در حین مدل‌سازی)

این موارد تغییری در کد ایجاد نکرده‌اند و فقط برای شفافیت ثبت شده‌اند:

1. **کسر غیراتمی موجودی:** `InventoryService.deductStockForOrder` اقلام را یکی‌یکی کسر می‌کند. اگر قلم دوم `InsufficientStockException` بدهد، قلم اول قبلاً کسر و لاگ شده است. (پرداخت `FAILED` با دلیل `"Out of stock"` ثبت می‌شود ولی کسر قلم‌های قبلی برگردانده نمی‌شود.)
2. **پرداخت `PENDING` معلق:** اگر `gateway.charge` خودش `ValidationException` پرتاب کند، `confirmPayment` اجرا نمی‌شود و `Payment` ساخته‌شده در وضعیت `PENDING` می‌ماند.
3. **جهت ناوبری `Cart ↔ User`:** در کد، `Cart` به `User` اشاره می‌کند و `User` فیلد سبد ندارد؛ سبدها در `CartService.cartsByUserId` نگهداری می‌شوند. نمودارها همین را نشان می‌دهند.
4. **نوع خطای کمبود موجودی:** `Cart.addProduct/changeQuantity` برای کمبود موجودی `InsufficientStockException` می‌دهد، ولی `Order.place` برای همان وضعیت `ValidationException`. در AD-5 و AD-6 هر دو دقیقاً همان‌طور که در کد هستند رسم شده‌اند.
5. **توکن بازیابی رمز:** در دمو روی کنسول چاپ می‌شود (ارسال ایمیل وجود ندارد).

---

## ۱۱. بازسازی نمودارها و گزارش

```powershell
# رندر همه نمودارها (SVG و PNG) از docs/diagrams/src به docs/diagrams/img
powershell -NoProfile -File docs\tools\render-diagrams.ps1

# فقط یک گروه، مثلاً دیاگرام‌های کلاس
powershell -NoProfile -File docs\tools\render-diagrams.ps1 -Only cd

# راستی‌آزمایی با کد
python docs\tools\verify_diagrams.py
```

جزئیات ساخت PDF در `docs/README.md` آمده است.
