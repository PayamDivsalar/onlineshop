package org.example.model.exception;

/**
 * Thrown when a paid amount does not match the order total.
 */
public class PaymentAmountMismatchException extends InvalidOperationException {

  /**
   * Creates a payment amount mismatch exception with the given message.
   *
   * @param message explanation of the amount mismatch
   */
  public PaymentAmountMismatchException(String message) {
    super(message);
  }
}
