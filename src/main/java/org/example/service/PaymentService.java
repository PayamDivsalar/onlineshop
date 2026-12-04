package org.example.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.User;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.InsufficientStockException;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;
import org.example.service.gateway.GatewayResult;
import org.example.service.gateway.PaymentGateway;
import org.example.service.request.CardDetails;

/**
 * Orchestrates payment attempts and post-payment side effects.
 */
public class PaymentService {

  private static final String AMOUNT_MISMATCH_REASON = "Amount mismatch";

  private final Map<String, Payment> paymentsById = new HashMap<>();
  private final OrderService orderService;
  private final PaymentGateway gateway;
  private final InventoryService inventoryService;
  private final CartService cartService;

  /**
   * Creates a payment service with required collaborators.
   *
   * @param orderService order service
   * @param gateway payment gateway
   * @param inventoryService inventory service
   * @param cartService cart service
   */
  public PaymentService(
      OrderService orderService,
      PaymentGateway gateway,
      InventoryService inventoryService,
      CartService cartService) {
    if (orderService == null
        || gateway == null
        || inventoryService == null
        || cartService == null) {
      throw new ValidationException("PaymentService dependencies must not be null");
    }
    this.orderService = orderService;
    this.gateway = gateway;
    this.inventoryService = inventoryService;
    this.cartService = cartService;
  }

  /**
   * Pays an owned pending order through the gateway.
   *
   * @param user order owner
   * @param orderId order identifier
   * @param card temporary card details
   * @return payment attempt
   */
  public Payment payOrder(User user, String orderId, CardDetails card) {
    requireUser(user);
    if (card == null) {
      throw new ValidationException("Card details must not be null");
    }
    Order order = orderService.getOrderDetails(user, orderId);
    if (!order.isOwnedBy(user.getId())) {
      throw new AccessDeniedException(
          "Order " + orderId + " does not belong to user " + user.getId());
    }
    if (!order.isPendingPayment()) {
      throw new InvalidOperationException(
          "Order " + orderId + " is not awaiting payment: " + order.getStatus());
    }
    Payment payment = Payment.start(order);
    paymentsById.put(payment.getId(), payment);
    GatewayResult result = gateway.charge(order.getTotalAmount(), card);
    confirmPayment(payment, result);
    return payment;
  }

  /**
   * Confirms a payment using a gateway result and applies side effects.
   *
   * @param payment pending payment
   * @param result gateway result
   */
  public void confirmPayment(Payment payment, GatewayResult result) {
    if (payment == null || result == null) {
      throw new ValidationException("Payment and gateway result must not be null");
    }
    if (!payment.isPending()) {
      // A successful payment must never be recorded twice; do not call markFailed.
      throw new InvalidOperationException(
          "Payment " + payment.getId() + " is not pending: " + payment.getStatus());
    }
    if (!result.successful()) {
      payment.markFailed(result.failureReason());
      return;
    }
    if (result.paidAmount() == null
        || !result.paidAmount().equals(payment.getOrder().getTotalAmount())) {
      payment.markFailed(AMOUNT_MISMATCH_REASON);
      return;
    }
    Order order = payment.getOrder();
    try {
      inventoryService.deductStockForOrder(order);
    } catch (InsufficientStockException exception) {
      payment.markFailed("Out of stock");
      return;
    }
    payment.markSuccessful(result.reference());
    order.markAsPaid(result.paidAmount());
    cartService.clearCart(order.getCustomer());
  }

  /**
   * Returns payments for an owned order.
   *
   * @param user order owner
   * @param orderId order identifier
   * @return payments
   */
  public List<Payment> getPaymentsOf(User user, String orderId) {
    Order order = orderService.getOrderDetails(user, orderId);
    return paymentsById.values().stream()
        .filter(payment -> payment.getOrder().getId().equals(order.getId()))
        .toList();
  }

  private static void requireUser(User user) {
    if (user == null) {
      throw new ValidationException("User must not be null");
    }
  }
}
