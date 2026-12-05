package org.example.repository;

import java.util.List;
import java.util.Optional;
import org.example.model.Order;

/** Collection-style store of orders. */
public interface OrderRepository {

  void add(Order order);

  Optional<Order> findById(String orderId);

  List<Order> findAll();
}