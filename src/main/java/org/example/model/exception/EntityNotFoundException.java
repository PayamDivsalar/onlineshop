package org.example.model.exception;

/**
 * Thrown when a requested entity cannot be found.
 */
public class EntityNotFoundException extends DomainException {

  /**
   * Creates an entity-not-found exception with the given message.
   *
   * @param message explanation of the missing entity
   */
  public EntityNotFoundException(String message) {
    super(message);
  }
}
