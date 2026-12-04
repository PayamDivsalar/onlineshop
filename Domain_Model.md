# مدل دامنه (Domain Model) — فروشگاه آنلاین

**پیام دیوسالار — ۴۰۲۱۳۰۱۲ · فاز ۱، بخش دوم، گام اول**

> همه‌ی نام‌ها (کلاس، فیلد، متد، enum) همان نام‌هایی‌اند که در کد جاوا باید عیناً استفاده شوند.
> قرارداد: Entityها با `id: String` (UUID) و برابری بر پایه‌ی `id`؛ Value Objectها **immutable**، `final`، با `equals/hashCode` و دسترسی با `getX()`.

---

## ۱. معماری و لایه‌بندی

| لایه | پکیج | مسئولیت | وابستگی مجاز |
|---|---|---|---|
| Model | `org.example.model` (+ `valueobject`, `enums`, `exception`) | Entity، Value Object، قوانین دامنه | هیچ |
| Service | `org.example.service` (+ `request`, `gateway`) | هماهنگی Use Caseها؛ **ذخیره‌سازی درون‌حافظه** (`Map`/`List` داخل هر سرویس) | Model |
| CLI | `org.example.cli` | ورودی/خروجی ترمینال | Service، Model |
| Main | `org.example` | راه‌اندازی و اتصال اجزا | همه |

```mermaid
flowchart LR
  Main --> CLI --> Service --> Model
  Main --> Service
```

---

## ۲. تفکیک مفاهیم دامنه

| نوع | مفاهیم |
|---|---|
| **Entity** | `User`, `Address`, `Category`, `Product`, `Cart`, `CartItem`, `Order`, `Payment`, `Review`, `InventoryLog`, `PasswordResetToken`, `UserSession` |
| **Value Object** | `Money`, `Email`, `PhoneNumber`, `Rating`, `ShippingAddress`, `OrderItem`, `ProductFilter`, `ProductDraft`, `ReviewContent`, `StockChange` |
| **Enum** | `UserRole`, `OrderStatus`, `PaymentStatus`, `SortOption`, `StockChangeReason` |
| **Exception** | `DomainException` ← `ValidationException`, `EntityNotFoundException`, `DuplicateEntityException`, `AuthenticationException`, `AccessDeniedException`, `InsufficientStockException`, `InvalidOperationException` ← `PaymentAmountMismatchException` |

**دلیل Value Object بودن:** `OrderItem` و `ShippingAddress` نسخه‌ی ثابتِ لحظه‌ی خرید هستند (ویرایش بعدیِ قیمت یا آدرس نباید سفارش قدیمی را عوض کند). `Money`, `Email`, `PhoneNumber`, `Rating` هویت ندارند و فقط مقدارند.

---

## ۳. ارتباطات و تعدد (Multiplicity)

```mermaid
classDiagram
  User "1" *-- "0..*" Address : addresses
  User "1" --> "0..1" Cart : owns
  Cart "1" *-- "0..*" CartItem : items
  CartItem "*" --> "1" Product
  Category "1" <-- "0..*" Product : category
  User "1" <-- "0..*" Order : customer
  Order "1" *-- "1..*" OrderItem : items
  Order "1" *-- "1" ShippingAddress
  Payment "*" --> "1" Order
  Review "*" --> "1" Product
  Review "*" --> "1" User : author
  InventoryLog "*" --> "1" Product
  InventoryLog "*" --> "1" User : changedBy
  PasswordResetToken "*" --> "1" User
  UserSession "*" --> "1" User
```

| رابطه | نوع | جهت | تعدد |
|---|---|---|---|
| User ◆ Address | Composition | User → Address | 1 : 0..* |
| User → Cart | Association | User → Cart | 1 : 0..1 |
| Cart ◆ CartItem | Composition | Cart → CartItem | 1 : 0..* |
| CartItem → Product | Association | CartItem → Product | * : 1 |
| Product → Category | Association | Product → Category | * : 1 |
| Order → User (customer) | Association | Order → User | * : 1 |
| Order ◆ OrderItem / ShippingAddress | Composition | Order → اجزا | 1 : 1..* و 1 : 1 |
| Payment → Order | Association | Payment → Order | * : 1 |
| Review → Product / User | Association | Review → هر دو | * : 1 |
| InventoryLog → Product / User | Association | InventoryLog → هر دو | * : 1 |
| PasswordResetToken, UserSession → User | Association | → User | * : 1 |

---

## ۴. لایه‌ی Model — جزئیات کامل

### ۴.۱ Enumها
```text
UserRole:          CUSTOMER, ADMIN
OrderStatus:       PENDING_PAYMENT, PAID
PaymentStatus:     PENDING, SUCCESSFUL, FAILED
SortOption:        CHEAPEST, MOST_EXPENSIVE, NEWEST, MOST_POPULAR, HIGHEST_RATED
StockChangeReason: MANUAL_ADJUSTMENT, ORDER_PAID
```

### ۴.۲ Value Objectها (`org.example.model.valueobject`)
```text
«VO» Money  implements Comparable<Money>
 - amount: BigDecimal                                  (غیرمنفی، scale=2)
 + static of(amount: BigDecimal): Money
 + static of(amount: String): Money
 + static zero(): Money
 + add(other: Money): Money
 + multiply(factor: int): Money
 + isGreaterThan(other: Money): boolean
 + isZero(): boolean
 + compareTo(other: Money): int
 + getAmount(): BigDecimal

«VO» Email
 - value: String                                        (قالب معتبر، lowercase)
 + static of(value: String): Email
 + getValue(): String

«VO» PhoneNumber
 - value: String                                        (regex: ^\+?[0-9]{10,15}$)
 + static of(value: String): PhoneNumber
 + getValue(): String

«VO» Rating
 + static MIN_VALUE: int = 1;  + static MAX_VALUE: int = 5
 - value: int
 + static of(value: int): Rating
 + getValue(): int

«VO» ShippingAddress
 - recipientName: String, phone: PhoneNumber, country: String, city: String, street: String, postalCode: String
 + static from(address: Address): ShippingAddress
 + getRecipientName(): String ... getPostalCode(): String      (getter برای همه‌ی فیلدها)

«VO» OrderItem
 - productId: String, productName: String, unitPrice: Money, quantity: int
 + static from(cartItem: CartItem): OrderItem
 + getSubtotal(): Money
 + getProductId(): String ... getQuantity(): int

«VO» ProductFilter                                       (ساخت با Builder)
 - categoryId: String, minPrice: Money, maxPrice: Money, brand: String, minRating: Rating, inStockOnly: boolean
 + static builder(): ProductFilter.Builder
 + static none(): ProductFilter
 + matches(product: Product): boolean
 + getters
 Builder: categoryId(String), minPrice(Money), maxPrice(Money), brand(String), minRating(Rating),
          onlyInStock(), build(): ProductFilter          (build: minPrice ≤ maxPrice وگرنه ValidationException)

«VO» ProductDraft                                        (ساخت با Builder)
 - name: String, description: String, price: Money, stockQuantity: int,
   category: Category, brand: String, imageUrls: List<String>
 + static builder(): ProductDraft.Builder
 + getters
 Builder: name, description, price, stockQuantity, category, brand, imageUrls, build()
          (name غیرخالی، stockQuantity ≥ 0، category غیر null)

«VO» ReviewContent
 + static MAX_COMMENT_LENGTH: int = 500
 - rating: Rating, comment: String                       (comment غیرخالی و ≤ ۵۰۰)
 + static of(rating: Rating, comment: String): ReviewContent
 + getRating(): Rating;  + getComment(): String

«VO» StockChange
 - quantityChange: int, reason: StockChangeReason       (quantityChange ≠ 0)
 + static manual(quantityChange: int): StockChange
 + static forPaidOrder(quantity: int): StockChange       (مقدار منفی ذخیره می‌شود)
 + getQuantityChange(): int;  + getReason(): StockChangeReason
```

### ۴.۳ Entityها (`org.example.model`)
```text
«Entity» User
 + static MIN_PASSWORD_LENGTH: int = 8
 - id: String, fullName: String, email: Email, phone: PhoneNumber, passwordHash: String,
   role: UserRole, createdAt: LocalDateTime, addresses: List<Address>
 + static registerCustomer(email: Email, phone: PhoneNumber, passwordHash: String): User
 + static createAdmin(email: Email, passwordHash: String): User
 + isAdmin(): boolean
 + assertAdmin(): void                                   (AccessDeniedException)
 + hasIdentifier(identifier: String): boolean            (ایمیل یا موبایل)
 + hasPasswordHash(passwordHash: String): boolean
 + changePasswordHash(newPasswordHash: String): void
 + updateProfile(fullName: String, email: Email, phone: PhoneNumber): void
 + addAddress(address: Address): void
 + removeAddress(addressId: String): void
 + findAddress(addressId: String): Optional<Address>
 + ownsAddress(addressId: String): boolean
 + getDefaultAddress(): Optional<Address>
 + makeDefaultAddress(addressId: String): void
 + getAddresses(): List<Address>                         (unmodifiable)
 + getId(): String;  + getFullName(): String
 + getEmail(): Optional<Email>;  + getPhone(): Optional<PhoneNumber>
 + getPasswordHash(): String;  + getRole(): UserRole;  + getCreatedAt(): LocalDateTime

«Entity» Address                                          (ساخت با Builder)
 - id: String, title: String, recipientName: String, phone: PhoneNumber, country: String,
   city: String, street: String, postalCode: String, defaultAddress: boolean
 + static builder(): Address.Builder
 + applyChanges(source: Address): void                   (همه‌ی فیلدها جز id و پیش‌فرض)
 + markAsDefault(): void;  + unmarkAsDefault(): void;  + isDefaultAddress(): boolean
 + toShippingAddress(): ShippingAddress
 + getters
 Builder: title, recipientName, phone(PhoneNumber), country, city, street, postalCode, build()
          (همه الزامی؛ postalCode فقط رقم ۵ تا ۱۰)

«Entity» Category
 - id: String, name: String, active: boolean
 + Category(name: String)
 + rename(newName: String): void
 + activate(): void;  + deactivate(): void;  + isActive(): boolean
 + getId(), getName()

«Entity» Product
 - id: String, name: String, description: String, price: Money, stockQuantity: int,
   category: Category, brand: String, imageUrls: List<String>, active: boolean,
   createdAt: LocalDateTime, salesCount: int, ratingSum: int, ratingCount: int
 + static create(draft: ProductDraft): Product
 + update(draft: ProductDraft): void
 + activate(): void;  + deactivate(): void;  + isActive(): boolean
 + isPurchasable(): boolean                              (active و stock > 0)
 + hasEnoughStock(quantity: int): boolean
 + adjustStock(quantityChange: int): void                (InsufficientStockException اگر <0 شود)
 + reduceStock(quantity: int): void;  + increaseSalesCount(quantity: int): void
 + recordRating(rating: Rating): void
 + getAverageRating(): double                            (۰ اگر امتیازی نیست)
 + getters (همه‌ی فیلدها، imageUrls unmodifiable)

«Entity» Cart
 - id: String, customer: User, items: List<CartItem>
 + Cart(customer: User)
 + addProduct(product: Product, quantity: int): void     (تعداد ≥1؛ ادغام با ردیف موجود؛ مجموع ≤ موجودی)
 + changeQuantity(productId: String, newQuantity: int): void
 + removeProduct(productId: String): void
 + clear(): void
 + findItem(productId: String): Optional<CartItem>
 + calculateTotal(): Money
 + isEmpty(): boolean;  + isOwnedBy(userId: String): boolean
 + getItems(): List<CartItem> (unmodifiable);  + getId(), getCustomer()

«Entity» CartItem
 - product: Product, quantity: int
 + CartItem(product: Product, quantity: int)
 + increaseQuantity(amount: int): void;  + updateQuantity(newQuantity: int): void
 + getSubtotal(): Money;  + getProduct(), getQuantity()

«Entity» Order
 - id: String, customer: User, items: List<OrderItem>, shippingAddress: ShippingAddress,
   status: OrderStatus, totalAmount: Money, createdAt: LocalDateTime
 + static place(customer: User, cart: Cart, shippingAddress: ShippingAddress): Order
   (سبد خالی ممنوع؛ همه‌ی اقلام purchasable و کافی؛ قیمت‌ها snapshot؛ status=PENDING_PAYMENT)
 + markAsPaid(paidAmount: Money): void                   (PaymentAmountMismatchException / InvalidOperationException)
 + isPaid(): boolean;  + isPendingPayment(): boolean
 + isOwnedBy(userId: String): boolean
 + containsProduct(productId: String): boolean
 + getItems(): List<OrderItem> (unmodifiable)
 + getId(), getCustomer(), getShippingAddress(), getStatus(), getTotalAmount(), getCreatedAt()

«Entity» Payment
 - id: String, order: Order, amount: Money, status: PaymentStatus,
   gatewayReference: String, failureReason: String, createdAt: LocalDateTime, completedAt: LocalDateTime
 + static start(order: Order): Payment                   (فقط برای سفارش PENDING_PAYMENT)
 + markSuccessful(gatewayReference: String): void        (فقط از PENDING)
 + markFailed(failureReason: String): void               (فقط از PENDING)
 + isSuccessful(): boolean;  + isFailed(): boolean;  + isPending(): boolean
 + getId(): String;  + getOrder(): Order;  + getAmount(): Money;  + getStatus(): PaymentStatus
 + getGatewayReference(): Optional<String>
 + getFailureReason(): Optional<String>
 + getCreatedAt(): LocalDateTime
 + getCompletedAt(): Optional<LocalDateTime>

«Entity» Review
 - id: String, product: Product, author: User, content: ReviewContent, createdAt: LocalDateTime
 + static create(product: Product, author: User, content: ReviewContent): Review
 + getAuthorDisplayName(): String                        (فقط نام کوچک؛ بدون ایمیل/موبایل؛ پیش‌فرض «Customer»)
 + getRating(): Rating;  + getComment(): String;  + getId(), getProduct(), getAuthor(), getCreatedAt()

«Entity» InventoryLog
 - id: String, product: Product, changedBy: User, quantityBefore: int,
   quantityAfter: int, change: StockChange, createdAt: LocalDateTime
 + static of(product: Product, changedBy: User, change: StockChange): InventoryLog
   (فراخوانی پس از اعمال تغییر؛ quantityBefore = موجودیِ فعلی − تغییر)
 + getters

«Entity» PasswordResetToken
 + static VALIDITY_MINUTES: int = 30
 - token: String, user: User, expiresAt: LocalDateTime, used: boolean
 + static issueFor(user: User): PasswordResetToken
 + isUsable(now: LocalDateTime): boolean
 + markUsed(): void
 + getToken(), getUser(), getExpiresAt()

«Entity» UserSession
 - id: String, user: User, startedAt: LocalDateTime, endedAt: LocalDateTime
 + static start(user: User): UserSession
 + end(): void;  + isActive(): boolean
 + getId(): String;  + getUser(): User;  + getStartedAt(): LocalDateTime
 + getEndedAt(): Optional<LocalDateTime>
```



### ۴.۴ قوانین دامنه (Business Rules) و جای اعمال آن‌ها

| قانون | جای اعمال | US |
|---|---|---|
| ایمیل/موبایل یکی از دو الزامی، قالب معتبر، تکراری نباشد | `Email`, `PhoneNumber`, `UserService` | 1 |
| رمز عبور فقط به‌صورت hash ذخیره و هرگز نمایش داده نمی‌شود | `User`, `PasswordHasher`, `ConsoleFormatter` | 1, 5 |
| ایمیل/موبایل و رمز خالی نباشد؛ خطای ورود مناسب | `AuthService.login` | 2 |
| بعد از خروج، session بسته و بخش‌های کاربری قفل می‌شود | `UserSession.end`, `SessionContext` | 3 |
| بازیابی فقط برای شناسه‌ی ثبت‌شده؛ توکن ۳۰ دقیقه‌ای و یک‌بارمصرف | `PasswordResetToken` | 4 |
| آدرس معتبر؛ فقط یک آدرس پیش‌فرض | `Address.Builder`, `User.makeDefaultAddress` | 7 |
| فقط محصول فعال در لیست/جستجو/دسته؛ قیمت و موجودی منفی ممنوع | `Product`, `ProductService`, `Money` | 8–14 |
| طول جستجو ≤ ۱۰۰؛ `minPrice ≤ maxPrice`؛ امتیاز ۱..۵ | `ProductService.MAX_SEARCH_QUERY_LENGTH`, `ProductFilter.Builder`, `Rating` | 10–12 |
| سبد: محصول موجود، تعداد ≤ موجودی، تعداد ≥ ۱، ادغام ردیف تکراری | `Cart`, `CartItem` | 15–19 |
| مبلغ کل را فقط سیستم حساب می‌کند (ورودی قیمت از کاربر پذیرفته نمی‌شود) | `Cart.calculateTotal`, `Order.place` | 16, 20, 22 |
| سفارش: ورود الزامی، سبد غیرخالی، آدرس متعلق به همان کاربر | `OrderService.placeOrder`, `User.ownsAddress` | 20, 21 |
| سفارش پرداخت‌شده دوباره پرداخت نمی‌شود | `Order.markAsPaid`, `PaymentService` | 23 |
| پرداخت ناموفق سفارش را «پرداخت‌شده» نمی‌کند و پرداخت مجدد ممکن است | `Payment.markFailed`, `PaymentService.payOrder` | 24 |
| فقط پرداخت تأییدشده با مبلغ برابر، سفارش را PAID می‌کند؛ پرداخت موفق دوبار ثبت نمی‌شود | `PaymentService.confirmPayment`, `Order.markAsPaid` | 25 |
| سفارش فقط برای مالکش (یا مدیر) دیده می‌شود | `OrderService` | 26, 27, 36 |
| موجودی هرگز منفی نمی‌شود؛ هر تغییر ثبت می‌شود | `Product.adjustStock`, `InventoryLog` | 28, 29 |
| نظر/امتیاز فقط برای خریدار (سفارش PAID)، متن غیرخالی ≤ ۵۰۰، امتیاز ۱..۵، یک نظر برای هر محصول | `ReviewService`, `ReviewContent` | 30, 31 |
| نمایش نظر بدون اطلاعات شخصی | `Review.getAuthorDisplayName` | 32 |
| عملیات مدیر فقط برای ADMIN | `User.assertAdmin` در سرویس‌ها | 28, 29, 33–36 |
| غیرفعال‌سازی محصول، سفارش‌های قبلی را حذف نمی‌کند | `Product.deactivate`, `OrderItem` (snapshot) | 35 |
| اطلاعات حساس پرداخت (کارت) ذخیره یا نمایش داده نمی‌شود | `CardDetails` فقط در حافظه‌ی موقت | 36 |

---

## ۵. لایه‌ی Service — جزئیات کامل

قرارداد: متدی که کاربر جاری لازم دارد، `User` را پارامتر اول می‌گیرد. دستورهای تغییر‌دهنده `void` هستند (CQS). فقط این متدها شیء ساخته‌شده را برمی‌گردانند: `register*`، `create*`، `login`، `addAddress`، `placeOrder`، `payOrder`، `requestPasswordReset`. سایر `add*` / `update*` / `delete*` همگی `void` هستند.

### ۵.۱ DTOها (`org.example.service.request`، همه `record`)
```text
ProfileUpdateRequest(fullName: String, email: String, phone: String)
AddressRequest(title, recipientName, phone, country, city, street, postalCode: String)
ProductRequest(name: String, description: String, price: BigDecimal, stockQuantity: int,
               categoryId: String, brand: String, imageUrls: List<String>)
ReviewRequest(rating: int, comment: String)
CardDetails(cardNumber: String, expiryDate: String, cvv: String)      (هرگز ذخیره نمی‌شود)
```

### ۵.۲ سرویس‌ها (`org.example.service`)
```text
PasswordHasher
 + hash(rawPassword: String): String
 + matches(rawPassword: String, passwordHash: String): boolean

UserService                       - usersById: Map<String, User>;  - passwordHasher: PasswordHasher
 + registerCustomer(email: String, phone: String, rawPassword: String): User
 + registerAdmin(email: String, rawPassword: String): User
 + getProfile(user: User): User
 + updateProfile(user: User, request: ProfileUpdateRequest): void
 + findByIdentifier(identifier: String): Optional<User>

AuthService                       - userService: UserService; - passwordHasher: PasswordHasher
                                   - resetTokensByValue: Map<String, PasswordResetToken>
 + login(identifier: String, rawPassword: String): UserSession
 + logout(session: UserSession): void
 + requestPasswordReset(identifier: String): PasswordResetToken
 + resetPassword(tokenValue: String, newRawPassword: String): void

AddressService                    - (آدرس‌ها داخل User نگه‌داری می‌شوند)
 + addAddress(user: User, request: AddressRequest): Address
 + updateAddress(user: User, addressId: String, request: AddressRequest): void
 + deleteAddress(user: User, addressId: String): void
 + makeDefault(user: User, addressId: String): void
 + listAddresses(user: User): List<Address>

CategoryService                   - categoriesById: Map<String, Category>
 + createCategory(name: String): Category
 + getActiveCategories(): List<Category>
 + getCategoryById(categoryId: String): Category

ProductService                    + static MAX_SEARCH_QUERY_LENGTH: int = 100
                                   - productsById: Map<String, Product>; - categoryService: CategoryService
 + listActiveProducts(): List<Product>
 + listAllProducts(admin: User): List<Product>          (assertAdmin؛ فعال و غیرفعال؛ مرتب بر اساس نام)
 + getProductDetails(productId: String): Product
 + searchProducts(keyword: String, filter: ProductFilter, sortOption: SortOption): List<Product>
 + getActiveProductsByCategory(categoryId: String): List<Product>
 + createProduct(admin: User, request: ProductRequest): Product
 + updateProduct(admin: User, productId: String, request: ProductRequest): void
 + deactivateProduct(admin: User, productId: String): void
 + findProductById(productId: String): Product          (برای سرویس‌های دیگر؛ بدون محدودیت فعال)

CartService                       - cartsByUserId: Map<String, Cart>; - productService: ProductService
 + getCart(user: User): Cart
 + addToCart(user: User, productId: String, quantity: int): void
 + changeQuantity(user: User, productId: String, newQuantity: int): void
 + removeFromCart(user: User, productId: String): void
 + clearCart(user: User): void

OrderService                      - ordersById: Map<String, Order>; - cartService: CartService
 + placeOrder(user: User, addressId: String): Order     (Order.place؛ سبد خالی نمی‌شود تا پرداخت)
 + getOrdersOf(user: User): List<Order>                 (جدیدترین اول)
 + getOrderDetails(user: User, orderId: String): Order
 + hasPurchased(user: User, productId: String): boolean (سفارش PAID)
 + getAllOrders(admin: User): List<Order>
 + getOrdersByStatus(admin: User, status: OrderStatus): List<Order>
 + getOrderForAdmin(admin: User, orderId: String): Order
 + findOrderById(orderId: String): Order

PaymentGateway  «interface»
 + charge(amount: Money, card: CardDetails): GatewayResult
GatewayResult  «record» (org.example.service.gateway)
 (successful: boolean, reference: String, paidAmount: Money, failureReason: String)
SimulatedPaymentGateway implements PaymentGateway
 + charge(amount: Money, card: CardDetails): GatewayResult
 قاعده‌ی شبیه‌سازی: کارت با پایان «0000» ← ناموفق؛ پایان «9999» ← موفق با مبلغ متفاوت؛ غیر از این ← موفق.

PaymentService                    - paymentsById: Map<String, Payment>; - orderService: OrderService
                                   - gateway: PaymentGateway; - inventoryService: InventoryService; - cartService: CartService
 + payOrder(user: User, orderId: String, card: CardDetails): Payment
 + confirmPayment(payment: Payment, result: GatewayResult): void
 + getPaymentsOf(user: User, orderId: String): List<Payment>

InventoryService                  - inventoryLogs: List<InventoryLog>; - productService: ProductService
 + getInventoryOverview(admin: User): List<Product>
 + adjustStock(admin: User, productId: String, quantityChange: int): void
 + deductStockForOrder(order: Order): void
 + getLogsOf(admin: User, productId: String): List<InventoryLog>

ReviewService                     - reviewsById: Map<String, Review>; - productService: ProductService; - orderService: OrderService
 + addReview(user: User, productId: String, request: ReviewRequest): void
 + getReviewsOf(productId: String): List<Review>
```

**گردش `PaymentService.payOrder`:** مالک سفارش ← سفارش `PENDING_PAYMENT` (وگرنه `InvalidOperationException`) ← `Payment.start` ← `gateway.charge` ← `confirmPayment`.

**گردش `confirmPayment`:**
1. اگر `payment` در وضعیت `PENDING` نیست ← `InvalidOperationException` (پرداخت موفق هرگز دوبار ثبت نمی‌شود؛ `markFailed` صدا زده نمی‌شود).
2. اگر `!result.successful()` ← `payment.markFailed(result.failureReason())` و پایان.
3. اگر `paidAmount` با مبلغ سفارش برابر نیست ← `payment.markFailed("Amount mismatch")` و پایان.
4. در غیر این صورت ابتدا `inventoryService.deductStockForOrder(order)`؛ اگر `InsufficientStockException` ← `payment.markFailed("Out of stock")` و پایان؛ وگرنه `payment.markSuccessful(reference)` ← `order.markAsPaid(paidAmount)` ← `cartService.clearCart(customer)`.

---

## ۶. لایه‌ی CLI — جزئیات کامل (`org.example.cli`)

```text
CliMessages: final constants class (static final String only, private constructor);
  not audited field-by-field. Holds meaningful messages, prompts, menu labels and
  String.format templates (e.g. PRODUCT_ROW_FORMAT) — no raw formatting-token fragments.

ConsoleIO                          - scanner: Scanner
 + readLine(prompt: String): String
 + readInt(prompt: String): int
 + readDecimal(prompt: String): BigDecimal
 + readConfirmation(prompt: String): boolean
 + printLine(message: String): void;  + printError(message: String): void;  + printHeader(title: String): void

SessionContext                     - currentSession: UserSession
 + startSession(session: UserSession): void
 + endSession(): void
 + isLoggedIn(): boolean
 + getCurrentUser(): Optional<User>
 + getCurrentSession(): Optional<UserSession>
 + requireUser(): User              (AuthenticationException اگر وارد نشده)
   (API عمومی هرگز null برنمی‌گرداند)

ConsoleFormatter
 + formatProductRow(product: Product): String
 + formatProductDetails(product: Product): String
 + formatCart(cart: Cart): String
 + formatOrder(order: Order): String
 + formatProfile(user: User): String            (بدون رمز عبور)
 + formatAddress(address: Address): String
 + formatReview(review: Review): String
 + formatInventory(product: Product): String

MainMenu                           - io: ConsoleIO; - sessionContext: SessionContext; - منوهای دیگر
 + run(): void                      (حلقه‌ی اصلی؛ بسته به نقش منوی مهمان/مشتری/مدیر)
AuthMenu        (authService, userService, io, sessionContext)
 + showGuestMenu(): void;  + register(): void;  + login(): void;  + logout(): void;  + recoverPassword(): void
   (logout از getCurrentSession استفاده می‌کند)
ProfileMenu     (userService, addressService, io, sessionContext, formatter)
 + show(): void;  + viewProfile(): void;  + editProfile(): void
 + addAddress(): void;  + editAddress(): void;  + deleteAddress(): void;  + setDefaultAddress(): void
CatalogMenu     (productService, categoryService, reviewService, io, sessionContext, formatter)
 + show(): void;  + listProducts(): void;  + showProductDetails(): void;  + search(): void
 + filterAndSort(): void;  + browseCategories(): void;  + addReview(): void
CartMenu        (cartService, io, sessionContext, formatter)
 + show(): void;  + addProduct(): void;  + changeQuantity(): void;  + removeProduct(): void;  + clearCart(): void
OrderMenu       (orderService, paymentService, addressService, io, sessionContext, formatter)
 + show(): void;  + checkout(): void;  + payOrder(): void;  + listOrders(): void;  + showOrderDetails(): void
AdminMenu       (productService, inventoryService, orderService, categoryService, io, sessionContext, formatter)
 + show(): void;  + showInventory(): void;  + adjustStock(): void
 + createProduct(): void;  + editProduct(): void;  + deactivateProduct(): void;  + manageOrders(): void
```
CLI contains no business rules; it reads input, calls services and prints results/errors
(بدون `catch` خالی). متن‌های انگلیسی کاربر فقط از `CliMessages` خوانده می‌شوند.

---

## ۷. لایه‌ی Main (`org.example`)

```text
Main
 + static main(args: String[]): void
AppContext                          (اتصال سرویس‌ها با constructor injection)
 + static create(): AppContext
 + getUserService(), getAuthService(), getAddressService(), getCategoryService(), getProductService(),
   getCartService(), getOrderService(), getPaymentService(), getInventoryService(), getReviewService()
DataSeeder
 + seed(context: AppContext): void   (مدیر: admin@shop.com / Admin@123، چند دسته و محصول نمونه)
```

---

## ۸. نگاشت داستان‌ها به متدها

| US | SD | فعالیت‌های Domain Story | متد سرویس | رفتار Model |
|---|---|---|---|---|
| 1 | 01, 02 | بررسی ایمیل، ساخت حساب، ذخیره‌ی رمز رمزنگاری‌شده | `UserService.registerCustomer` | `User.registerCustomer`, `Email.of` |
| 2 | 03, 04 | تطبیق اطلاعات ورود، باز کردن نشست | `AuthService.login` | `User.hasIdentifier/hasPasswordHash`, `UserSession.start` |
| 3 | 05 | بستن نشست | `AuthService.logout` | `UserSession.end` |
| 4 | 06, 07 | ارسال لینک، ذخیره‌ی رمز جدید | `AuthService.requestPasswordReset/resetPassword` | `PasswordResetToken`, `User.changePasswordHash` |
| 5, 6 | 08 | مشاهده و اعتبارسنجی و ذخیره‌ی پروفایل | `UserService.getProfile/updateProfile` | `User.updateProfile` |
| 7 | 09–11 | افزودن/ویرایش/حذف/پیش‌فرض آدرس | `AddressService.*` | `Address.Builder`, `User.addAddress/removeAddress/makeDefaultAddress` |
| 8 | 12 | پیدا کردن محصولات فعال | `ProductService.listActiveProducts` | `Product.isActive` |
| 9, 32 | 17, 18 | جزئیات محصول و نظرات | `ProductService.getProductDetails`, `ReviewService.getReviewsOf` | `Product.isPurchasable`, `Review.getAuthorDisplayName` |
| 10 | 12, 13 | جستجو | `ProductService.searchProducts` | — |
| 11 | 14 | فیلتر | `ProductService.searchProducts` | `ProductFilter.matches` |
| 12 | 14 | مرتب‌سازی | `ProductService.searchProducts` | `SortOption` |
| 13, 14 | 15, 16 | دسته‌بندی‌ها و محصولات هر دسته | `CategoryService.getActiveCategories`, `ProductService.getActiveProductsByCategory` | `Category.isActive` |
| 15 | 19–21 | بررسی موجودی، افزودن/افزایش | `CartService.addToCart` | `Cart.addProduct` |
| 16 | 19 | محاسبه‌ی مبلغ کل | `CartService.getCart` | `Cart.calculateTotal` |
| 17 | 22 | تغییر تعداد | `CartService.changeQuantity` | `Cart.changeQuantity` |
| 18 | 23 | حذف محصول | `CartService.removeFromCart` | `Cart.removeProduct` |
| 19 | 24 | خالی کردن سبد | `CartService.clearCart` | `Cart.clear` |
| 20–22 | 25–28 | بررسی موجودی، آدرس، ساخت سفارش، مبلغ نهایی | `OrderService.placeOrder` | `Order.place`, `User.ownsAddress`, `Order.getTotalAmount` |
| 23 | 29, 32 | پرداخت | `PaymentService.payOrder` | `Payment.start`, `Order.markAsPaid` |
| 24 | 30 | ثبت پرداخت ناموفق، حفظ وضعیت سفارش | `PaymentService.payOrder/confirmPayment` | `Payment.markFailed` |
| 25 | 29, 31 | مقایسه‌ی مبلغ رسید، ثبت پرداخت‌شده | `PaymentService.confirmPayment` | `Order.markAsPaid`, `PaymentAmountMismatchException` |
| 26, 27 | 33, 34 | فهرست و جزئیات سفارش | `OrderService.getOrdersOf/getOrderDetails` | `Order.isOwnedBy` |
| 28 | 35 | نمایش موجودی همه‌ی محصولات (فعال و غیرفعال) | `InventoryService.getInventoryOverview` → `ProductService.listAllProducts` | `User.assertAdmin` |
| 29 | 35, 36 | تغییر موجودی و ثبت سابقه | `InventoryService.adjustStock` | `Product.adjustStock`, `InventoryLog.of` |
| 30, 31 | 37, 38 | بررسی خرید، ثبت نظر و امتیاز، به‌روزرسانی میانگین | `ReviewService.addReview` | `Review.create`, `Product.recordRating` |
| 33 | 39 | اعتبارسنجی و ثبت محصول | `ProductService.createProduct` | `Product.create`, `ProductDraft.Builder` |
| 34 | 40 | ویرایش محصول | `ProductService.updateProduct` | `Product.update` |
| 35 | 41 | غیرفعال‌سازی، حفظ سفارش‌های قبلی | `ProductService.deactivateProduct` | `Product.deactivate`, `OrderItem` |
| 36 | 42 | فیلتر سفارش‌ها بر اساس وضعیت | `OrderService.getOrdersByStatus/getOrderForAdmin` | `Order.getStatus` |
| همه‌ی مدیریتی | 43 | بررسی نقش | همه‌ی متدهای `admin` | `User.assertAdmin` |

---

## ۹. نکات طراحی

- **Model مستقل است:** هیچ `import` از `service`/`cli` ندارد؛ قوانین دامنه (موجودی، مبلغ، وضعیت) داخل Entityها اعمال می‌شوند، سرویس‌ها فقط هماهنگ می‌کنند.
- **ذخیره‌سازی:** هر سرویس مالکِ `Map` داده‌های خودش است؛ لایه‌ی جدا وجود ندارد.
- **Snapshot:** `OrderItem` و `ShippingAddress` قیمت و آدرسِ لحظه‌ی خرید را نگه می‌دارند.
- **اتصال سرویس‌ها بدون چرخه:** `ReviewService → OrderService → CartService → ProductService`، `PaymentService → (OrderService, InventoryService, CartService)`.
- **پارامترها ≤ ۳:** ساخت اشیای بزرگ با `Builder` یا DTO (`ProductDraft`, `Address.Builder`, `*Request`).
- **قابل توسعه:** درگاه پرداخت پشت `PaymentGateway` است و با پیاده‌سازی واقعی جایگزین می‌شود.
- **برابری:** Entityها `equals`/`hashCode` بر اساس `id`؛ Value Objectها `equals`/`hashCode` بر اساس مقدار؛ در صورت نیاز `toString` مجاز است.
- **Inventory overview:** `InventoryService.getInventoryOverview` از `ProductService.listAllProducts` استفاده می‌کند تا محصولات غیرفعال هم دیده شوند.

### Constructor injection note

سازندگانِ کلاس‌هایی که برای Dependency Injection سرویس/همکار می‌گیرند
(`PaymentService`, `MainMenu`, `AdminMenu`, `AppContext`, و سایر منوها/سرویس‌ها)
مجازند بیش از ۳ پارامتر داشته باشند؛ این یک استثنای عمدی و مستند است.
رکوردهای DTO در `service.request` و Builderهای `ProductDraft` / `Address` حامل داده هستند
و از قاعده‌ی حداکثر ۳ پارامتر مستثنی‌اند.
هر متد غیرسازنده در پروژه حداکثر ۳ پارامتر دارد (به‌جز استثناهای بالا).

### Private helpers

متدهای `private` (مانند `requireUser`, `toDraft`, `printProducts`, `normalizeKeyword`)
جزو قرارداد عمومی مدل نیستند و در ممیزی امضا نادیده گرفته می‌شوند.
