package org.example.model.valueobject;

import java.util.Objects;
import org.example.model.CartItem;
import org.example.model.exception.ValidationException;

/**
 * Immutable order line snapshot captured from a cart item.
 */
public final class OrderItem {

  private final String productId;
  private final String productName;
  private final Money unitPrice;
  private final int quantity;

  private OrderItem(String productId, String productName, Money unitPrice, int quantity) {
    this.productId = productId;
    this.productName = productName;
    this.unitPrice = unitPrice;
    this.quantity = quantity;
  }

  /**
   * Creates an order item snapshot from a cart item.
   *
   * @param cartItem source cart item
   * @return order item snapshot
   */
  public static OrderItem from(CartItem cartItem) {
    if (cartItem == null) {
      throw new ValidationException("Cart item must not be null");
    }
    return new OrderItem(
        cartItem.getProduct().getId(),
        cartItem.getProduct().getName(),
        cartItem.getProduct().getPrice(),
        cartItem.getQuantity());
  }

  /**
   * Returns the line subtotal.
   *
   * @return unit price multiplied by quantity
   */
  public Money getSubtotal() {
    return unitPrice.multiply(quantity);
  }

  /**
   * Returns the product identifier.
   *
   * @return product id
   */
  public String getProductId() {
    return productId;
  }

  /**
   * Returns the product name snapshot.
   *
   * @return product name
   */
  public String getProductName() {
    return productName;
  }

  /**
   * Returns the unit price snapshot.
   *
   * @return unit price
   */
  public Money getUnitPrice() {
    return unitPrice;
  }

  /**
   * Returns the ordered quantity.
   *
   * @return quantity
   */
  public int getQuantity() {
    return quantity;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof OrderItem item)) {
      return false;
    }
    return quantity == item.quantity
        && productId.equals(item.productId)
        && productName.equals(item.productName)
        && unitPrice.equals(item.unitPrice);
  }

  @Override
  public int hashCode() {
    return Objects.hash(productId, productName, unitPrice, quantity);
  }
}
