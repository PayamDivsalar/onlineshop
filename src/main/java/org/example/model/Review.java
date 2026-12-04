package org.example.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Rating;
import org.example.model.valueobject.ReviewContent;

/**
 * Product review authored by a customer.
 */
public class Review {

  private static final String DEFAULT_DISPLAY_NAME = "Customer";

  private final String id;
  private final Product product;
  private final User author;
  private final ReviewContent content;
  private final LocalDateTime createdAt;

  private Review(Product product, User author, ReviewContent content) {
    this.id = UUID.randomUUID().toString();
    this.product = product;
    this.author = author;
    this.content = content;
    this.createdAt = LocalDateTime.now();
  }

  /**
   * Creates a review for a product by an author.
   *
   * @param product reviewed product
   * @param author review author
   * @param content review content
   * @return review
   */
  public static Review create(Product product, User author, ReviewContent content) {
    if (product == null) {
      throw new ValidationException("Product must not be null");
    }
    if (author == null) {
      throw new ValidationException("Author must not be null");
    }
    if (content == null) {
      throw new ValidationException("Review content must not be null");
    }
    return new Review(product, author, content);
  }

  /**
   * Returns a privacy-safe display name using only the first name.
   *
   * @return display name
   */
  public String getAuthorDisplayName() {
    String fullName = author.getFullName();
    if (fullName == null || fullName.isBlank()) {
      return DEFAULT_DISPLAY_NAME;
    }
    String trimmed = fullName.trim();
    int spaceIndex = trimmed.indexOf(' ');
    if (spaceIndex < 0) {
      return trimmed;
    }
    return trimmed.substring(0, spaceIndex);
  }

  /**
   * Returns the review rating.
   *
   * @return rating
   */
  public Rating getRating() {
    return content.getRating();
  }

  /**
   * Returns the review comment.
   *
   * @return comment
   */
  public String getComment() {
    return content.getComment();
  }

  /**
   * Returns the review identifier.
   *
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the reviewed product.
   *
   * @return product
   */
  public Product getProduct() {
    return product;
  }

  /**
   * Returns the author.
   *
   * @return author
   */
  public User getAuthor() {
    return author;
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
    if (!(other instanceof Review review)) {
      return false;
    }
    return id.equals(review.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
