package org.example;

import org.example.repository.PasswordResetTokenRepository;
import org.example.repository.UserRepository;
import org.example.repository.memory.InMemoryPasswordResetTokenRepository;
import org.example.repository.memory.InMemoryUserRepository;
import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordHasher;
import org.example.service.PasswordRecoveryService;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.Sha256PasswordHasher;
import org.example.service.UserService;
import org.example.service.gateway.PaymentGateway;
import org.example.service.gateway.SimulatedPaymentGateway;

/**
 * Composition root: the only place that chooses concrete implementations and wires them with
 * constructor injection.
 */
public class AppContext {

  private final UserService userService;
  private final AuthService authService;
  private final PasswordRecoveryService passwordRecoveryService;
  private final AddressService addressService;
  private final CategoryService categoryService;
  private final ProductService productService;
  private final CartService cartService;
  private final OrderService orderService;
  private final PaymentService paymentService;
  private final InventoryService inventoryService;
  private final ReviewService reviewService;

  private AppContext() {
    PasswordHasher passwordHasher = new Sha256PasswordHasher();
    UserRepository userRepository = new InMemoryUserRepository();
    PasswordResetTokenRepository tokenRepository = new InMemoryPasswordResetTokenRepository();

    userService = new UserService(userRepository, passwordHasher);
    authService = new AuthService(userService, passwordHasher);
    passwordRecoveryService =
        new PasswordRecoveryService(userService, passwordHasher, tokenRepository);
    addressService = new AddressService();
    categoryService = new CategoryService();
    productService = new ProductService(categoryService);
    cartService = new CartService(productService);
    orderService = new OrderService(cartService);
    inventoryService = new InventoryService(productService);
    PaymentGateway gateway = new SimulatedPaymentGateway();
    paymentService = new PaymentService(
        orderService,
        gateway,
        inventoryService,
        cartService);
    reviewService = new ReviewService(productService, orderService);
  }

  /**
   * Creates a fully wired application context.
   *
   * @return application context
   */
  public static AppContext create() {
    return new AppContext();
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
   * Returns the password recovery service.
   *
   * @return password recovery service
   */
  public PasswordRecoveryService getPasswordRecoveryService() {
    return passwordRecoveryService;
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
