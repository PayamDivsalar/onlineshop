package org.example.model.exception;

/**
 * Thrown when an operation is not allowed in the current state.
 */
public class InvalidOperationException extends DomainException {

  /**
   * Creates an invalid-operation exception with the given message.
   *
   * @param message explanation of the invalid operation
   */
  public InvalidOperationException(String message) {
    super(message);
  }
}
