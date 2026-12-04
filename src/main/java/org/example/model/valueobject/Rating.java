package org.example.model.valueobject;

import java.util.Objects;
import org.example.model.exception.ValidationException;

/**
 * Immutable product rating between one and five inclusive.
 */
public final class Rating {

  /** Minimum allowed rating value. */
  public static final int MIN_VALUE = 1;

  /** Maximum allowed rating value. */
  public static final int MAX_VALUE = 5;

  private final int value;

  private Rating(int value) {
    this.value = value;
  }

  /**
   * Creates a rating from an integer value.
   *
   * @param value rating between MIN_VALUE and MAX_VALUE
   * @return validated rating
   */
  public static Rating of(int value) {
    if (value < MIN_VALUE || value > MAX_VALUE) {
      throw new ValidationException(
          "Rating must be between " + MIN_VALUE + " and " + MAX_VALUE + ": " + value);
    }
    return new Rating(value);
  }

  /**
   * Returns the rating value.
   *
   * @return rating integer
   */
  public int getValue() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Rating rating)) {
      return false;
    }
    return value == rating.value;
  }

  @Override
  public int hashCode() {
    return Objects.hash(value);
  }

  @Override
  public String toString() {
    return String.valueOf(value);
  }
}
