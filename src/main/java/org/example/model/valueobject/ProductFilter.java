package org.example.model.valueobject;

import java.util.Objects;
import org.example.model.Product;
import org.example.model.exception.ValidationException;

/**
 * Immutable product search filter built via {@link Builder}.
 */
public final class ProductFilter {

  private final String categoryId;
  private final Money minPrice;
  private final Money maxPrice;
  private final String brand;
  private final Rating minRating;
  private final boolean inStockOnly;

  private ProductFilter(Builder builder) {
    this.categoryId = builder.categoryId;
    this.minPrice = builder.minPrice;
    this.maxPrice = builder.maxPrice;
    this.brand = builder.brand;
    this.minRating = builder.minRating;
    this.inStockOnly = builder.inStockOnly;
  }

  /**
   * Creates a new product filter builder.
   *
   * @return builder
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns a filter that matches every product.
   *
   * @return empty filter
   */
  public static ProductFilter none() {
    return builder().build();
  }

  /**
   * Checks whether a product matches this filter.
   *
   * @param product product to test
   * @return true when all configured criteria match
   */
  public boolean matches(Product product) {
    if (product == null) {
      return false;
    }
    if (categoryId != null && !categoryId.equals(product.getCategory().getId())) {
      return false;
    }
    if (minPrice != null && product.getPrice().compareTo(minPrice) < 0) {
      return false;
    }
    if (maxPrice != null && product.getPrice().compareTo(maxPrice) > 0) {
      return false;
    }
    if (brand != null && !brand.equalsIgnoreCase(product.getBrand())) {
      return false;
    }
    if (minRating != null && product.getAverageRating() < minRating.getValue()) {
      return false;
    }
    return !inStockOnly || product.hasEnoughStock(1);
  }

  /**
   * Returns the category id criterion.
   *
   * @return category id or null
   */
  public String getCategoryId() {
    return categoryId;
  }

  /**
   * Returns the minimum price criterion.
   *
   * @return min price or null
   */
  public Money getMinPrice() {
    return minPrice;
  }

  /**
   * Returns the maximum price criterion.
   *
   * @return max price or null
   */
  public Money getMaxPrice() {
    return maxPrice;
  }

  /**
   * Returns the brand criterion.
   *
   * @return brand or null
   */
  public String getBrand() {
    return brand;
  }

  /**
   * Returns the minimum rating criterion.
   *
   * @return min rating or null
   */
  public Rating getMinRating() {
    return minRating;
  }

  /**
   * Returns whether only in-stock products are accepted.
   *
   * @return true when in-stock only
   */
  public boolean isInStockOnly() {
    return inStockOnly;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof ProductFilter filter)) {
      return false;
    }
    return inStockOnly == filter.inStockOnly
        && Objects.equals(categoryId, filter.categoryId)
        && Objects.equals(minPrice, filter.minPrice)
        && Objects.equals(maxPrice, filter.maxPrice)
        && Objects.equals(brand, filter.brand)
        && Objects.equals(minRating, filter.minRating);
  }

  @Override
  public int hashCode() {
    return Objects.hash(categoryId, minPrice, maxPrice, brand, minRating, inStockOnly);
  }

  /**
   * Builder for validated product filters.
   */
  public static final class Builder {

    private String categoryId;
    private Money minPrice;
    private Money maxPrice;
    private String brand;
    private Rating minRating;
    private boolean inStockOnly;

    private Builder() {
    }

    /**
     * Sets the category id criterion.
     *
     * @param categoryId category identifier
     * @return this builder
     */
    public Builder categoryId(String categoryId) {
      this.categoryId = categoryId;
      return this;
    }

    /**
     * Sets the minimum price criterion.
     *
     * @param minPrice minimum price
     * @return this builder
     */
    public Builder minPrice(Money minPrice) {
      this.minPrice = minPrice;
      return this;
    }

    /**
     * Sets the maximum price criterion.
     *
     * @param maxPrice maximum price
     * @return this builder
     */
    public Builder maxPrice(Money maxPrice) {
      this.maxPrice = maxPrice;
      return this;
    }

    /**
     * Sets the brand criterion.
     *
     * @param brand brand name
     * @return this builder
     */
    public Builder brand(String brand) {
      this.brand = brand;
      return this;
    }

    /**
     * Sets the minimum rating criterion.
     *
     * @param minRating minimum rating
     * @return this builder
     */
    public Builder minRating(Rating minRating) {
      this.minRating = minRating;
      return this;
    }

    /**
     * Restricts matches to products with available stock.
     *
     * @return this builder
     */
    public Builder onlyInStock() {
      this.inStockOnly = true;
      return this;
    }

    /**
     * Builds a validated product filter.
     *
     * @return product filter
     */
    public ProductFilter build() {
      if (minPrice != null && maxPrice != null && minPrice.isGreaterThan(maxPrice)) {
        throw new ValidationException(
            "minPrice must be less than or equal to maxPrice: "
                + minPrice + " > " + maxPrice);
      }
      if (brand != null && brand.isBlank()) {
        this.brand = null;
      } else if (brand != null) {
        this.brand = brand.trim();
      }
      if (categoryId != null && categoryId.isBlank()) {
        this.categoryId = null;
      }
      return new ProductFilter(this);
    }
  }
}
