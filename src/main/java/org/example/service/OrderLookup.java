package org.example.service;

import org.example.model.Order;
import org.example.model.User;

/** Read-only order access for payment and review flows (ISP). */
public interface OrderLookup {

  Order getOrderDetails(User user, String orderId);

  Order findOrderById(String orderId);

  boolean hasPurchased(User user, String productId);
}