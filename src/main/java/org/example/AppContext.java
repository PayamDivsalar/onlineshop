package org.example;

import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordHasher;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.Sha256PasswordHasher;
import org.example.service.UserService;
import org.example.service.gateway.PaymentGateway;
import org.example.service.gateway.SimulatedPaymentGateway;

/**
 * Application wiring root using constructor injection.
 */
public class AppContext {

  private final UserService userService;
  private final AuthService authService;
  private final AddressService addressService;
  private final CategoryService categoryService;
  private final ProductService productService;
  private final CartService cartService;
  private final OrderService orderService;
  private final PaymentService paymentService;
  private final InventoryService inventoryService;
  private final ReviewService reviewService;

  private AppContext(
      UserService userService,
      AuthService authService,
      AddressService addressService,
      CategoryService categoryService,
      ProductService productService,
      CartService cartService,
      OrderService orderService,
      PaymentService paymentService,
      InventoryService inventoryService,
      ReviewService reviewService) {
    this.userService = userService;
    this.authService = authService;
    this.addressService = addressService;
    this.categoryService = categoryService;
    this.productService = productService;
    this.cartService = cartService;
    this.orderService = orderService;
    this.paymentService = paymentService;
    this.inventoryService = inventoryService;
    this.reviewService = reviewService;
  }

  /**
   * Creates a fully wired application context.
   *
   * @return application context
   */
  public static AppContext create() {
    PasswordHasher passwordHasher = new Sha256PasswordHasher();
    UserService userService = new UserService(passwordHasher);
    AuthService authService = new AuthService(userService, passwordHasher);
    AddressService addressService = new AddressService();
    CategoryService categoryService = new CategoryService();
    ProductService productService = new ProductService(categoryService);
    CartService cartService = new CartService(productService);
    OrderService orderService = new OrderService(cartService);
    InventoryService inventoryService = new InventoryService(productService);
    PaymentGateway gateway = new SimulatedPaymentGateway();
    PaymentService paymentService = new PaymentService(
        orderService,
        gateway,
        inventoryService,
        cartService);
    ReviewService reviewService = new ReviewService(productService, orderService);
    return new AppContext(
        userService,
        authService,
        addressService,
        categoryService,
        productService,
        cartService,
        orderService,
        paymentService,
        inventoryService,
        reviewService);
  }

  /**
   * Returns the user service.
   *
   * @return user service
   */
  public UserService getUserService() {
    return userService;
  }

  /**
   * Returns the auth service.
   *
   * @return auth service
   */
  public AuthService getAuthService() {
    return authService;
  }

  /**
   * Returns the address service.
   *
   * @return address service
   */
  public AddressService getAddressService() {
    return addressService;
  }

  /**
   * Returns the category service.
   *
   * @return category service
   */
  public CategoryService getCategoryService() {
    return categoryService;
  }

  /**
   * Returns the product service.
   *
   * @return product service
   */
  public ProductService getProductService() {
    return productService;
  }

  /**
   * Returns the cart service.
   *
   * @return cart service
   */
  public CartService getCartService() {
    return cartService;
  }

  /**
   * Returns the order service.
   *
   * @return order service
   */
  public OrderService getOrderService() {
    return orderService;
  }

  /**
   * Returns the payment service.
   *
   * @return payment service
   */
  public PaymentService getPaymentService() {
    return paymentService;
  }

  /**
   * Returns the inventory service.
   *
   * @return inventory service
   */
  public InventoryService getInventoryService() {
    return inventoryService;
  }

  /**
   * Returns the review service.
   *
   * @return review service
   */
  public ReviewService getReviewService() {
    return reviewService;
  }
}
