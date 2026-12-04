package org.example.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.Order;
import org.example.model.User;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.EntityNotFoundException;
import org.example.model.exception.ValidationException;

/**
 * Manages in-memory order placement and lookups.
 */
public class OrderService {

  private final Map<String, Order> ordersById = new HashMap<>();
  private final CartService cartService;

  /**
   * Creates an order service.
   *
   * @param cartService cart service
   */
  public OrderService(CartService cartService) {
    if (cartService == null) {
      throw new ValidationException("CartService must not be null");
    }
    this.cartService = cartService;
  }

  /**
   * Places an order from the user's cart using an owned address.
   *
   * @param user customer
   * @param addressId owned address identifier
   * @return placed order
   */
  public Order placeOrder(User user, String addressId) {
    requireUser(user);
    if (!user.ownsAddress(addressId)) {
      throw new AccessDeniedException(
          "Address " + addressId + " does not belong to user " + user.getId());
    }
    Address address = user.findAddress(addressId).orElseThrow(
        () -> new EntityNotFoundException("Address not found: " + addressId));
    Cart cart = cartService.getCart(user);
    Order order = Order.place(user, cart, address.toShippingAddress());
    ordersById.put(order.getId(), order);
    return order;
  }

  /**
   * Returns the user's orders newest first.
   *
   * @param user customer
   * @return orders
   */
  public List<Order> getOrdersOf(User user) {
    requireUser(user);
    return ordersById.values().stream()
        .filter(order -> order.isOwnedBy(user.getId()))
        .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
        .toList();
  }

  /**
   * Returns order details for the owner or rejects access.
   *
   * @param user customer
   * @param orderId order identifier
   * @return order
   */
  public Order getOrderDetails(User user, String orderId) {
    requireUser(user);
    Order order = findOrderById(orderId);
    if (!order.isOwnedBy(user.getId()) && !user.isAdmin()) {
      throw new AccessDeniedException(
          "Order " + orderId + " does not belong to user " + user.getId());
    }
    return order;
  }

  /**
   * Checks whether the user has a paid order containing the product.
   *
   * @param user customer
   * @param productId product identifier
   * @return true when purchased
   */
  public boolean hasPurchased(User user, String productId) {
    requireUser(user);
    return getOrdersOf(user).stream()
        .filter(Order::isPaid)
        .anyMatch(order -> order.containsProduct(productId));
  }

  /**
   * Returns all orders for an administrator.
   *
   * @param admin admin user
   * @return all orders
   */
  public List<Order> getAllOrders(User admin) {
    requireAdmin(admin);
    return ordersById.values().stream()
        .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
        .toList();
  }

  /**
   * Returns orders filtered by status for an administrator.
   *
   * @param admin admin user
   * @param status order status
   * @return filtered orders
   */
  public List<Order> getOrdersByStatus(User admin, OrderStatus status) {
    requireAdmin(admin);
    if (status == null) {
      throw new ValidationException("Order status must not be null");
    }
    return getAllOrders(admin).stream()
        .filter(order -> order.getStatus() == status)
        .toList();
  }

  /**
   * Returns an order for an administrator.
   *
   * @param admin admin user
   * @param orderId order identifier
   * @return order
   */
  public Order getOrderForAdmin(User admin, String orderId) {
    requireAdmin(admin);
    return findOrderById(orderId);
  }

  /**
   * Finds an order by id.
   *
   * @param orderId order identifier
   * @return order
   */
  public Order findOrderById(String orderId) {
    if (orderId == null || orderId.isBlank()) {
      throw new ValidationException("Order id must not be blank");
    }
    Order order = ordersById.get(orderId);
    if (order == null) {
      throw new EntityNotFoundException("Order not found: " + orderId);
    }
    return order;
  }

  private static void requireUser(User user) {
    if (user == null) {
      throw new ValidationException("User must not be null");
    }
  }

  private static void requireAdmin(User admin) {
    requireUser(admin);
    admin.assertAdmin();
  }
}
