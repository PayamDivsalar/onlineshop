package org.example.model.valueobject;

import java.util.Objects;
import java.util.regex.Pattern;
import org.example.model.exception.ValidationException;

/**
 * Immutable validated phone number.
 */
public final class PhoneNumber {

  private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");

  private final String value;

  private PhoneNumber(String value) {
    this.value = value;
  }

  /**
   * Creates a phone number from a raw string.
   *
   * @param value phone text
   * @return validated phone number
   */
  public static PhoneNumber of(String value) {
    if (value == null || value.isBlank()) {
      throw new ValidationException("Phone number must not be blank");
    }
    String normalized = value.trim();
    if (!PHONE_PATTERN.matcher(normalized).matches()) {
      throw new ValidationException("Invalid phone number format: " + value);
    }
    return new PhoneNumber(normalized);
  }

  /**
   * Returns the phone number value.
   *
   * @return phone number text
   */
  public String getValue() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof PhoneNumber phoneNumber)) {
      return false;
    }
    return value.equals(phoneNumber.value);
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
