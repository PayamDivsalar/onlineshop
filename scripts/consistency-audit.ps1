$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$src = Join-Path $root "src\main\java"
$report = @()
$missing = @()

function Assert-Exists([string]$label, [string]$pattern, [string]$glob = "*.java") {
  $hits = Get-ChildItem -Path $src -Recurse -Filter $glob |
    Select-String -Pattern $pattern -SimpleMatch:$false
  if (-not $hits) {
    $script:missing += $label
    $script:report += "MISSING: $label"
  } else {
    $script:report += "OK: $label"
  }
}

# Enums
Assert-Exists "enum UserRole" "enum UserRole"
Assert-Exists "UserRole.CUSTOMER" "CUSTOMER"
Assert-Exists "UserRole.ADMIN" "ADMIN"
Assert-Exists "enum OrderStatus" "enum OrderStatus"
Assert-Exists "OrderStatus.PENDING_PAYMENT" "PENDING_PAYMENT"
Assert-Exists "OrderStatus.PAID" "\bPAID\b"
Assert-Exists "enum PaymentStatus" "enum PaymentStatus"
Assert-Exists "PaymentStatus.PENDING" "PENDING"
Assert-Exists "PaymentStatus.SUCCESSFUL" "SUCCESSFUL"
Assert-Exists "PaymentStatus.FAILED" "FAILED"
Assert-Exists "enum SortOption" "enum SortOption"
Assert-Exists "SortOption.CHEAPEST" "CHEAPEST"
Assert-Exists "SortOption.MOST_EXPENSIVE" "MOST_EXPENSIVE"
Assert-Exists "SortOption.NEWEST" "NEWEST"
Assert-Exists "SortOption.MOST_POPULAR" "MOST_POPULAR"
Assert-Exists "SortOption.HIGHEST_RATED" "HIGHEST_RATED"
Assert-Exists "enum StockChangeReason" "enum StockChangeReason"
Assert-Exists "MANUAL_ADJUSTMENT" "MANUAL_ADJUSTMENT"
Assert-Exists "ORDER_PAID" "ORDER_PAID"

# Core classes
$classes = @(
  "Money","Email","PhoneNumber","Rating","ShippingAddress","OrderItem","ProductFilter",
  "ProductDraft","ReviewContent","StockChange","User","Address","Category","Product","Cart",
  "CartItem","Order","Payment","Review","InventoryLog","PasswordResetToken","UserSession",
  "DomainException","ValidationException","EntityNotFoundException","DuplicateEntityException",
  "AuthenticationException","AccessDeniedException","InsufficientStockException",
  "InvalidOperationException","PaymentAmountMismatchException","PasswordHasher","UserService",
  "AuthService","AddressService","CategoryService","ProductService","CartService","OrderService",
  "PaymentService","InventoryService","ReviewService","PaymentGateway","GatewayResult",
  "SimulatedPaymentGateway","ProfileUpdateRequest","AddressRequest","ProductRequest",
  "ReviewRequest","CardDetails","ConsoleIO","SessionContext","ConsoleFormatter","MainMenu",
  "AuthMenu","ProfileMenu","CatalogMenu","CartMenu","OrderMenu","AdminMenu","Main","AppContext",
  "DataSeeder"
)
foreach ($name in $classes) {
  $file = Get-ChildItem -Path $src -Recurse -Filter "$name.java" -ErrorAction SilentlyContinue
  if (-not $file) {
    $missing += "class $name"
    $report += "MISSING: class $name"
  } else {
    $report += "OK: class $name ($($file.FullName.Substring($src.Length)))"
  }
}

# Signature samples
Assert-Exists "Money.of(BigDecimal)" "static Money of\(BigDecimal"
Assert-Exists "Money.of(String)" "static Money of\(String"
Assert-Exists "Money.zero" "static Money zero\("
Assert-Exists "User.registerCustomer" "static User registerCustomer\("
Assert-Exists "User.createAdmin" "static User createAdmin\("
Assert-Exists "User.assertAdmin" "void assertAdmin\("
Assert-Exists "Product.adjustStock" "void adjustStock\(int"
Assert-Exists "Order.place" "static Order place\("
Assert-Exists "Order.markAsPaid" "void markAsPaid\(Money"
Assert-Exists "Payment.start" "static Payment start\("
Assert-Exists "StockChange.forPaidOrder" "static StockChange forPaidOrder\("
Assert-Exists "ProductFilter.builder" "static Builder builder\("
Assert-Exists "ProductService.MAX_SEARCH_QUERY_LENGTH" "MAX_SEARCH_QUERY_LENGTH"
Assert-Exists "PaymentGateway.charge" "GatewayResult charge\(Money"
Assert-Exists "UserService.registerCustomer" "User registerCustomer\(String"
Assert-Exists "AuthService.login" "UserSession login\(String"
Assert-Exists "PaymentService.payOrder" "Payment payOrder\(User"
Assert-Exists "PaymentService.confirmPayment" "void confirmPayment\(Payment"
Assert-Exists "InventoryService.deductStockForOrder" "void deductStockForOrder\(Order"
Assert-Exists "ReviewService.addReview" "void addReview\(User"
Assert-Exists "DataSeeder.seed" "void seed\(AppContext"
Assert-Exists "AppContext.create" "static AppContext create\("
Assert-Exists "Main.main" "static void main\(String"

# Model isolation
$modelImports = Get-ChildItem -Path (Join-Path $src "org\example\model") -Recurse -Filter "*.java" |
  Select-String -Pattern "import org\.example\.(service|cli|AppContext|Main|DataSeeder)"
if ($modelImports) {
  $missing += "model isolation"
  $report += "MISSING: model imports upper layers"
  $report += ($modelImports | ForEach-Object { $_.Line })
} else {
  $report += "OK: model package isolation"
}

$reportPath = Join-Path $root "AUDIT_REPORT.txt"
$report | Set-Content -Path $reportPath -Encoding UTF8
"Total checks logged: $($report.Count)" | Tee-Object -FilePath $reportPath -Append
"Missing count: $($missing.Count)" | Tee-Object -FilePath $reportPath -Append
if ($missing.Count -gt 0) {
  Write-Host "AUDIT FAILED"
  $missing | ForEach-Object { Write-Host $_ }
  exit 1
}
Write-Host "AUDIT PASSED: all matched"
exit 0
