package org.example.service;

import static org.example.service.Guards.requireUser;

import java.util.List;
import org.example.repository.ReviewRepository;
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

  private final ReviewRepository reviewRepository;
  private final ProductLookup productLookup;
  private final OrderLookup orderLookup;

  /**
   * Creates a review service.
   *
   * @param reviewRepository review store
   * @param productLookup product lookup
   * @param orderLookup order lookup
   */
  public ReviewService(
      ReviewRepository reviewRepository,
      ProductLookup productLookup,
      OrderLookup orderLookup) {
    if (reviewRepository == null || productLookup == null || orderLookup == null) {
      throw new ValidationException("ReviewService dependencies must not be null");
    }
    this.reviewRepository = reviewRepository;
    this.productLookup = productLookup;
    this.orderLookup = orderLookup;
  }

  /**
   * Adds a review for a purchased product.
   *
   * @param user author
   * @param productId product identifier
   * @param request review request
   */
  public void addReview(User user, String productId, ReviewRequest request) {
    requireUser(user);
    if (request == null) {
      throw new ValidationException("Review request must not be null");
    }
    if (!orderLookup.hasPurchased(user, productId)) {
      throw new InvalidOperationException(
          "User " + user.getId() + " has not purchased product " + productId);
    }
    if (reviewRepository.existsByAuthorAndProduct(user.getId(), productId)) {
      throw new DuplicateEntityException(
          "User " + user.getId() + " already reviewed product " + productId);
    }
    Product product = productLookup.findProductById(productId);
    ReviewContent content = ReviewContent.of(Rating.of(request.rating()), request.comment());
    Review review = Review.create(product, user, content);
    reviewRepository.add(review);
    product.recordRating(content.getRating());
  }

  /**
   * Returns reviews for a product.
   *
   * @param productId product identifier
   * @return reviews
   */
  public List<Review> getReviewsOf(String productId) {
    productLookup.findProductById(productId);
    return reviewRepository.findByProductId(productId);
  }
}
