package org.example.model.valueobject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.example.model.Category;
import org.example.model.exception.ValidationException;

/**
 * Immutable draft used to create or update a product.
 */
public final class ProductDraft {

  private final String name;
  private final String description;
  private final Money price;
  private final int stockQuantity;
  private final Category category;
  private final String brand;
  private final List<String> imageUrls;

  private ProductDraft(Builder builder) {
    this.name = builder.name;
    this.description = builder.description;
    this.price = builder.price;
    this.stockQuantity = builder.stockQuantity;
    this.category = builder.category;
    this.brand = builder.brand;
    this.imageUrls = List.copyOf(builder.imageUrls);
  }

  /**
   * Creates a new product draft builder.
   *
   * @return builder
   */
  public static Builder builder() {
    return new Builder();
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
   * Returns the product category.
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
    return imageUrls;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof ProductDraft draft)) {
      return false;
    }
    return stockQuantity == draft.stockQuantity
        && name.equals(draft.name)
        && Objects.equals(description, draft.description)
        && price.equals(draft.price)
        && category.equals(draft.category)
        && Objects.equals(brand, draft.brand)
        && imageUrls.equals(draft.imageUrls);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, description, price, stockQuantity, category, brand, imageUrls);
  }

  /**
   * Builder for validated product drafts.
   */
  public static final class Builder {

    private String name;
    private String description = "";
    private Money price;
    private int stockQuantity;
    private Category category;
    private String brand = "";
    private List<String> imageUrls = new ArrayList<>();

    private Builder() {
    }

    /**
     * Sets the product name.
     *
     * @param name product name
     * @return this builder
     */
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    /**
     * Sets the product description.
     *
     * @param description description text
     * @return this builder
     */
    public Builder description(String description) {
      this.description = description;
      return this;
    }

    /**
     * Sets the product price.
     *
     * @param price money price
     * @return this builder
     */
    public Builder price(Money price) {
      this.price = price;
      return this;
    }

    /**
     * Sets the stock quantity.
     *
     * @param stockQuantity non-negative stock
     * @return this builder
     */
    public Builder stockQuantity(int stockQuantity) {
      this.stockQuantity = stockQuantity;
      return this;
    }

    /**
     * Sets the category.
     *
     * @param category product category
     * @return this builder
     */
    public Builder category(Category category) {
      this.category = category;
      return this;
    }

    /**
     * Sets the brand.
     *
     * @param brand brand name
     * @return this builder
     */
    public Builder brand(String brand) {
      this.brand = brand;
      return this;
    }

    /**
     * Sets the image URLs.
     *
     * @param imageUrls image url list
     * @return this builder
     */
    public Builder imageUrls(List<String> imageUrls) {
      this.imageUrls = imageUrls == null ? new ArrayList<>() : new ArrayList<>(imageUrls);
      return this;
    }

    /**
     * Builds a validated product draft.
     *
     * @return product draft
     */
    public ProductDraft build() {
      if (name == null || name.isBlank()) {
        throw new ValidationException("Product name must not be blank");
      }
      if (price == null) {
        throw new ValidationException("Product price must not be null");
      }
      if (stockQuantity < 0) {
        throw new ValidationException("Stock quantity must not be negative: " + stockQuantity);
      }
      if (category == null) {
        throw new ValidationException("Product category must not be null");
      }
      this.name = name.trim();
      this.description = description == null ? "" : description.trim();
      this.brand = brand == null ? "" : brand.trim();
      return new ProductDraft(this);
    }
  }
}
