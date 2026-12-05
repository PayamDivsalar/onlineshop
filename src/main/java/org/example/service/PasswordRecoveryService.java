package org.example.service;

import java.time.LocalDateTime;
import org.example.model.PasswordResetToken;
import org.example.model.User;
import org.example.model.exception.EntityNotFoundException;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;
import org.example.repository.PasswordResetTokenRepository;

/**
 * Handles the forgotten-password flow: issuing reset tokens and applying new passwords.
 */
public class PasswordRecoveryService {

  private final UserLookup userLookup;
  private final PasswordHasher passwordHasher;
  private final PasswordResetTokenRepository tokenRepository;

  /**
   * Creates a password recovery service.
   *
   * @param userLookup user directory
   * @param passwordHasher password hasher
   * @param tokenRepository reset token store
   */
  public PasswordRecoveryService(
      UserLookup userLookup,
      PasswordHasher passwordHasher,
      PasswordResetTokenRepository tokenRepository) {
    if (userLookup == null || passwordHasher == null || tokenRepository == null) {
      throw new ValidationException("PasswordRecoveryService dependencies must not be null");
    }
    this.userLookup = userLookup;
    this.passwordHasher = passwordHasher;
    this.tokenRepository = tokenRepository;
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
    User user = userLookup.findByIdentifier(identifier.trim())
        .orElseThrow(() -> new EntityNotFoundException(
            "No account found for identifier: " + identifier));
    PasswordResetToken token = PasswordResetToken.issueFor(user);
    tokenRepository.add(token);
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
    PasswordResetToken token = tokenRepository.findByValue(tokenValue.trim())
        .orElseThrow(() -> new EntityNotFoundException("Reset token not found: " + tokenValue));
    if (!token.isUsable(LocalDateTime.now())) {
      throw new InvalidOperationException("Reset token is expired or already used");
    }
    token.getUser().changePasswordHash(passwordHasher.hash(newRawPassword));
    token.markUsed();
  }
}
