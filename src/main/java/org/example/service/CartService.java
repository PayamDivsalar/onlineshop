package org.example.service;

import static org.example.service.Guards.requireUser;

import org.example.model.Cart;
import org.example.repository.CartRepository;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.exception.ValidationException;

/**
 * Manages in-memory shopping carts keyed by user id.
 */
public class CartService {

  private final CartRepository cartRepository;
  private final ProductLookup productLookup;

  /**
   * Creates a cart service.
   *
   * @param cartRepository cart store
   * @param productLookup product lookup
   */
  public CartService(CartRepository cartRepository, ProductLookup productLookup) {
    if (cartRepository == null || productLookup == null) {
      throw new ValidationException("CartService dependencies must not be null");
    }
    this.cartRepository = cartRepository;
    this.productLookup = productLookup;
  }

  /**
   * Returns the cart for the user, creating one when absent.
   *
   * @param user cart owner
   * @return cart
   */
  public Cart getCart(User user) {
    requireUser(user);
    return cartRepository.findByUserId(user.getId()).orElseGet(() -> {
      Cart cart = new Cart(user);
      cartRepository.save(cart);
      return cart;
    });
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
    Product product = productLookup.getProductDetails(productId);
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
}
