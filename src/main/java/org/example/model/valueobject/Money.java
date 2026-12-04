package org.example.model.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import org.example.model.exception.ValidationException;

/**
 * Immutable monetary amount with fixed scale of two decimal places.
 */
public final class Money implements Comparable<Money> {

  private static final int SCALE = 2;
  private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

  private final BigDecimal amount;

  private Money(BigDecimal amount) {
    if (amount == null) {
      throw new ValidationException("Money amount must not be null");
    }
    if (amount.compareTo(BigDecimal.ZERO) < 0) {
      throw new ValidationException("Money amount must not be negative: " + amount);
    }
    this.amount = amount.setScale(SCALE, ROUNDING);
  }

  /**
   * Creates money from a BigDecimal amount.
   *
   * @param amount non-negative amount
   * @return money value object
   */
  public static Money of(BigDecimal amount) {
    return new Money(amount);
  }

  /**
   * Creates money from a string amount.
   *
   * @param amount non-negative amount as string
   * @return money value object
   */
  public static Money of(String amount) {
    if (amount == null || amount.isBlank()) {
      throw new ValidationException("Money amount string must not be blank");
    }
    try {
      return new Money(new BigDecimal(amount.trim()));
    } catch (NumberFormatException exception) {
      throw new ValidationException("Invalid money amount: " + amount);
    }
  }

  /**
   * Returns a zero money amount.
   *
   * @return zero money
   */
  public static Money zero() {
    return new Money(BigDecimal.ZERO);
  }

  /**
   * Adds another money amount.
   *
   * @param other money to add
   * @return sum as new money
   */
  public Money add(Money other) {
    requireSameCurrencyPartner(other);
    return new Money(amount.add(other.amount));
  }

  /**
   * Multiplies this amount by an integer factor.
   *
   * @param factor non-negative multiplication factor
   * @return product as new money
   */
  public Money multiply(int factor) {
    if (factor < 0) {
      throw new ValidationException("Money factor must not be negative: " + factor);
    }
    return new Money(amount.multiply(BigDecimal.valueOf(factor)));
  }

  /**
   * Checks whether this amount is greater than another.
   *
   * @param other money to compare
   * @return true when this amount is greater
   */
  public boolean isGreaterThan(Money other) {
    requireSameCurrencyPartner(other);
    return amount.compareTo(other.amount) > 0;
  }

  /**
   * Checks whether this amount is zero.
   *
   * @return true when amount is zero
   */
  public boolean isZero() {
    return amount.compareTo(BigDecimal.ZERO) == 0;
  }

  /**
   * Compares this money to another by amount.
   *
   * @param other money to compare
   * @return comparison result
   */
  @Override
  public int compareTo(Money other) {
    requireSameCurrencyPartner(other);
    return amount.compareTo(other.amount);
  }

  /**
   * Returns the scaled amount.
   *
   * @return amount with scale 2
   */
  public BigDecimal getAmount() {
    return amount;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Money money)) {
      return false;
    }
    return amount.compareTo(money.amount) == 0;
  }

  @Override
  public int hashCode() {
    return Objects.hash(amount.stripTrailingZeros());
  }

  @Override
  public String toString() {
    return amount.toPlainString();
  }

  private void requireSameCurrencyPartner(Money other) {
    if (other == null) {
      throw new ValidationException("Money partner must not be null");
    }
  }
}
