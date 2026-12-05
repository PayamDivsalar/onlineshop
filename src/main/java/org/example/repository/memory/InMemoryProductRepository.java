package org.example.repository.memory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.Product;
import org.example.repository.ProductRepository;

/**
 * In-memory {@link ProductRepository} backed by a map keyed by product id.
 */
public class InMemoryProductRepository implements ProductRepository {

  private final Map<String, Product> productsById = new HashMap<>();

  @Override
  public void add(Product product) {
    productsById.put(product.getId(), product);
  }

  @Override
  public Optional<Product> findById(String productId) {
    return Optional.ofNullable(productsById.get(productId));
  }

  @Override
  public List<Product> findAll() {
    return List.copyOf(productsById.values());
  }
}
