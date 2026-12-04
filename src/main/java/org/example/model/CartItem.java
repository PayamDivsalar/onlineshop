package org.example.model;

import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;

/**
 * Quantity of a product currently held in a cart.
 */
public class CartItem {

  private final Product product;
  private int quantity;

  /**
   * Creates a cart item for a product and quantity.
   *
   * @param product product reference
   * @param quantity quantity at least 1
   */
  public CartItem(Product product, int quantity) {
    if (product == null) {
      throw new ValidationException("Cart item product must not be null");
    }
    if (quantity < 1) {
      throw new ValidationException("Cart item quantity must be at least 1: " + quantity);
    }
    this.product = product;
    this.quantity = quantity;
  }

  /**
   * Increases the quantity by the given amount.
   *
   * @param amount positive amount to add
   */
  public void increaseQuantity(int amount) {
    if (amount < 1) {
      throw new ValidationException("Increase amount must be at least 1: " + amount);
    }
    this.quantity += amount;
  }

  /**
   * Replaces the quantity with a new value.
   *
   * @param newQuantity quantity at least 1
   */
  public void updateQuantity(int newQuantity) {
    if (newQuantity < 1) {
      throw new ValidationException("Cart item quantity must be at least 1: " + newQuantity);
    }
    this.quantity = newQuantity;
  }

  /**
   * Returns the line subtotal.
   *
   * @return product price multiplied by quantity
   */
  public Money getSubtotal() {
    return product.getPrice().multiply(quantity);
  }

  /**
   * Returns the product.
   *
   * @return product
   */
  public Product getProduct() {
    return product;
  }

  /**
   * Returns the quantity.
   *
   * @return quantity
   */
  public int getQuantity() {
    return quantity;
  }
}
