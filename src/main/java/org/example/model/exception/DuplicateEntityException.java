package org.example.model.exception;

/**
 * Thrown when creating an entity that already exists.
 */
public class DuplicateEntityException extends DomainException {

  /**
   * Creates a duplicate-entity exception with the given message.
   *
   * @param message explanation of the duplicate
   */
  public DuplicateEntityException(String message) {
    super(message);
  }
}
