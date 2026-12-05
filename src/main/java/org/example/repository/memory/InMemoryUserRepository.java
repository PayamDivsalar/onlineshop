package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.User;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.PhoneNumber;
import org.example.repository.UserRepository;

/**
 * In-memory {@link UserRepository} backed by a map keyed by user id.
 */
public class InMemoryUserRepository implements UserRepository {

  private final Map<String, User> usersById = new HashMap<>();

  @Override
  public void add(User user) {
    usersById.put(user.getId(), user);
  }

  @Override
  public Optional<User> findByIdentifier(String identifier) {
    return usersById.values().stream()
        .filter(user -> user.hasIdentifier(identifier))
        .findFirst();
  }

  @Override
  public Optional<User> findByEmail(Email email) {
    return usersById.values().stream()
        .filter(user -> user.getEmail().filter(email::equals).isPresent())
        .findFirst();
  }

  @Override
  public Optional<User> findByPhone(PhoneNumber phone) {
    return usersById.values().stream()
        .filter(user -> user.getPhone().filter(phone::equals).isPresent())
        .findFirst();
  }
}
