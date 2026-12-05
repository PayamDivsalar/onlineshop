package org.example.service;

import org.example.model.User;
import org.example.model.exception.ValidationException;

/**
 * Shared precondition and authorization checks used by the application services.
 *
 * <p>Keeping the rules in one place means a change to "who counts as an admin" or to the null
 * handling is made once instead of being copied into every service.
 */
final class Guards {

  private Guards() {
  }

  /**
   * Rejects a missing user.
   *
   * @param user user to check
   */
  static void requireUser(User user) {
    if (user == null) {
      throw new ValidationException("User must not be null");
    }
  }

  /**
   * Rejects a missing user or a user without administrator privileges.
   *
   * @param admin user to check
   */
  static void requireAdmin(User admin) {
    if (admin == null) {
      throw new ValidationException("Admin user must not be null");
    }
    admin.assertAdmin();
  }
}
