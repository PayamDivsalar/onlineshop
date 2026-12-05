package org.example.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.example.model.exception.ValidationException;
import org.junit.jupiter.api.Test;

/**
 * Behavioural contract every {@link PasswordHasher} implementation must honour (LSP).
 *
 * <p>Concrete test classes only supply the implementation under test; the assertions are shared,
 * so any new implementation is proven substitutable by extending this class.
 */
abstract class PasswordHasherContract {

  /**
   * Creates the implementation under test.
   *
   * @return hasher
   */
  protected abstract PasswordHasher createHasher();

  @Test
  void hashVerifiesTheSamePassword() {
    PasswordHasher hasher = createHasher();
    String hash = hasher.hash("Admin@123");
    assertTrue(hasher.matches("Admin@123", hash));
  }

  @Test
  void wrongPasswordDoesNotMatch() {
    PasswordHasher hasher = createHasher();
    assertFalse(hasher.matches("wrong", hasher.hash("Admin@123")));
  }

  @Test
  void hashIsSalted() {
    PasswordHasher hasher = createHasher();
    assertNotEquals(hasher.hash("Admin@123"), hasher.hash("Admin@123"));
  }

  @Test
  void hashDoesNotRevealThePlainPassword() {
    PasswordHasher hasher = createHasher();
    assertFalse(hasher.hash("Admin@123").contains("Admin@123"));
  }

  @Test
  void matchesNeverThrowsForMissingOrMalformedInput() {
    PasswordHasher hasher = createHasher();
    assertFalse(hasher.matches(null, "abc:def"));
    assertFalse(hasher.matches("Admin@123", null));
    assertFalse(hasher.matches("Admin@123", "no-separator"));
    assertFalse(hasher.matches("Admin@123", ""));
  }

  @Test
  void blankPasswordIsRejected() {
    PasswordHasher hasher = createHasher();
    assertThrows(ValidationException.class, () -> hasher.hash(" "));
    assertThrows(ValidationException.class, () -> hasher.hash(null));
  }
}
