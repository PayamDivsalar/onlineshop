package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.Cart;
import org.example.repository.CartRepository;

public class InMemoryCartRepository implements CartRepository {

  private final Map<String, Cart> cartsByUserId = new HashMap<>();

  @Override
  public Optional<Cart> findByUserId(String userId) {
    return Optional.ofNullable(cartsByUserId.get(userId));
  }

  @Override
  public void save(Cart cart) {
    cartsByUserId.put(cart.getCustomer().getId(), cart);
  }
}