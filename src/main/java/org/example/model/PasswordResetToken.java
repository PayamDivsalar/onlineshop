package org.example.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;

/**
 * One-time password reset token with limited validity.
 */
public class PasswordResetToken {

  /** Token validity window in minutes. */
  public static final int VALIDITY_MINUTES = 30;

  private final String token;
  private final User user;
  private final LocalDateTime expiresAt;
  private boolean used;

  private PasswordResetToken(User user) {
    this.token = UUID.randomUUID().toString();
    this.user = user;
    this.expiresAt = LocalDateTime.now().plusMinutes(VALIDITY_MINUTES);
    this.used = false;
  }

  /**
   * Issues a new reset token for the given user.
   *
   * @param user account owner
   * @return password reset token
   */
  public static PasswordResetToken issueFor(User user) {
    if (user == null) {
      throw new ValidationException("User must not be null");
    }
    return new PasswordResetToken(user);
  }

  /**
   * Checks whether this token can still be used at the given time.
   *
   * @param now current time
   * @return true when unused and not expired
   */
  public boolean isUsable(LocalDateTime now) {
    if (now == null) {
      throw new ValidationException("Current time must not be null");
    }
    return !used && !now.isAfter(expiresAt);
  }

  /**
   * Marks this token as used.
   */
  public void markUsed() {
    if (used) {
      throw new InvalidOperationException("Password reset token already used: " + token);
    }
    this.used = true;
  }

  /**
   * Returns the token value.
   *
   * @return token
   */
  public String getToken() {
    return token;
  }

  /**
   * Returns the associated user.
   *
   * @return user
   */
  public User getUser() {
    return user;
  }

  /**
   * Returns the expiration timestamp.
   *
   * @return expires at
   */
  public LocalDateTime getExpiresAt() {
    return expiresAt;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof PasswordResetToken resetToken)) {
      return false;
    }
    return token.equals(resetToken.token);
  }

  @Override
  public int hashCode() {
    return Objects.hash(token);
  }
}
