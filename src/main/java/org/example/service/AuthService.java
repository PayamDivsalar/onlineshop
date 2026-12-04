package org.example.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import org.example.model.PasswordResetToken;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.EntityNotFoundException;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;

/**
 * Handles login, logout, and password recovery flows.
 */
public class AuthService {

  private final UserService userService;
  private final PasswordHasher passwordHasher;
  private final Map<String, PasswordResetToken> resetTokensByValue = new HashMap<>();

  /**
   * Creates an auth service.
   *
   * @param userService user service
   * @param passwordHasher password hasher
   */
  public AuthService(UserService userService, PasswordHasher passwordHasher) {
    if (userService == null || passwordHasher == null) {
      throw new ValidationException("AuthService dependencies must not be null");
    }
    this.userService = userService;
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
    User user = userService.findByIdentifier(identifier.trim())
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

  /**
   * Issues a password reset token for a registered identifier.
   *
   * @param identifier email or phone
   * @return issued token
   */
  public PasswordResetToken requestPasswordReset(String identifier) {
    if (identifier == null || identifier.isBlank()) {
      throw new ValidationException("Identifier must not be blank");
    }
    User user = userService.findByIdentifier(identifier.trim())
        .orElseThrow(() -> new EntityNotFoundException(
            "No account found for identifier: " + identifier));
    PasswordResetToken token = PasswordResetToken.issueFor(user);
    resetTokensByValue.put(token.getToken(), token);
    return token;
  }

  /**
   * Resets a password using a usable token.
   *
   * @param tokenValue token string
   * @param newRawPassword new plain password
   */
  public void resetPassword(String tokenValue, String newRawPassword) {
    if (tokenValue == null || tokenValue.isBlank()) {
      throw new ValidationException("Reset token must not be blank");
    }
    if (newRawPassword == null || newRawPassword.length() < User.MIN_PASSWORD_LENGTH) {
      throw new ValidationException(
          "Password must be at least " + User.MIN_PASSWORD_LENGTH + " characters");
    }
    PasswordResetToken token = resetTokensByValue.get(tokenValue.trim());
    if (token == null) {
      throw new EntityNotFoundException("Reset token not found: " + tokenValue);
    }
    if (!token.isUsable(LocalDateTime.now())) {
      throw new InvalidOperationException("Reset token is expired or already used");
    }
    token.getUser().changePasswordHash(passwordHasher.hash(newRawPassword));
    token.markUsed();
  }
}
