package org.example.repository.memory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.Order;
import org.example.repository.OrderRepository;

public class InMemoryOrderRepository implements OrderRepository {

  private final Map<String, Order> ordersById = new HashMap<>();

  @Override
  public void add(Order order) {
    ordersById.put(order.getId(), order);
  }

  @Override
  public Optional<Order> findById(String orderId) {
    return Optional.ofNullable(ordersById.get(orderId));
  }

  @Override
  public List<Order> findAll() {
    return List.copyOf(ordersById.values());
  }
}