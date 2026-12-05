package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.PasswordResetToken;
import org.example.repository.PasswordResetTokenRepository;

/**
 * In-memory {@link PasswordResetTokenRepository} backed by a map keyed by token text.
 */
public class InMemoryPasswordResetTokenRepository implements PasswordResetTokenRepository {

  private final Map<String, PasswordResetToken> tokensByValue = new HashMap<>();

  @Override
  public void add(PasswordResetToken token) {
    tokensByValue.put(token.getToken(), token);
  }

  @Override
  public Optional<PasswordResetToken> findByValue(String tokenValue) {
    return Optional.ofNullable(tokensByValue.get(tokenValue));
  }
}
