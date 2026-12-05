package org.example.service;

import org.example.model.Category;

/**
 * Role interface for resolving a category by id.
 *
 * <p>Product-related services only need this lookup, not category creation or listing (ISP).
 */
public interface CategoryLookup {

  /**
   * Returns a category by id.
   *
   * @param categoryId category identifier
   * @return category
   */
  Category getCategoryById(String categoryId);
}
