package org.example.model.valueobject;

import java.util.Objects;
import java.util.regex.Pattern;
import org.example.model.exception.ValidationException;

/**
 * Immutable validated email address stored in lowercase.
 */
public final class Email {

  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

  private final String value;

  private Email(String value) {
    this.value = value;
  }

  /**
   * Creates an email from a raw string.
   *
   * @param value email text
   * @return validated email
   */
  public static Email of(String value) {
    if (value == null || value.isBlank()) {
      throw new ValidationException("Email must not be blank");
    }
    String normalized = value.trim().toLowerCase();
    if (!EMAIL_PATTERN.matcher(normalized).matches()) {
      throw new ValidationException("Invalid email format: " + value);
    }
    return new Email(normalized);
  }

  /**
   * Returns the normalized email value.
   *
   * @return lowercase email
   */
  public String getValue() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Email email)) {
      return false;
    }
    return value.equals(email.value);
  }

  @Override
  public int hashCode() {
    return Objects.hash(value);
  }

  @Override
  public String toString() {
    return value;
  }
}
