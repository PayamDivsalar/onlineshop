package org.example.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.example.model.Product;
import org.example.model.Review;
import org.example.model.User;
import org.example.model.exception.DuplicateEntityException;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Rating;
import org.example.model.valueobject.ReviewContent;
import org.example.service.request.ReviewRequest;

/**
 * Manages product reviews with purchase verification.
 */
public class ReviewService {

  private final Map<String, Review> reviewsById = new HashMap<>();
  private final ProductService productService;
  private final OrderService orderService;

  /**
   * Creates a review service.
   *
   * @param productService product service
   * @param orderService order service
   */
  public ReviewService(ProductService productService, OrderService orderService) {
    if (productService == null || orderService == null) {
      throw new ValidationException("ReviewService dependencies must not be null");
    }
    this.productService = productService;
    this.orderService = orderService;
  }

  /**
   * Adds a review for a purchased product.
   *
   * @param user author
   * @param productId product identifier
   * @param request review request
   */
  public void addReview(User user, String productId, ReviewRequest request) {
    if (user == null) {
      throw new ValidationException("User must not be null");
    }
    if (request == null) {
      throw new ValidationException("Review request must not be null");
    }
    if (!orderService.hasPurchased(user, productId)) {
      throw new InvalidOperationException(
          "User " + user.getId() + " has not purchased product " + productId);
    }
    boolean alreadyReviewed = reviewsById.values().stream()
        .anyMatch(review -> review.getAuthor().getId().equals(user.getId())
            && review.getProduct().getId().equals(productId));
    if (alreadyReviewed) {
      throw new DuplicateEntityException(
          "User " + user.getId() + " already reviewed product " + productId);
    }
    Product product = productService.findProductById(productId);
    ReviewContent content = ReviewContent.of(Rating.of(request.rating()), request.comment());
    Review review = Review.create(product, user, content);
    reviewsById.put(review.getId(), review);
    product.recordRating(content.getRating());
  }

  /**
   * Returns reviews for a product.
   *
   * @param productId product identifier
   * @return reviews
   */
  public List<Review> getReviewsOf(String productId) {
    productService.findProductById(productId);
    return reviewsById.values().stream()
        .filter(review -> review.getProduct().getId().equals(productId))
        .toList();
  }
}
