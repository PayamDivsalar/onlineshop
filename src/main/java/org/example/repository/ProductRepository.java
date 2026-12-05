package org.example.repository;

import java.util.List;
import java.util.Optional;
import org.example.model.Product;

/**
 * Collection-style store of products.
 */
public interface ProductRepository {

  /**
   * Stores a newly created product.
   *
   * @param product product to store
   */
  void add(Product product);

  /**
   * Finds a product by id regardless of its active status.
   *
   * @param productId product identifier
   * @return matching product, if any
   */
  Optional<Product> findById(String productId);

  /**
   * Returns every stored product, active or not.
   *
   * @return all products
   */
  List<Product> findAll();
}
