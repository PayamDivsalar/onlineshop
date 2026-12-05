package org.example.service;

import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.exception.InsufficientStockException;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;
import org.example.service.gateway.GatewayResult;

/**
 * Applies gateway results to a pending payment and runs post-payment side effects.
 *
 * <p>Separated from {@link PaymentService} so orchestration (start payment, call gateway) and
 * confirmation logic can change independently (SRP).
 */
public class PaymentProcessor {

  private static final String AMOUNT_MISMATCH_REASON = "Amount mismatch";

  private final InventoryService inventoryService;
  private final CartService cartService;

  /**
   * Creates a payment processor.
   *
   * @param inventoryService inventory service
   * @param cartService cart service
   */
  public PaymentProcessor(InventoryService inventoryService, CartService cartService) {
    if (inventoryService == null || cartService == null) {
      throw new ValidationException("PaymentProcessor dependencies must not be null");
    }
    this.inventoryService = inventoryService;
    this.cartService = cartService;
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
}