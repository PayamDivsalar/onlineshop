package org.example.repository;

import java.util.Optional;
import org.example.model.User;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.PhoneNumber;

/**
 * Collection-style store of registered users.
 *
 * <p>Like the other repositories it behaves as a collection of live aggregates: after
 * {@link #add} the same instances are returned by the finders, so state changes made through the
 * domain model are visible without another call.
 */
public interface UserRepository {

  /**
   * Stores a newly created user.
   *
   * @param user user to store
   */
  void add(User user);

  /**
   * Finds a user whose email or phone equals the identifier.
   *
   * @param identifier trimmed email or phone text
   * @return matching user, if any
   */
  Optional<User> findByIdentifier(String identifier);

  /**
   * Finds the user registered with the given email.
   *
   * @param email email value
   * @return matching user, if any
   */
  Optional<User> findByEmail(Email email);

  /**
   * Finds the user registered with the given phone number.
   *
   * @param phone phone value
   * @return matching user, if any
   */
  Optional<User> findByPhone(PhoneNumber phone);
}
