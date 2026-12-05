package org.example.service;

import java.util.List;
import java.util.Locale;
import org.example.model.Category;
import org.example.model.Product;
import org.example.model.enums.SortOption;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.ProductFilter;
import org.example.repository.ProductRepository;

/**
 * Read-only queries over the active catalog: keyword search, filtering, sorting and category
 * browsing.
 */
public class ProductSearchService {

  /** Maximum allowed search query length. */
  public static final int MAX_SEARCH_QUERY_LENGTH = 100;

  private final ProductRepository productRepository;
  private final CategoryLookup categoryLookup;

  /**
   * Creates a product search service.
   *
   * @param productRepository product store
   * @param categoryLookup category lookup
   */
  public ProductSearchService(
      ProductRepository productRepository,
      CategoryLookup categoryLookup) {
    if (productRepository == null || categoryLookup == null) {
      throw new ValidationException("ProductSearchService dependencies must not be null");
    }
    this.productRepository = productRepository;
    this.categoryLookup = categoryLookup;
  }

  /**
   * Searches active products with optional filter and sort.
   *
   * @param keyword search keyword
   * @param filter product filter
   * @param sortOption sort option
   * @return matching products
   */
  public List<Product> searchProducts(
      String keyword,
      ProductFilter filter,
      SortOption sortOption) {
    String normalizedKeyword = normalizeKeyword(keyword);
    ProductFilter effectiveFilter = filter == null ? ProductFilter.none() : filter;
    SortOption effectiveSort = sortOption == null ? SortOption.NEWEST : sortOption;
    return activeProducts().stream()
        .filter(product -> matchesKeyword(product, normalizedKeyword))
        .filter(effectiveFilter::matches)
        .sorted(effectiveSort.comparator())
        .toList();
  }

  /**
   * Returns active products in a category.
   *
   * @param categoryId category identifier
   * @return active products
   */
  public List<Product> getActiveProductsByCategory(String categoryId) {
    Category category = categoryLookup.getCategoryById(categoryId);
    return activeProducts().stream()
        .filter(product -> product.getCategory().getId().equals(category.getId()))
        .toList();
  }

  private List<Product> activeProducts() {
    return productRepository.findAll().stream().filter(Product::isActive).toList();
  }

  private static String normalizeKeyword(String keyword) {
    if (keyword == null) {
      return "";
    }
    String trimmed = keyword.trim();
    if (trimmed.length() > MAX_SEARCH_QUERY_LENGTH) {
      throw new ValidationException(
          "Search query must be at most " + MAX_SEARCH_QUERY_LENGTH + " characters");
    }
    return trimmed.toLowerCase(Locale.ROOT);
  }

  private static boolean matchesKeyword(Product product, String keyword) {
    if (keyword.isEmpty()) {
      return true;
    }
    return product.getName().toLowerCase(Locale.ROOT).contains(keyword)
        || product.getDescription().toLowerCase(Locale.ROOT).contains(keyword)
        || product.getBrand().toLowerCase(Locale.ROOT).contains(keyword);
  }
}
