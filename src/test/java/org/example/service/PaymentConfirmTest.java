package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import org.example.model.enums.OrderStatus;
import org.example.model.enums.PaymentStatus;
import org.example.model.exception.InvalidOperationException;
import org.example.model.valueobject.Money;
import org.example.service.gateway.GatewayResult;
import org.example.service.request.AddressRequest;
import org.example.service.request.CardDetails;
import org.example.service.request.ProductRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Covers PaymentService.confirmPayment edge cases from Domain_Model section 5.
 */
class PaymentConfirmTest {

  private AppContext context;
  private User admin;

  @BeforeEach
  void setUp() {
    context = AppContext.create();
    new DataSeeder().seed(context);
    admin = context.getUserService().findByIdentifier("admin@shop.com").orElseThrow();
  }

  @Test
  void confirmTwiceThrowsAndOrderStaysPaidOnce() {
    User user = context.getUserService().registerCustomer("twice@shop.com", null, "Password1");
    Product product = firstProduct();
    context.getCartService().addToCart(user, product.getId(), 1);
    Address address = addAddress(user);
    Order order = context.getOrderService().placeOrder(user, address.getId());
    Payment payment = context.getPaymentService().payOrder(
        user,
        order.getId(),
        new CardDetails("4111111111111111", "12/30", "123"));
    assertTrue(payment.isSuccessful());
    assertEquals(OrderStatus.PAID, order.getStatus());
    assertEquals(PaymentStatus.SUCCESSFUL, payment.getStatus());

    assertThrows(
        InvalidOperationException.class,
        () -> context.getPaymentService().confirmPayment(
            payment,
            new GatewayResult(true, "REF-AGAIN", order.getTotalAmount(), null)));
    assertEquals(OrderStatus.PAID, order.getStatus());
    assertEquals(PaymentStatus.SUCCESSFUL, payment.getStatus());
    assertEquals(1, context.getPaymentService().getPaymentsOf(user, order.getId()).size());
  }

  @Test
  void outOfStockAtPaymentTimeMarksFailed() {
    Product product = context.getProductService().createProduct(
        admin,
        new ProductRequest(
            "Scarce Item",
            "Limited",
            new BigDecimal("20.00"),
            1,
            context.getCategoryService().getActiveCategories().get(0).getId(),
            "BrandX",
            List.of()));
    User user = context.getUserService().registerCustomer("oos@shop.com", null, "Password1");
    context.getCartService().addToCart(user, product.getId(), 1);
    Address address = addAddress(user);
    Order order = context.getOrderService().placeOrder(user, address.getId());
    context.getInventoryService().adjustStock(admin, product.getId(), -1);
    assertEquals(0, product.getStockQuantity());

    Payment payment = context.getPaymentService().payOrder(
        user,
        order.getId(),
        new CardDetails("4111111111111111", "12/30", "123"));
    assertTrue(payment.isFailed());
    assertEquals("Out of stock", payment.getFailureReason().orElseThrow());
    assertTrue(order.isPendingPayment());
    assertTrue(payment.getCompletedAt().isPresent());
    assertTrue(payment.getGatewayReference().isEmpty());
  }

  @Test
  void failedGatewayResultMarksPaymentFailed() {
    User user = context.getUserService().registerCustomer("gwfail@shop.com", null, "Password1");
    context.getCartService().addToCart(user, firstProduct().getId(), 1);
    Address address = addAddress(user);
    Order order = context.getOrderService().placeOrder(user, address.getId());
    Payment payment = context.getPaymentService().payOrder(
        user,
        order.getId(),
        new CardDetails("4111111111110000", "12/30", "123"));
    assertTrue(payment.isFailed());
    assertTrue(payment.getFailureReason().isPresent());
    assertTrue(order.isPendingPayment());
  }

  @Test
  void amountMismatchMarksFailedWithoutPayingOrder() {
    User user = context.getUserService().registerCustomer("amt@shop.com", null, "Password1");
    context.getCartService().addToCart(user, firstProduct().getId(), 1);
    Address address = addAddress(user);
    Order order = context.getOrderService().placeOrder(user, address.getId());
    Payment payment = Payment.start(order);
    context.getPaymentService().confirmPayment(
        payment,
        new GatewayResult(true, "REF-BAD", Money.of("0.01"), null));
    assertTrue(payment.isFailed());
    assertEquals("Amount mismatch", payment.getFailureReason().orElseThrow());
    assertTrue(order.isPendingPayment());
  }

  private Product firstProduct() {
    return context.getProductService().listActiveProducts().get(0);
  }

  private Address addAddress(User user) {
    return context.getAddressService().addAddress(
        user,
        new AddressRequest(
            "Home",
            "Buyer",
            "09121112233",
            "Iran",
            "Tehran",
            "Street",
            "1234567890"));
  }
}
