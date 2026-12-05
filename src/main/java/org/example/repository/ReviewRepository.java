package org.example.repository;

import java.util.List;
import org.example.model.Review;

/** Collection-style store of product reviews. */
public interface ReviewRepository {

  void add(Review review);

  List<Review> findByProductId(String productId);

  boolean existsByAuthorAndProduct(String authorId, String productId);
}