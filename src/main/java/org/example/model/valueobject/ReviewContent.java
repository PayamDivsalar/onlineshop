package org.example.model.valueobject;

import java.util.Objects;
import org.example.model.exception.ValidationException;

/**
 * Immutable review payload containing rating and comment text.
 */
public final class ReviewContent {

  /** Maximum allowed comment length. */
  public static final int MAX_COMMENT_LENGTH = 500;

  private final Rating rating;
  private final String comment;

  private ReviewContent(Rating rating, String comment) {
    this.rating = rating;
    this.comment = comment;
  }

  /**
   * Creates review content from rating and comment.
   *
   * @param rating review rating
   * @param comment non-empty comment up to MAX_COMMENT_LENGTH
   * @return validated review content
   */
  public static ReviewContent of(Rating rating, String comment) {
    if (rating == null) {
      throw new ValidationException("Review rating must not be null");
    }
    if (comment == null || comment.isBlank()) {
      throw new ValidationException("Review comment must not be blank");
    }
    String trimmed = comment.trim();
    if (trimmed.length() > MAX_COMMENT_LENGTH) {
      throw new ValidationException(
          "Review comment must be at most " + MAX_COMMENT_LENGTH + " characters");
    }
    return new ReviewContent(rating, trimmed);
  }

  /**
   * Returns the rating.
   *
   * @return rating
   */
  public Rating getRating() {
    return rating;
  }

  /**
   * Returns the comment text.
   *
   * @return comment
   */
  public String getComment() {
    return comment;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof ReviewContent content)) {
      return false;
    }
    return rating.equals(content.rating) && comment.equals(content.comment);
  }

  @Override
  public int hashCode() {
    return Objects.hash(rating, comment);
  }
}
