package org.example.cli;

import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Order;
import org.example.model.Product;
import org.example.model.Review;
import org.example.model.User;
import org.example.model.valueobject.OrderItem;

/**
 * Formats domain objects for console display without sensitive data.
 */
public class ConsoleFormatter {

  /**
   * Formats a compact product row.
   *
   * @param product product
   * @return formatted row
   */
  public String formatProductRow(Product product) {
    return String.format(
        CliMessages.PRODUCT_ROW_FORMAT,
        product.getId(),
        product.getName(),
        product.getPrice(),
        product.getStockQuantity(),
        product.getAverageRating());
  }

  /**
   * Formats detailed product information.
   *
   * @param product product
   * @return formatted details
   */
  public String formatProductDetails(Product product) {
    return String.format(
        CliMessages.PRODUCT_DETAILS_FORMAT,
        product.getId(),
        product.getName(),
        product.getBrand(),
        product.getCategory().getName(),
        product.getPrice(),
        product.getStockQuantity(),
        product.isActive(),
        product.getAverageRating(),
        product.getRatingCount(),
        product.getDescription());
  }

  /**
   * Formats a cart including totals.
   *
   * @param cart cart
   * @return formatted cart
   */
  public String formatCart(Cart cart) {
    if (cart.isEmpty()) {
      return CliMessages.CART_EMPTY;
    }
    StringBuilder builder = new StringBuilder();
    for (CartItem item : cart.getItems()) {
      builder.append(
          String.format(
              CliMessages.CART_ITEM_FORMAT,
              item.getProduct().getId(),
              item.getProduct().getName(),
              item.getQuantity(),
              item.getSubtotal()));
    }
    builder.append(String.format(CliMessages.CART_TOTAL_FORMAT, cart.calculateTotal()));
    return builder.toString();
  }

  /**
   * Formats an order summary.
   *
   * @param order order
   * @return formatted order
   */
  public String formatOrder(Order order) {
    StringBuilder builder = new StringBuilder();
    builder.append(
        String.format(
            CliMessages.ORDER_HEADER_FORMAT,
            order.getId(),
            order.getStatus(),
            order.getTotalAmount()));
    for (OrderItem item : order.getItems()) {
      builder.append(
          String.format(
              CliMessages.ORDER_LINE_FORMAT,
              item.getProductName(),
              item.getQuantity(),
              item.getUnitPrice()));
    }
    builder.append(
        String.format(
            CliMessages.ORDER_SHIP_TO_FORMAT,
            order.getShippingAddress().getRecipientName(),
            order.getShippingAddress().getCity()));
    return builder.toString();
  }

  /**
   * Formats a user profile without password data.
   *
   * @param user user
   * @return formatted profile
   */
  public String formatProfile(User user) {
    String email = user.getEmail()
        .map(value -> value.getValue())
        .orElse(CliMessages.MISSING_VALUE);
    String phone = user.getPhone()
        .map(value -> value.getValue())
        .orElse(CliMessages.MISSING_VALUE);
    return String.format(
        CliMessages.PROFILE_FORMAT,
        user.getId(),
        user.getFullName(),
        email,
        phone,
        user.getRole());
  }

  /**
   * Formats an address.
   *
   * @param address address
   * @return formatted address
   */
  public String formatAddress(Address address) {
    return String.format(
        CliMessages.ADDRESS_ROW_FORMAT,
        address.getId(),
        address.getTitle(),
        address.getRecipientName(),
        address.getCity(),
        address.getCountry(),
        address.isDefaultAddress());
  }

  /**
   * Formats a review with a privacy-safe author name.
   *
   * @param review review
   * @return formatted review
   */
  public String formatReview(Review review) {
    return String.format(
        CliMessages.REVIEW_FORMAT,
        review.getAuthorDisplayName(),
        review.getRating().getValue(),
        review.getComment());
  }

  /**
   * Formats inventory information for a product.
   *
   * @param product product
   * @return formatted inventory row
   */
  public String formatInventory(Product product) {
    return String.format(
        CliMessages.INVENTORY_ROW_FORMAT,
        product.getId(),
        product.getName(),
        product.getStockQuantity(),
        product.isActive());
  }
}
