package org.example.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.example.model.Category;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.enums.SortOption;
import org.example.model.exception.EntityNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.ProductDraft;
import org.example.model.valueobject.ProductFilter;
import org.example.service.request.ProductRequest;

/**
 * Manages in-memory products, search, and admin catalog changes.
 */
public class ProductService {

  /** Maximum allowed search query length. */
  public static final int MAX_SEARCH_QUERY_LENGTH = 100;

  private final Map<String, Product> productsById = new HashMap<>();
  private final CategoryService categoryService;

  /**
   * Creates a product service.
   *
   * @param categoryService category service
   */
  public ProductService(CategoryService categoryService) {
    if (categoryService == null) {
      throw new ValidationException("CategoryService must not be null");
    }
    this.categoryService = categoryService;
  }

  /**
   * Lists all active products.
   *
   * @return active products
   */
  public List<Product> listActiveProducts() {
    return productsById.values().stream().filter(Product::isActive).toList();
  }

  /**
   * Lists every product for an administrator, including inactive ones.
   *
   * @param admin admin user
   * @return all products sorted by name
   */
  public List<Product> listAllProducts(User admin) {
    requireAdmin(admin);
    return productsById.values().stream()
        .sorted(Comparator.comparing(Product::getName))
        .toList();
  }

  /**
   * Returns details for an active product.
   *
   * @param productId product identifier
   * @return product
   */
  public Product getProductDetails(String productId) {
    Product product = findProductById(productId);
    if (!product.isActive()) {
      throw new EntityNotFoundException("Active product not found: " + productId);
    }
    return product;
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
    return listActiveProducts().stream()
        .filter(product -> matchesKeyword(product, normalizedKeyword))
        .filter(effectiveFilter::matches)
        .sorted(comparatorFor(effectiveSort))
        .toList();
  }

  /**
   * Returns active products in a category.
   *
   * @param categoryId category identifier
   * @return active products
   */
  public List<Product> getActiveProductsByCategory(String categoryId) {
    Category category = categoryService.getCategoryById(categoryId);
    return listActiveProducts().stream()
        .filter(product -> product.getCategory().getId().equals(category.getId()))
        .toList();
  }

  /**
   * Creates a product as an administrator.
   *
   * @param admin admin user
   * @param request product request
   * @return created product
   */
  public Product createProduct(User admin, ProductRequest request) {
    requireAdmin(admin);
    Product product = Product.create(toDraft(request));
    productsById.put(product.getId(), product);
    return product;
  }

  /**
   * Updates a product as an administrator.
   *
   * @param admin admin user
   * @param productId product identifier
   * @param request product request
   */
  public void updateProduct(User admin, String productId, ProductRequest request) {
    requireAdmin(admin);
    Product product = findProductById(productId);
    product.update(toDraft(request));
  }

  /**
   * Deactivates a product as an administrator.
   *
   * @param admin admin user
   * @param productId product identifier
   */
  public void deactivateProduct(User admin, String productId) {
    requireAdmin(admin);
    findProductById(productId).deactivate();
  }

  /**
   * Finds a product by id without active-status restriction.
   *
   * @param productId product identifier
   * @return product
   */
  public Product findProductById(String productId) {
    if (productId == null || productId.isBlank()) {
      throw new ValidationException("Product id must not be blank");
    }
    Product product = productsById.get(productId);
    if (product == null) {
      throw new EntityNotFoundException("Product not found: " + productId);
    }
    return product;
  }

  private ProductDraft toDraft(ProductRequest request) {
    if (request == null) {
      throw new ValidationException("Product request must not be null");
    }
    Category category = categoryService.getCategoryById(request.categoryId());
    return ProductDraft.builder()
        .name(request.name())
        .description(request.description())
        .price(Money.of(request.price()))
        .stockQuantity(request.stockQuantity())
        .category(category)
        .brand(request.brand())
        .imageUrls(request.imageUrls())
        .build();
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

  private static Comparator<Product> comparatorFor(SortOption sortOption) {
    return switch (sortOption) {
      case CHEAPEST -> Comparator.comparing(Product::getPrice);
      case MOST_EXPENSIVE -> Comparator.comparing(Product::getPrice).reversed();
      case NEWEST -> Comparator.comparing(Product::getCreatedAt).reversed();
      case MOST_POPULAR -> Comparator.comparingInt(Product::getSalesCount).reversed();
      case HIGHEST_RATED -> Comparator.comparingDouble(Product::getAverageRating).reversed();
    };
  }

  private static void requireAdmin(User admin) {
    if (admin == null) {
      throw new ValidationException("Admin user must not be null");
    }
    admin.assertAdmin();
  }
}
