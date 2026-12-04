package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.example.AppContext;
import org.example.DataSeeder;
import org.example.model.Address;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.DuplicateEntityException;
import org.example.model.exception.InsufficientStockException;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;
import org.example.service.request.AddressRequest;
import org.example.service.request.CardDetails;
import org.example.service.request.ProductRequest;
import org.example.service.request.ReviewRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserStoryScenariosTest {

  private AppContext context;
  private User admin;

  @BeforeEach
  void setUp() {
    context = AppContext.create();
    new DataSeeder().seed(context);
    admin = context.getUserService().findByIdentifier("admin@shop.com").orElseThrow();
  }

  @Test
  void registerRejectsDuplicateEmail() {
    context.getUserService().registerCustomer("user@shop.com", null, "Password1");
    assertThrows(
        DuplicateEntityException.class,
        () -> context.getUserService().registerCustomer("user@shop.com", null, "Password1"));
  }

  @Test
  void loginRejectsWrongPassword() {
    context.getUserService().registerCustomer("login@shop.com", null, "Password1");
    assertThrows(
        AuthenticationException.class,
        () -> context.getAuthService().login("login@shop.com", "wrong"));
  }

  @Test
  void logoutEndsSession() {
    context.getUserService().registerCustomer("out@shop.com", null, "Password1");
    UserSession session = context.getAuthService().login("out@shop.com", "Password1");
    assertTrue(session.isActive());
    context.getAuthService().logout(session);
    assertFalse(session.isActive());
  }

  @Test
  void emptyCartCannotCheckout() {
    User user = context.getUserService().registerCustomer("cart@shop.com", null, "Password1");
    Address address = addAddress(user);
    assertThrows(
        ValidationException.class,
        () -> context.getOrderService().placeOrder(user, address.getId()));
  }

  @Test
  void insufficientStockOnAddToCart() {
    User user = context.getUserService().registerCustomer("stock@shop.com", null, "Password1");
    Product product = context.getProductService().listActiveProducts().get(0);
    assertThrows(
        InsufficientStockException.class,
        () -> context.getCartService().addToCart(
            user,
            product.getId(),
            product.getStockQuantity() + 1));
  }

  @Test
  void successfulPaymentFlowClearsCartAndDeductsStock() {
    User user = context.getUserService().registerCustomer("pay@shop.com", null, "Password1");
    Product product = firstProduct();
    int stockBefore = product.getStockQuantity();
    context.getCartService().addToCart(user, product.getId(), 1);
    Address address = addAddress(user);
    Order order = context.getOrderService().placeOrder(user, address.getId());
    Payment payment = context.getPaymentService().payOrder(
        user,
        order.getId(),
        new CardDetails("4111111111111111", "12/30", "123"));
    assertTrue(payment.isSuccessful());
    assertTrue(order.isPaid());
    assertTrue(context.getCartService().getCart(user).isEmpty());
    assertEquals(stockBefore - 1, product.getStockQuantity());
  }

  @Test
  void failedPaymentKeepsOrderPending() {
    User user = context.getUserService().registerCustomer("fail@shop.com", null, "Password1");
    context.getCartService().addToCart(user, firstProduct().getId(), 1);
    Address address = addAddress(user);
    Order order = context.getOrderService().placeOrder(user, address.getId());
    Payment payment = context.getPaymentService().payOrder(
        user,
        order.getId(),
        new CardDetails("4111111111110000", "12/30", "123"));
    assertTrue(payment.isFailed());
    assertTrue(order.isPendingPayment());
  }

  @Test
  void amountMismatchMarksPaymentFailed() {
    User user = context.getUserService().registerCustomer("mismatch@shop.com", null, "Password1");
    context.getCartService().addToCart(user, firstProduct().getId(), 1);
    Address address = addAddress(user);
    Order order = context.getOrderService().placeOrder(user, address.getId());
    Payment payment = context.getPaymentService().payOrder(
        user,
        order.getId(),
        new CardDetails("4111111111119999", "12/30", "123"));
    assertTrue(payment.isFailed());
    assertEquals("Amount mismatch", payment.getFailureReason().orElseThrow());
    assertTrue(order.isPendingPayment());
  }

  @Test
  void nonAdminCannotManageInventory() {
    User user = context.getUserService().registerCustomer("noadmin@shop.com", null, "Password1");
    assertThrows(
        AccessDeniedException.class,
        () -> context.getInventoryService().getInventoryOverview(user));
  }

  @Test
  void reviewRequiresPaidPurchase() {
    User user = context.getUserService().registerCustomer("review@shop.com", null, "Password1");
    Product product = firstProduct();
    assertThrows(
        InvalidOperationException.class,
        () -> context.getReviewService().addReview(
            user,
            product.getId(),
            new ReviewRequest(5, "Nice")));

    context.getCartService().addToCart(user, product.getId(), 1);
    Address address = addAddress(user);
    Order order = context.getOrderService().placeOrder(user, address.getId());
    context.getPaymentService().payOrder(
        user,
        order.getId(),
        new CardDetails("4111111111111111", "12/30", "123"));
    context.getReviewService().addReview(user, product.getId(), new ReviewRequest(4, "Good"));
    assertEquals(1, context.getReviewService().getReviewsOf(product.getId()).size());
  }

  @Test
  void adminCanFilterOrdersByStatus() {
    User user = context.getUserService().registerCustomer("orders@shop.com", null, "Password1");
    context.getCartService().addToCart(user, firstProduct().getId(), 1);
    Address address = addAddress(user);
    Order order = context.getOrderService().placeOrder(user, address.getId());
    List<Order> pending = context.getOrderService()
        .getOrdersByStatus(admin, OrderStatus.PENDING_PAYMENT);
    assertTrue(pending.stream().anyMatch(item -> item.getId().equals(order.getId())));
  }

  @Test
  void adminProductLifecyclePreservesPaidOrderSnapshot() {
    Product created = context.getProductService().createProduct(
        admin,
        new ProductRequest(
            "Temp Item",
            "Temporary",
            new BigDecimal("9.99"),
            5,
            context.getCategoryService().getActiveCategories().get(0).getId(),
            "TempBrand",
            List.of()));
    User user = context.getUserService().registerCustomer("snap@shop.com", null, "Password1");
    context.getCartService().addToCart(user, created.getId(), 1);
    Address address = addAddress(user);
    Order order = context.getOrderService().placeOrder(user, address.getId());
    context.getPaymentService().payOrder(
        user,
        order.getId(),
        new CardDetails("4111111111111111", "12/30", "123"));
    context.getProductService().deactivateProduct(admin, created.getId());
    assertFalse(created.isActive());
    assertEquals("Temp Item", order.getItems().get(0).getProductName());
  }

  private Product firstProduct() {
    return context.getProductService().listActiveProducts().get(0);
  }

  private Address addAddress(User user) {
    return context.getAddressService().addAddress(
        user,
        new AddressRequest(
            "Home",
            "Recipient",
            "09120001122",
            "Iran",
            "Tehran",
            "Main St",
            "1234567890"));
  }
}
