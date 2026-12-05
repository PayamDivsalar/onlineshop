package org.example.service;

import static org.example.service.Guards.requireUser;

import java.util.List;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.User;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;
import org.example.repository.PaymentRepository;
import org.example.service.gateway.GatewayResult;
import org.example.service.gateway.PaymentGateway;
import org.example.service.request.CardDetails;

/**
 * Orchestrates payment attempts (gateway charge) and delegates confirmation to
 * {@link PaymentProcessor}.
 */
public class PaymentService {

  private final PaymentRepository paymentRepository;
  private final OrderLookup orderLookup;
  private final PaymentGateway gateway;
  private final PaymentProcessor paymentProcessor;

  /**
   * Creates a payment service with required collaborators.
   *
   * @param paymentRepository payment store
   * @param orderLookup order lookup
   * @param gateway payment gateway
   * @param paymentProcessor confirmation processor
   */
  public PaymentService(
      PaymentRepository paymentRepository,
      OrderLookup orderLookup,
      PaymentGateway gateway,
      PaymentProcessor paymentProcessor) {
    if (paymentRepository == null
        || orderLookup == null
        || gateway == null
        || paymentProcessor == null) {
      throw new ValidationException("PaymentService dependencies must not be null");
    }
    this.paymentRepository = paymentRepository;
    this.orderLookup = orderLookup;
    this.gateway = gateway;
    this.paymentProcessor = paymentProcessor;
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
    Order order = orderLookup.getOrderDetails(user, orderId);
    if (!order.isOwnedBy(user.getId())) {
      throw new AccessDeniedException(
          "Order " + orderId + " does not belong to user " + user.getId());
    }
    if (!order.isPendingPayment()) {
      throw new InvalidOperationException(
          "Order " + orderId + " is not awaiting payment: " + order.getStatus());
    }
    Payment payment = Payment.start(order);
    paymentRepository.add(payment);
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
    paymentProcessor.confirmPayment(payment, result);
  }

  /**
   * Returns payments for an owned order.
   *
   * @param user order owner
   * @param orderId order identifier
   * @return payments
   */
  public List<Payment> getPaymentsOf(User user, String orderId) {
    Order order = orderLookup.getOrderDetails(user, orderId);
    return paymentRepository.findByOrderId(order.getId());
  }
}