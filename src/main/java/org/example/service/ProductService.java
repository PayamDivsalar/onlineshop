package org.example.service;

import static org.example.service.Guards.requireAdmin;

import java.util.Comparator;
import java.util.List;
import org.example.model.Category;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.exception.EntityNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.ProductDraft;
import org.example.repository.ProductRepository;
import org.example.service.request.ProductRequest;

/**
 * Manages the product catalog: lookups and administrator changes.
 *
 * <p>Searching, filtering and sorting live in {@link ProductSearchService}.
 */
public class ProductService implements ProductLookup {

  private final ProductRepository productRepository;
  private final CategoryLookup categoryLookup;

  /**
   * Creates a product service.
   *
   * @param productRepository product store
   * @param categoryLookup category lookup
   */
  public ProductService(ProductRepository productRepository, CategoryLookup categoryLookup) {
    if (productRepository == null || categoryLookup == null) {
      throw new ValidationException("ProductService dependencies must not be null");
    }
    this.productRepository = productRepository;
    this.categoryLookup = categoryLookup;
  }

  /**
   * Lists all active products.
   *
   * @return active products
   */
  public List<Product> listActiveProducts() {
    return productRepository.findAll().stream().filter(Product::isActive).toList();
  }

  /**
   * Lists every product for an administrator, including inactive ones.
   *
   * @param admin admin user
   * @return all products sorted by name
   */
  public List<Product> listAllProducts(User admin) {
    requireAdmin(admin);
    return productRepository.findAll().stream()
        .sorted(Comparator.comparing(Product::getName))
        .toList();
  }

  /**
   * Returns details for an active product.
   *
   * @param productId product identifier
   * @return product
   */
  @Override
  public Product getProductDetails(String productId) {
    Product product = findProductById(productId);
    if (!product.isActive()) {
      throw new EntityNotFoundException("Active product not found: " + productId);
    }
    return product;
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
    productRepository.add(product);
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
  @Override
  public Product findProductById(String productId) {
    if (productId == null || productId.isBlank()) {
      throw new ValidationException("Product id must not be blank");
    }
    return productRepository.findById(productId)
        .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productId));
  }

  private ProductDraft toDraft(ProductRequest request) {
    if (request == null) {
      throw new ValidationException("Product request must not be null");
    }
    Category category = categoryLookup.getCategoryById(request.categoryId());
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
}
