package org.example.model.exception;

/**
 * Thrown when input fails domain validation rules.
 */
public class ValidationException extends DomainException {

  /**
   * Creates a validation exception with the given message.
   *
   * @param message explanation of the invalid value
   */
  public ValidationException(String message) {
    super(message);
  }
}
