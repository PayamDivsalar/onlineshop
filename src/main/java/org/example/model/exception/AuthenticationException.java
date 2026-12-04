package org.example.model.exception;

/**
 * Thrown when authentication fails or a session is required.
 */
public class AuthenticationException extends DomainException {

  /**
   * Creates an authentication exception with the given message.
   *
   * @param message explanation of the authentication failure
   */
  public AuthenticationException(String message) {
    super(message);
  }
}
