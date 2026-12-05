package org.example.service;

import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.ValidationException;

/**
 * Handles login and logout.
 *
 * <p>Password recovery is a separate concern and lives in {@link PasswordRecoveryService}.
 */
public class AuthService {

  private final UserLookup userLookup;
  private final PasswordHasher passwordHasher;

  /**
   * Creates an auth service.
   *
   * @param userLookup user directory
   * @param passwordHasher password hasher
   */
  public AuthService(UserLookup userLookup, PasswordHasher passwordHasher) {
    if (userLookup == null || passwordHasher == null) {
      throw new ValidationException("AuthService dependencies must not be null");
    }
    this.userLookup = userLookup;
    this.passwordHasher = passwordHasher;
  }

  /**
   * Authenticates a user and opens a session.
   *
   * @param identifier email or phone
   * @param rawPassword plain password
   * @return started session
   */
  public UserSession login(String identifier, String rawPassword) {
    if (identifier == null || identifier.isBlank()) {
      throw new AuthenticationException("Identifier must not be blank");
    }
    if (rawPassword == null || rawPassword.isBlank()) {
      throw new AuthenticationException("Password must not be blank");
    }
    User user = userLookup.findByIdentifier(identifier.trim())
        .orElseThrow(() -> new AuthenticationException("Invalid credentials"));
    if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
      throw new AuthenticationException("Invalid credentials");
    }
    return UserSession.start(user);
  }

  /**
   * Ends the given session.
   *
   * @param session active session
   */
  public void logout(UserSession session) {
    if (session == null) {
      throw new ValidationException("Session must not be null");
    }
    session.end();
  }
}
