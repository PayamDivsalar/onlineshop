package org.example.model.exception;

/**
 * Base exception for all domain rule violations.
 */
public class DomainException extends RuntimeException {

  /**
   * Creates a domain exception with the given message.
   *
   * @param message explanation of the violation
   */
  public DomainException(String message) {
    super(message);
  }
}
