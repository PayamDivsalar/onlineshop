package org.example.repository.memory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.Category;
import org.example.repository.CategoryRepository;

/**
 * In-memory {@link CategoryRepository} backed by a map keyed by category id.
 */
public class InMemoryCategoryRepository implements CategoryRepository {

  private final Map<String, Category> categoriesById = new HashMap<>();

  @Override
  public void add(Category category) {
    categoriesById.put(category.getId(), category);
  }

  @Override
  public Optional<Category> findById(String categoryId) {
    return Optional.ofNullable(categoriesById.get(categoryId));
  }

  @Override
  public List<Category> findAll() {
    return List.copyOf(categoriesById.values());
  }
}
