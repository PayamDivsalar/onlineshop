package org.example.model.valueobject;

import java.util.Objects;
import org.example.model.enums.StockChangeReason;
import org.example.model.exception.ValidationException;

/**
 * Immutable stock quantity change with a recorded reason.
 */
public final class StockChange {

  private final int quantityChange;
  private final StockChangeReason reason;

  private StockChange(int quantityChange, StockChangeReason reason) {
    this.quantityChange = quantityChange;
    this.reason = reason;
  }

  /**
   * Creates a manual stock adjustment change.
   *
   * @param quantityChange non-zero quantity delta
   * @return stock change
   */
  public static StockChange manual(int quantityChange) {
    return of(quantityChange, StockChangeReason.MANUAL_ADJUSTMENT);
  }

  /**
   * Creates a paid-order deduction stored as a negative change.
   *
   * @param quantity positive ordered quantity
   * @return stock change with negative delta
   */
  public static StockChange forPaidOrder(int quantity) {
    if (quantity <= 0) {
      throw new ValidationException("Paid order quantity must be positive: " + quantity);
    }
    return of(-quantity, StockChangeReason.ORDER_PAID);
  }

  /**
   * Returns the quantity delta.
   *
   * @return quantity change
   */
  public int getQuantityChange() {
    return quantityChange;
  }

  /**
   * Returns the change reason.
   *
   * @return reason
   */
  public StockChangeReason getReason() {
    return reason;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof StockChange change)) {
      return false;
    }
    return quantityChange == change.quantityChange && reason == change.reason;
  }

  @Override
  public int hashCode() {
    return Objects.hash(quantityChange, reason);
  }

  private static StockChange of(int quantityChange, StockChangeReason reason) {
    if (quantityChange == 0) {
      throw new ValidationException("Stock quantity change must not be zero");
    }
    if (reason == null) {
      throw new ValidationException("Stock change reason must not be null");
    }
    return new StockChange(quantityChange, reason);
  }
}
