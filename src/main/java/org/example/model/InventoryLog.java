package org.example.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.StockChange;

/**
 * Audit log entry for a product stock change.
 */
public class InventoryLog {

  private final String id;
  private final Product product;
  private final User changedBy;
  private final int quantityBefore;
  private final int quantityAfter;
  private final StockChange change;
  private final LocalDateTime createdAt;

  private InventoryLog(
      Product product,
      User changedBy,
      int quantityBefore,
      int quantityAfter,
      StockChange change) {
    this.id = UUID.randomUUID().toString();
    this.product = product;
    this.changedBy = changedBy;
    this.quantityBefore = quantityBefore;
    this.quantityAfter = quantityAfter;
    this.change = change;
    this.createdAt = LocalDateTime.now();
  }

  /**
   * Creates a log entry after a stock change has already been applied.
   *
   * @param product product whose stock changed
   * @param changedBy user who caused the change
   * @param change stock change details
   * @return inventory log
   */
  public static InventoryLog of(Product product, User changedBy, StockChange change) {
    if (product == null) {
      throw new ValidationException("Product must not be null");
    }
    if (changedBy == null) {
      throw new ValidationException("Changed-by user must not be null");
    }
    if (change == null) {
      throw new ValidationException("Stock change must not be null");
    }
    int quantityAfter = product.getStockQuantity();
    int quantityBefore = quantityAfter - change.getQuantityChange();
    return new InventoryLog(product, changedBy, quantityBefore, quantityAfter, change);
  }

  /**
   * Returns the log identifier.
   *
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the affected product.
   *
   * @return product
   */
  public Product getProduct() {
    return product;
  }

  /**
   * Returns the user who changed stock.
   *
   * @return changed by
   */
  public User getChangedBy() {
    return changedBy;
  }

  /**
   * Returns the quantity before the change.
   *
   * @return quantity before
   */
  public int getQuantityBefore() {
    return quantityBefore;
  }

  /**
   * Returns the quantity after the change.
   *
   * @return quantity after
   */
  public int getQuantityAfter() {
    return quantityAfter;
  }

  /**
   * Returns the stock change details.
   *
   * @return change
   */
  public StockChange getChange() {
    return change;
  }

  /**
   * Returns the creation timestamp.
   *
   * @return created at
   */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof InventoryLog log)) {
      return false;
    }
    return id.equals(log.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
