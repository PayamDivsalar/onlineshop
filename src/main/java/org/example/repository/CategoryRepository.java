package org.example.repository;

import java.util.List;
import java.util.Optional;
import org.example.model.Category;

/**
 * Collection-style store of product categories.
 */
public interface CategoryRepository {

  /**
   * Stores a newly created category.
   *
   * @param category category to store
   */
  void add(Category category);

  /**
   * Finds a category by id.
   *
   * @param categoryId category identifier
   * @return matching category, if any
   */
  Optional<Category> findById(String categoryId);

  /**
   * Returns every stored category.
   *
   * @return all categories
   */
  List<Category> findAll();
}
