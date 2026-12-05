package org.example.service;

import java.util.Optional;
import org.example.model.User;

/**
 * Read-only view of the user directory needed by authentication and password recovery.
 *
 * <p>Clients that only have to resolve an account from what the person typed (email or phone)
 * depend on this one-method role instead of the whole {@link UserService} (ISP).
 */
public interface UserLookup {

  /**
   * Finds a user by email or phone identifier.
   *
   * @param identifier email or phone, may be null or blank
   * @return matching user, or empty when the identifier is blank or unknown
   */
  Optional<User> findByIdentifier(String identifier);
}
