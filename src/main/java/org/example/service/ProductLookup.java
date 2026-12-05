package org.example.service;

import org.example.model.Product;

/**
 * Role interface for resolving a product by id.
 *
 * <p>Cart, inventory and review code only need to find a product; they do not need the
 * administrative create/update operations of {@link ProductService} (ISP).
 */
public interface ProductLookup {

  /**
   * Finds a product by id without active-status restriction.
   *
   * @param productId product identifier
   * @return product
   */
  Product findProductById(String productId);

  /**
   * Returns details for an active product.
   *
   * @param productId product identifier
   * @return active product
   */
  Product getProductDetails(String productId);
}
