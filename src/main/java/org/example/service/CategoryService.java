package org.example.service;

import java.util.List;
import org.example.model.Category;
import org.example.model.exception.EntityNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.repository.CategoryRepository;

/**
 * Manages product categories.
 */
public class CategoryService implements CategoryLookup {

  private final CategoryRepository categoryRepository;

  /**
   * Creates a category service.
   *
   * @param categoryRepository category store
   */
  public CategoryService(CategoryRepository categoryRepository) {
    if (categoryRepository == null) {
      throw new ValidationException("CategoryRepository must not be null");
    }
    this.categoryRepository = categoryRepository;
  }

  /**
   * Creates and stores a category.
   *
   * @param name category name
   * @return created category
   */
  public Category createCategory(String name) {
    Category category = new Category(name);
    categoryRepository.add(category);
    return category;
  }

  /**
   * Returns all active categories.
   *
   * @return active categories
   */
  public List<Category> getActiveCategories() {
    return categoryRepository.findAll().stream().filter(Category::isActive).toList();
  }

  /**
   * Returns a category by id.
   *
   * @param categoryId category identifier
   * @return category
   */
  @Override
  public Category getCategoryById(String categoryId) {
    if (categoryId == null || categoryId.isBlank()) {
      throw new ValidationException("Category id must not be blank");
    }
    return categoryRepository.findById(categoryId)
        .orElseThrow(() -> new EntityNotFoundException("Category not found: " + categoryId));
  }
}
