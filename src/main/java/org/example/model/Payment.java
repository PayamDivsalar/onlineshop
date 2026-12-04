package org.example.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.example.model.enums.PaymentStatus;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;

/**
 * Payment attempt associated with a single order.
 */
public class Payment {

  private final String id;
  private final Order order;
  private final Money amount;
  private PaymentStatus status;
  private String gatewayReference;
  private String failureReason;
  private final LocalDateTime createdAt;
  private LocalDateTime completedAt;

  private Payment(Order order) {
    this.id = UUID.randomUUID().toString();
    this.order = order;
    this.amount = order.getTotalAmount();
    this.status = PaymentStatus.PENDING;
    this.createdAt = LocalDateTime.now();
  }

  /**
   * Starts a payment for an order awaiting payment.
   *
   * @param order order to pay
   * @return pending payment
   */
  public static Payment start(Order order) {
    if (order == null) {
      throw new ValidationException("Order must not be null");
    }
    if (!order.isPendingPayment()) {
      throw new InvalidOperationException(
          "Payment can only start for pending orders, found " + order.getStatus());
    }
    return new Payment(order);
  }

  /**
   * Marks this payment as successful.
   *
   * @param gatewayReference gateway reference text
   */
  public void markSuccessful(String gatewayReference) {
    requirePending();
    if (gatewayReference == null || gatewayReference.isBlank()) {
      throw new ValidationException("Gateway reference must not be blank");
    }
    this.gatewayReference = gatewayReference.trim();
    this.status = PaymentStatus.SUCCESSFUL;
    this.completedAt = LocalDateTime.now();
  }

  /**
   * Marks this payment as failed.
   *
   * @param failureReason failure explanation
   */
  public void markFailed(String failureReason) {
    requirePending();
    this.failureReason = failureReason == null ? "" : failureReason.trim();
    this.status = PaymentStatus.FAILED;
    this.completedAt = LocalDateTime.now();
  }

  /**
   * Checks whether this payment succeeded.
   *
   * @return true when successful
   */
  public boolean isSuccessful() {
    return status == PaymentStatus.SUCCESSFUL;
  }

  /**
   * Checks whether this payment failed.
   *
   * @return true when failed
   */
  public boolean isFailed() {
    return status == PaymentStatus.FAILED;
  }

  /**
   * Checks whether this payment is still pending.
   *
   * @return true when pending
   */
  public boolean isPending() {
    return status == PaymentStatus.PENDING;
  }

  /**
   * Returns the payment identifier.
   *
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the related order.
   *
   * @return order
   */
  public Order getOrder() {
    return order;
  }

  /**
   * Returns the payment amount.
   *
   * @return amount
   */
  public Money getAmount() {
    return amount;
  }

  /**
   * Returns the payment status.
   *
   * @return status
   */
  public PaymentStatus getStatus() {
    return status;
  }

  /**
   * Returns the gateway reference when successful.
   *
   * @return optional gateway reference
   */
  public Optional<String> getGatewayReference() {
    return Optional.ofNullable(gatewayReference);
  }

  /**
   * Returns the failure reason when failed.
   *
   * @return optional failure reason
   */
  public Optional<String> getFailureReason() {
    return Optional.ofNullable(failureReason);
  }

  /**
   * Returns the creation timestamp.
   *
   * @return created at
   */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /**
   * Returns the completion timestamp when finished.
   *
   * @return optional completed at
   */
  public Optional<LocalDateTime> getCompletedAt() {
    return Optional.ofNullable(completedAt);
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Payment payment)) {
      return false;
    }
    return id.equals(payment.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  private void requirePending() {
    if (status != PaymentStatus.PENDING) {
      throw new InvalidOperationException(
          "Payment " + id + " must be PENDING, found " + status);
    }
  }
}
