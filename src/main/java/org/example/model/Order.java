package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.PaymentAmountMismatchException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.OrderItem;
import org.example.model.valueobject.ShippingAddress;

/**
 * Customer order with snapshot line items and payment status.
 */
public class Order {

  private final String id;
  private final User customer;
  private final List<OrderItem> items;
  private final ShippingAddress shippingAddress;
  private OrderStatus status;
  private final Money totalAmount;
  private final LocalDateTime createdAt;

  private Order(
      User customer,
      List<OrderItem> items,
      ShippingAddress shippingAddress,
      Money totalAmount) {
    this.id = UUID.randomUUID().toString();
    this.customer = customer;
    this.items = List.copyOf(items);
    this.shippingAddress = shippingAddress;
    this.status = OrderStatus.PENDING_PAYMENT;
    this.totalAmount = totalAmount;
    this.createdAt = LocalDateTime.now();
  }

  /**
   * Places an order from a non-empty cart with purchasable items.
   *
   * @param customer order owner
   * @param cart source cart
   * @param shippingAddress shipping snapshot
   * @return pending payment order
   */
  public static Order place(User customer, Cart cart, ShippingAddress shippingAddress) {
    if (customer == null) {
      throw new ValidationException("Order customer must not be null");
    }
    if (cart == null) {
      throw new ValidationException("Cart must not be null");
    }
    if (shippingAddress == null) {
      throw new ValidationException("Shipping address must not be null");
    }
    if (cart.isEmpty()) {
      throw new ValidationException("Cannot place order with an empty cart");
    }
    if (!cart.isOwnedBy(customer.getId())) {
      throw new ValidationException("Cart does not belong to customer " + customer.getId());
    }
    List<OrderItem> orderItems = new ArrayList<>();
    Money total = Money.zero();
    for (CartItem cartItem : cart.getItems()) {
      Product product = cartItem.getProduct();
      if (!product.isPurchasable()) {
        throw new ValidationException("Product is not purchasable: " + product.getId());
      }
      if (!product.hasEnoughStock(cartItem.getQuantity())) {
        throw new ValidationException(
            "Insufficient stock for product " + product.getId()
                + ": requested " + cartItem.getQuantity()
                + ", available " + product.getStockQuantity());
      }
      OrderItem orderItem = OrderItem.from(cartItem);
      orderItems.add(orderItem);
      total = total.add(orderItem.getSubtotal());
    }
    return new Order(customer, orderItems, shippingAddress, total);
  }

  /**
   * Marks this order as paid when the amount matches and status allows it.
   *
   * @param paidAmount amount confirmed by payment
   */
  public void markAsPaid(Money paidAmount) {
    if (paidAmount == null) {
      throw new ValidationException("Paid amount must not be null");
    }
    if (status != OrderStatus.PENDING_PAYMENT) {
      throw new InvalidOperationException(
          "Order " + id + " cannot be marked paid from status " + status);
    }
    if (!totalAmount.equals(paidAmount)) {
      throw new PaymentAmountMismatchException(
          "Paid amount " + paidAmount + " does not match order total " + totalAmount);
    }
    this.status = OrderStatus.PAID;
  }

  /**
   * Checks whether this order is paid.
   *
   * @return true when paid
   */
  public boolean isPaid() {
    return status == OrderStatus.PAID;
  }

  /**
   * Checks whether this order is awaiting payment.
   *
   * @return true when pending payment
   */
  public boolean isPendingPayment() {
    return status == OrderStatus.PENDING_PAYMENT;
  }

  /**
   * Checks whether this order belongs to the given user.
   *
   * @param userId user identifier
   * @return true when owned
   */
  public boolean isOwnedBy(String userId) {
    return customer.getId().equals(userId);
  }

  /**
   * Checks whether this order contains the given product.
   *
   * @param productId product identifier
   * @return true when present
   */
  public boolean containsProduct(String productId) {
    return items.stream().anyMatch(item -> item.getProductId().equals(productId));
  }

  /**
   * Returns an unmodifiable list of order items.
   *
   * @return items
   */
  public List<OrderItem> getItems() {
    return Collections.unmodifiableList(items);
  }

  /**
   * Returns the order identifier.
   *
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the customer.
   *
   * @return customer
   */
  public User getCustomer() {
    return customer;
  }

  /**
   * Returns the shipping address snapshot.
   *
   * @return shipping address
   */
  public ShippingAddress getShippingAddress() {
    return shippingAddress;
  }

  /**
   * Returns the order status.
   *
   * @return status
   */
  public OrderStatus getStatus() {
    return status;
  }

  /**
   * Returns the order total amount.
   *
   * @return total amount
   */
  public Money getTotalAmount() {
    return totalAmount;
  }

  /**
   * Returns the creation timestamp.
   *
   * @return created at
   */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Order order)) {
      return false;
    }
    return id.equals(order.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
