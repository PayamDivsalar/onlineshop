package org.example.model.exception;

/**
 * Thrown when a stock change would make inventory negative.
 */
public class InsufficientStockException extends DomainException {

  /**
   * Creates an insufficient-stock exception with the given message.
   *
   * @param message explanation of the stock shortage
   */
  public InsufficientStockException(String message) {
    super(message);
  }
}
