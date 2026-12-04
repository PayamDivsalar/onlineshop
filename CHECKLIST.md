# Implementation Checklist (from Domain_Model.md)

## Enums
- [ ] UserRole: CUSTOMER, ADMIN
- [ ] OrderStatus: PENDING_PAYMENT, PAID
- [ ] PaymentStatus: PENDING, SUCCESSFUL, FAILED
- [ ] SortOption: CHEAPEST, MOST_EXPENSIVE, NEWEST, MOST_POPULAR, HIGHEST_RATED
- [ ] StockChangeReason: MANUAL_ADJUSTMENT, ORDER_PAID

## Value Objects
- [ ] Money, Email, PhoneNumber, Rating, ShippingAddress, OrderItem
- [ ] ProductFilter (+ Builder), ProductDraft (+ Builder), ReviewContent, StockChange

## Exceptions
- [ ] DomainException, ValidationException, EntityNotFoundException, DuplicateEntityException
- [ ] AuthenticationException, AccessDeniedException, InsufficientStockException
- [ ] InvalidOperationException, PaymentAmountMismatchException

## Entities
- [ ] User, Address, Category, Product, Cart, CartItem, Order, Payment
- [ ] Review, InventoryLog, PasswordResetToken, UserSession

## Service
- [ ] PasswordHasher, UserService, AuthService, AddressService, CategoryService
- [ ] ProductService, CartService, OrderService, PaymentService, InventoryService, ReviewService
- [ ] PaymentGateway, GatewayResult, SimulatedPaymentGateway
- [ ] ProfileUpdateRequest, AddressRequest, ProductRequest, ReviewRequest, CardDetails

## CLI
- [ ] ConsoleIO, SessionContext, ConsoleFormatter
- [ ] MainMenu, AuthMenu, ProfileMenu, CatalogMenu, CartMenu, OrderMenu, AdminMenu

## Main
- [ ] Main, AppContext, DataSeeder

## Tests + Audit
- [ ] Model unit tests, Service scenario tests
- [ ] mvn clean test green, consistency audit
