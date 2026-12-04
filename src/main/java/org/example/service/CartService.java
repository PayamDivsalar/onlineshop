package org.example.service;

import java.util.HashMap;
import java.util.Map;
import org.example.model.Cart;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.exception.ValidationException;

/**
 * Manages in-memory shopping carts keyed by user id.
 */
public class CartService {

  private final Map<String, Cart> cartsByUserId = new HashMap<>();
  private final ProductService productService;

  /**
   * Creates a cart service.
   *
   * @param productService product service
   */
  public CartService(ProductService productService) {
    if (productService == null) {
      throw new ValidationException("ProductService must not be null");
    }
    this.productService = productService;
  }

  /**
   * Returns the cart for the user, creating one when absent.
   *
   * @param user cart owner
   * @return cart
   */
  public Cart getCart(User user) {
    requireUser(user);
    return cartsByUserId.computeIfAbsent(user.getId(), ignored -> new Cart(user));
  }

  /**
   * Adds a product quantity to the user's cart.
   *
   * @param user cart owner
   * @param productId product identifier
   * @param quantity quantity to add
   */
  public void addToCart(User user, String productId, int quantity) {
    Cart cart = getCart(user);
    Product product = productService.getProductDetails(productId);
    cart.addProduct(product, quantity);
  }

  /**
   * Changes the quantity of a cart line.
   *
   * @param user cart owner
   * @param productId product identifier
   * @param newQuantity new quantity
   */
  public void changeQuantity(User user, String productId, int newQuantity) {
    getCart(user).changeQuantity(productId, newQuantity);
  }

  /**
   * Removes a product from the cart.
   *
   * @param user cart owner
   * @param productId product identifier
   */
  public void removeFromCart(User user, String productId) {
    getCart(user).removeProduct(productId);
  }

  /**
   * Clears the user's cart.
   *
   * @param user cart owner
   */
  public void clearCart(User user) {
    getCart(user).clear();
  }

  private static void requireUser(User user) {
    if (user == null) {
      throw new ValidationException("User must not be null");
    }
  }
}
