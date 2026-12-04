package org.example.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.example.model.Category;
import org.example.model.exception.EntityNotFoundException;
import org.example.model.exception.ValidationException;

/**
 * Manages in-memory product categories.
 */
public class CategoryService {

  private final Map<String, Category> categoriesById = new HashMap<>();

  /**
   * Creates and stores a category.
   *
   * @param name category name
   * @return created category
   */
  public Category createCategory(String name) {
    Category category = new Category(name);
    categoriesById.put(category.getId(), category);
    return category;
  }

  /**
   * Returns all active categories.
   *
   * @return active categories
   */
  public List<Category> getActiveCategories() {
    return categoriesById.values().stream().filter(Category::isActive).toList();
  }

  /**
   * Returns a category by id.
   *
   * @param categoryId category identifier
   * @return category
   */
  public Category getCategoryById(String categoryId) {
    if (categoryId == null || categoryId.isBlank()) {
      throw new ValidationException("Category id must not be blank");
    }
    Category category = categoriesById.get(categoryId);
    if (category == null) {
      throw new EntityNotFoundException("Category not found: " + categoryId);
    }
    return category;
  }
}
