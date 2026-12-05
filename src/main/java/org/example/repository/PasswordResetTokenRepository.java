package org.example.repository;

import java.util.Optional;
import org.example.model.PasswordResetToken;

/**
 * Collection-style store of issued password reset tokens.
 */
public interface PasswordResetTokenRepository {

  /**
   * Stores a newly issued token.
   *
   * @param token token to store
   */
  void add(PasswordResetToken token);

  /**
   * Finds a token by its secret value.
   *
   * @param tokenValue token text
   * @return matching token, if any
   */
  Optional<PasswordResetToken> findByValue(String tokenValue);
}
