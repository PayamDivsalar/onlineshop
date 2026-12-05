package org.example.repository.memory;

import java.util.ArrayList;
import java.util.List;
import org.example.model.Review;
import org.example.repository.ReviewRepository;

public class InMemoryReviewRepository implements ReviewRepository {

  private final List<Review> reviews = new ArrayList<>();

  @Override
  public void add(Review review) {
    reviews.add(review);
  }

  @Override
  public List<Review> findByProductId(String productId) {
    return reviews.stream()
        .filter(review -> review.getProduct().getId().equals(productId))
        .toList();
  }

  @Override
  public boolean existsByAuthorAndProduct(String authorId, String productId) {
    return reviews.stream()
        .anyMatch(review -> review.getAuthor().getId().equals(authorId)
            && review.getProduct().getId().equals(productId));
  }
}