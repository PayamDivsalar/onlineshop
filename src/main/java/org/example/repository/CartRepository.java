package org.example.repository;

import java.util.Optional;
import org.example.model.Cart;

/** Collection-style store of shopping carts keyed by owner. */
public interface CartRepository {

  Optional<Cart> findByUserId(String userId);

  void save(Cart cart);
}