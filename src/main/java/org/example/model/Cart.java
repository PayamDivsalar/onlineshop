package org.example.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.example.model.exception.InsufficientStockException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;

/**
 * Shopping cart owned by a single customer.
 */
public class Cart {

  private final String id;
  private final User customer;
  private final List<CartItem> items;

  /**
   * Creates an empty cart for the given customer.
   *
   * @param customer cart owner
   */
  public Cart(User customer) {
    if (customer == null) {
      throw new ValidationException("Cart customer must not be null");
    }
    this.id = UUID.randomUUID().toString();
    this.customer = customer;
    this.items = new ArrayList<>();
  }

  /**
   * Adds a product quantity, merging with an existing line when present.
   *
   * @param product product to add
   * @param quantity quantity at least 1
   */
  public void addProduct(Product product, int quantity) {
    if (product == null) {
      throw new ValidationException("Product must not be null");
    }
    if (quantity < 1) {
      throw new ValidationException("Quantity must be at least 1: " + quantity);
    }
    if (!product.isPurchasable()) {
      throw new ValidationException("Product is not purchasable: " + product.getId());
    }
    Optional<CartItem> existing = findItem(product.getId());
    int resultingQuantity = existing.map(item -> item.getQuantity() + quantity).orElse(quantity);
    if (!product.hasEnoughStock(resultingQuantity)) {
      throw new InsufficientStockException(
          "Insufficient stock for product " + product.getId()
              + ": requested " + resultingQuantity
              + ", available " + product.getStockQuantity());
    }
    if (existing.isPresent()) {
      existing.get().increaseQuantity(quantity);
      return;
    }
    items.add(new CartItem(product, quantity));
  }

  /**
   * Changes the quantity of a cart line.
   *
   * @param productId product identifier
   * @param newQuantity quantity at least 1
   */
  public void changeQuantity(String productId, int newQuantity) {
    CartItem item = requireItem(productId);
    if (newQuantity < 1) {
      throw new ValidationException("Quantity must be at least 1: " + newQuantity);
    }
    if (!item.getProduct().hasEnoughStock(newQuantity)) {
      throw new InsufficientStockException(
          "Insufficient stock for product " + productId
              + ": requested " + newQuantity
              + ", available " + item.getProduct().getStockQuantity());
    }
    item.updateQuantity(newQuantity);
  }

  /**
   * Removes a product line from the cart.
   *
   * @param productId product identifier
   */
  public void removeProduct(String productId) {
    CartItem item = requireItem(productId);
    items.remove(item);
  }

  /**
   * Clears all cart items.
   */
  public void clear() {
    items.clear();
  }

  /**
   * Finds a cart item by product id.
   *
   * @param productId product identifier
   * @return optional cart item
   */
  public Optional<CartItem> findItem(String productId) {
    return items.stream()
        .filter(item -> item.getProduct().getId().equals(productId))
        .findFirst();
  }

  /**
   * Calculates the cart total from current product prices.
   *
   * @return total money
   */
  public Money calculateTotal() {
    Money total = Money.zero();
    for (CartItem item : items) {
      total = total.add(item.getSubtotal());
    }
    return total;
  }

  /**
   * Checks whether the cart has no items.
   *
   * @return true when empty
   */
  public boolean isEmpty() {
    return items.isEmpty();
  }

  /**
   * Checks whether this cart belongs to the given user.
   *
   * @param userId user identifier
   * @return true when owned
   */
  public boolean isOwnedBy(String userId) {
    return customer.getId().equals(userId);
  }

  /**
   * Returns an unmodifiable view of cart items.
   *
   * @return items
   */
  public List<CartItem> getItems() {
    return Collections.unmodifiableList(items);
  }

  /**
   * Returns the cart identifier.
   *
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the cart owner.
   *
   * @return customer
   */
  public User getCustomer() {
    return customer;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Cart cart)) {
      return false;
    }
    return id.equals(cart.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  private CartItem requireItem(String productId) {
    return findItem(productId).orElseThrow(
        () -> new ValidationException("Cart does not contain product: " + productId));
  }
}
