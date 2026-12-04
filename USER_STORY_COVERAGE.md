# User Story Coverage (US 1–36)

Every user story is reachable from the CLI. Paths use the live menu labels.

| US | CLI menu path | CLI method | Service method |
|---:|---|---|---|
| 1 | Guest → Auth → Register | `AuthMenu.register` | `UserService.registerCustomer` |
| 2 | Guest → Auth → Login | `AuthMenu.login` | `AuthService.login` |
| 3 | Customer/Admin → Logout | `AuthMenu.logout` | `AuthService.logout` |
| 4 | Guest → Auth → Recover password | `AuthMenu.recoverPassword` | `AuthService.requestPasswordReset` / `resetPassword` |
| 5 | Customer → Profile → View profile | `ProfileMenu.viewProfile` | `UserService.getProfile` |
| 6 | Customer → Profile → Edit profile | `ProfileMenu.editProfile` | `UserService.updateProfile` |
| 7 | Customer → Profile → Add/Edit/Delete/Set default address | `ProfileMenu.addAddress` / `editAddress` / `deleteAddress` / `setDefaultAddress` | `AddressService.*` |
| 8 | Guest/Customer → Catalog → List products | `CatalogMenu.listProducts` | `ProductService.listActiveProducts` |
| 9 | Catalog → Product details | `CatalogMenu.showProductDetails` | `ProductService.getProductDetails` |
| 10 | Catalog → Search | `CatalogMenu.search` | `ProductService.searchProducts` |
| 11 | Catalog → Filter and sort (filter fields) | `CatalogMenu.filterAndSort` | `ProductService.searchProducts` |
| 12 | Catalog → Filter and sort (sort choice) | `CatalogMenu.filterAndSort` | `ProductService.searchProducts` |
| 13 | Catalog → Browse categories | `CatalogMenu.browseCategories` | `CategoryService.getActiveCategories` |
| 14 | Catalog → Browse categories → enter category id | `CatalogMenu.browseCategories` | `ProductService.getActiveProductsByCategory` |
| 15 | Customer → Cart → Add product | `CartMenu.addProduct` | `CartService.addToCart` |
| 16 | Customer → Cart (shows total) | `CartMenu.show` | `CartService.getCart` → `Cart.calculateTotal` |
| 17 | Customer → Cart → Change quantity | `CartMenu.changeQuantity` | `CartService.changeQuantity` |
| 18 | Customer → Cart → Remove product | `CartMenu.removeProduct` | `CartService.removeFromCart` |
| 19 | Customer → Cart → Clear cart | `CartMenu.clearCart` | `CartService.clearCart` |
| 20 | Customer → Orders → Checkout | `OrderMenu.checkout` | `OrderService.placeOrder` |
| 21 | Checkout prompts for address id (lists addresses) | `OrderMenu.checkout` | `AddressService.listAddresses` + `OrderService.placeOrder` |
| 22 | Checkout prints order total | `OrderMenu.checkout` | `Order.getTotalAmount` via placed order |
| 23 | Customer → Orders → Pay order | `OrderMenu.payOrder` | `PaymentService.payOrder` |
| 24 | Pay with card ending `0000`, then Pay order again | `OrderMenu.payOrder` | `PaymentService.payOrder` / `confirmPayment` |
| 25 | Pay with card ending `9999` (amount mismatch) or success card | `OrderMenu.payOrder` | `PaymentService.confirmPayment` |
| 26 | Customer → Orders → List orders | `OrderMenu.listOrders` | `OrderService.getOrdersOf` |
| 27 | Customer → Orders → Order details | `OrderMenu.showOrderDetails` | `OrderService.getOrderDetails` |
| 28 | Admin → Admin tools → Inventory overview | `AdminMenu.showInventory` | `InventoryService.getInventoryOverview` → `ProductService.listAllProducts` |
| 29 | Admin → Admin tools → Adjust stock | `AdminMenu.adjustStock` | `InventoryService.adjustStock` |
| 30 | Customer → Catalog → Add review (after paid purchase) | `CatalogMenu.addReview` | `ReviewService.addReview` |
| 31 | Same as 30 (rating + comment) | `CatalogMenu.addReview` | `ReviewService.addReview` |
| 32 | Catalog → Product details (prints reviews) | `CatalogMenu.showProductDetails` | `ReviewService.getReviewsOf` |
| 33 | Admin → Admin tools → Create product | `AdminMenu.createProduct` | `ProductService.createProduct` |
| 34 | Admin → Admin tools → Edit product | `AdminMenu.editProduct` | `ProductService.updateProduct` |
| 35 | Admin → Admin tools → Deactivate product | `AdminMenu.deactivateProduct` | `ProductService.deactivateProduct` |
| 36 | Admin → Admin tools → Manage orders → Pending/Paid/All | `AdminMenu.manageOrders` | `OrderService.getOrdersByStatus` / `getOrderForAdmin` |
