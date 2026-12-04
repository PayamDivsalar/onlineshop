package org.example.model.exception;

/**
 * Thrown when a user lacks permission for an operation.
 */
public class AccessDeniedException extends DomainException {

  /**
   * Creates an access-denied exception with the given message.
   *
   * @param message explanation of the denied access
   */
  public AccessDeniedException(String message) {
    super(message);
  }
}
