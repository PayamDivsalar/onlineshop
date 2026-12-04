package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.example.model.exception.InsufficientStockException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.ProductDraft;
import org.example.model.valueobject.Rating;

/**
 * Sellable product with stock, pricing, and rating aggregates.
 */
public class Product {

  private final String id;
  private String name;
  private String description;
  private Money price;
  private int stockQuantity;
  private Category category;
  private String brand;
  private List<String> imageUrls;
  private boolean active;
  private final LocalDateTime createdAt;
  private int salesCount;
  private int ratingSum;
  private int ratingCount;

  private Product(ProductDraft draft) {
    this.id = UUID.randomUUID().toString();
    applyDraft(draft);
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.salesCount = 0;
    this.ratingSum = 0;
    this.ratingCount = 0;
  }

  /**
   * Creates a product from a validated draft.
   *
   * @param draft product draft
   * @return new product
   */
  public static Product create(ProductDraft draft) {
    if (draft == null) {
      throw new ValidationException("Product draft must not be null");
    }
    return new Product(draft);
  }

  /**
   * Updates mutable product fields from a draft.
   *
   * @param draft product draft
   */
  public void update(ProductDraft draft) {
    if (draft == null) {
      throw new ValidationException("Product draft must not be null");
    }
    applyDraft(draft);
  }

  /**
   * Activates this product.
   */
  public void activate() {
    this.active = true;
  }

  /**
   * Deactivates this product without affecting past orders.
   */
  public void deactivate() {
    this.active = false;
  }

  /**
   * Checks whether this product is active.
   *
   * @return true when active
   */
  public boolean isActive() {
    return active;
  }

  /**
   * Checks whether this product can be purchased.
   *
   * @return true when active and in stock
   */
  public boolean isPurchasable() {
    return active && stockQuantity > 0;
  }

  /**
   * Checks whether stock covers the requested quantity.
   *
   * @param quantity requested quantity
   * @return true when stock is sufficient
   */
  public boolean hasEnoughStock(int quantity) {
    return quantity >= 0 && stockQuantity >= quantity;
  }

  /**
   * Adjusts stock by a signed delta.
   *
   * @param quantityChange signed stock change
   */
  public void adjustStock(int quantityChange) {
    int updated = stockQuantity + quantityChange;
    if (updated < 0) {
      throw new InsufficientStockException(
          "Stock would become negative for product " + id
              + " with change " + quantityChange
              + " from " + stockQuantity);
    }
    this.stockQuantity = updated;
  }

  /**
   * Reduces stock by a positive quantity.
   *
   * @param quantity positive quantity to deduct
   */
  public void reduceStock(int quantity) {
    if (quantity < 1) {
      throw new ValidationException("Reduce quantity must be at least 1: " + quantity);
    }
    adjustStock(-quantity);
  }

  /**
   * Increases the recorded sales count.
   *
   * @param quantity sold quantity
   */
  public void increaseSalesCount(int quantity) {
    if (quantity < 1) {
      throw new ValidationException("Sales quantity must be at least 1: " + quantity);
    }
    this.salesCount += quantity;
  }

  /**
   * Records a new rating into the aggregates.
   *
   * @param rating rating value
   */
  public void recordRating(Rating rating) {
    if (rating == null) {
      throw new ValidationException("Rating must not be null");
    }
    this.ratingSum += rating.getValue();
    this.ratingCount += 1;
  }

  /**
   * Returns the average rating, or zero when none exist.
   *
   * @return average rating
   */
  public double getAverageRating() {
    if (ratingCount == 0) {
      return 0.0;
    }
    return (double) ratingSum / (double) ratingCount;
  }

  /**
   * Returns the product identifier.
   *
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the product name.
   *
   * @return name
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the product description.
   *
   * @return description
   */
  public String getDescription() {
    return description;
  }

  /**
   * Returns the product price.
   *
   * @return price
   */
  public Money getPrice() {
    return price;
  }

  /**
   * Returns the stock quantity.
   *
   * @return stock quantity
   */
  public int getStockQuantity() {
    return stockQuantity;
  }

  /**
   * Returns the category.
   *
   * @return category
   */
  public Category getCategory() {
    return category;
  }

  /**
   * Returns the brand.
   *
   * @return brand
   */
  public String getBrand() {
    return brand;
  }

  /**
   * Returns an unmodifiable list of image URLs.
   *
   * @return image urls
   */
  public List<String> getImageUrls() {
    return Collections.unmodifiableList(imageUrls);
  }

  /**
   * Returns the creation timestamp.
   *
   * @return created at
   */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /**
   * Returns the sales count.
   *
   * @return sales count
   */
  public int getSalesCount() {
    return salesCount;
  }

  /**
   * Returns the rating sum aggregate.
   *
   * @return rating sum
   */
  public int getRatingSum() {
    return ratingSum;
  }

  /**
   * Returns the rating count aggregate.
   *
   * @return rating count
   */
  public int getRatingCount() {
    return ratingCount;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Product product)) {
      return false;
    }
    return id.equals(product.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  private void applyDraft(ProductDraft draft) {
    this.name = draft.getName();
    this.description = draft.getDescription();
    this.price = draft.getPrice();
    this.stockQuantity = draft.getStockQuantity();
    this.category = draft.getCategory();
    this.brand = draft.getBrand();
    this.imageUrls = new ArrayList<>(draft.getImageUrls());
  }
}
