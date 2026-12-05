package org.example.cli;

import java.util.List;
import org.example.model.Category;
import org.example.model.Product;
import org.example.model.Review;
import org.example.model.enums.SortOption;
import org.example.model.exception.DomainException;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.ProductFilter;
import org.example.model.valueobject.Rating;
import org.example.service.CategoryService;
import org.example.service.ProductSearchService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.request.ReviewRequest;

/**
 * Catalog browsing, search, filter, and review menu.
 */
public class CatalogMenu {

  private static final int MENU_OPTION_BACK = 0;
  private static final int MENU_OPTION_LIST_PRODUCTS = 1;
  private static final int MENU_OPTION_PRODUCT_DETAILS = 2;
  private static final int MENU_OPTION_SEARCH = 3;
  private static final int MENU_OPTION_FILTER_SORT = 4;
  private static final int MENU_OPTION_BROWSE_CATEGORIES = 5;
  private static final int MENU_OPTION_ADD_REVIEW = 6;

  private static final int SORT_CHOICE_CHEAPEST = 1;
  private static final int SORT_CHOICE_MOST_EXPENSIVE = 2;
  private static final int SORT_CHOICE_NEWEST = 3;
  private static final int SORT_CHOICE_MOST_POPULAR = 4;
  private static final int SORT_CHOICE_HIGHEST_RATED = 5;

  private final ProductService productService;
  private final ProductSearchService productSearchService;
  private final CategoryService categoryService;
  private final ReviewService reviewService;
  private final ConsoleIO io;
  private final SessionContext sessionContext;
  private final ConsoleFormatter formatter;

  /**
   * Creates the catalog menu.
   *
   * @param productService product service
   * @param productSearchService product search service
   * @param categoryService category service
   * @param reviewService review service
   * @param io console IO
   * @param sessionContext session context
   * @param formatter console formatter
   */
  public CatalogMenu(
      ProductService productService,
      ProductSearchService productSearchService,
      CategoryService categoryService,
      ReviewService reviewService,
      ConsoleIO io,
      SessionContext sessionContext,
      ConsoleFormatter formatter) {
    this.productService = productService;
    this.productSearchService = productSearchService;
    this.categoryService = categoryService;
    this.reviewService = reviewService;
    this.io = io;
    this.sessionContext = sessionContext;
    this.formatter = formatter;
  }

  /**
   * Shows the catalog submenu.
   */
  public void show() {
    while (true) {
      io.printHeader(CliMessages.CATALOG_MENU);
      io.printLine(CliMessages.MENU_LIST_PRODUCTS);
      io.printLine(CliMessages.MENU_PRODUCT_DETAILS);
      io.printLine(CliMessages.MENU_SEARCH);
      io.printLine(CliMessages.MENU_FILTER_SORT);
      io.printLine(CliMessages.MENU_BROWSE_CATEGORIES);
      io.printLine(CliMessages.MENU_ADD_REVIEW);
      io.printLine(CliMessages.MENU_BACK);
      int choice = io.readInt(CliMessages.PROMPT_CHOICE);
      switch (choice) {
        case MENU_OPTION_LIST_PRODUCTS -> listProducts();
        case MENU_OPTION_PRODUCT_DETAILS -> showProductDetails();
        case MENU_OPTION_SEARCH -> search();
        case MENU_OPTION_FILTER_SORT -> filterAndSort();
        case MENU_OPTION_BROWSE_CATEGORIES -> browseCategories();
        case MENU_OPTION_ADD_REVIEW -> addReview();
        case MENU_OPTION_BACK -> {
          return;
        }
        default -> io.printError(CliMessages.INVALID_MENU_CHOICE);
      }
    }
  }

  /**
   * Lists active products.
   */
  public void listProducts() {
    try {
      printProducts(productService.listActiveProducts());
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Shows product details and reviews.
   */
  public void showProductDetails() {
    try {
      String productId = io.readLine(CliMessages.PROMPT_PRODUCT_ID);
      Product product = productService.getProductDetails(productId);
      io.printLine(formatter.formatProductDetails(product));
      List<Review> reviews = reviewService.getReviewsOf(productId);
      if (reviews.isEmpty()) {
        io.printLine(CliMessages.EMPTY_LIST);
      } else {
        for (Review review : reviews) {
          io.printLine(formatter.formatReview(review));
        }
      }
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Searches products by keyword.
   */
  public void search() {
    try {
      String keyword = io.readLine(CliMessages.PROMPT_KEYWORD);
      printProducts(productSearchService.searchProducts(
          keyword,
          ProductFilter.none(),
          SortOption.NEWEST));
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Filters and sorts products.
   */
  public void filterAndSort() {
    try {
      String categoryId = io.readLine(CliMessages.PROMPT_CATEGORY_ID_OPTIONAL);
      String minPriceRaw = io.readLine(CliMessages.PROMPT_MIN_PRICE_OPTIONAL);
      String maxPriceRaw = io.readLine(CliMessages.PROMPT_MAX_PRICE_OPTIONAL);
      String brand = io.readLine(CliMessages.PROMPT_BRAND_OPTIONAL);
      String minRatingRaw = io.readLine(CliMessages.PROMPT_MIN_RATING_OPTIONAL);
      boolean inStockOnly = io.readConfirmation(CliMessages.PROMPT_IN_STOCK_ONLY);
      ProductFilter.Builder builder = ProductFilter.builder();
      if (!categoryId.isBlank()) {
        builder.categoryId(categoryId);
      }
      if (!minPriceRaw.isBlank()) {
        builder.minPrice(Money.of(minPriceRaw));
      }
      if (!maxPriceRaw.isBlank()) {
        builder.maxPrice(Money.of(maxPriceRaw));
      }
      if (!brand.isBlank()) {
        builder.brand(brand);
      }
      if (!minRatingRaw.isBlank()) {
        builder.minRating(Rating.of(Integer.parseInt(minRatingRaw)));
      }
      if (inStockOnly) {
        builder.onlyInStock();
      }
      io.printLine(CliMessages.SORT_OPTIONS_HINT);
      int sortChoice = io.readInt(CliMessages.PROMPT_SORT);
      SortOption sortOption = switch (sortChoice) {
        case SORT_CHOICE_CHEAPEST -> SortOption.CHEAPEST;
        case SORT_CHOICE_MOST_EXPENSIVE -> SortOption.MOST_EXPENSIVE;
        case SORT_CHOICE_NEWEST -> SortOption.NEWEST;
        case SORT_CHOICE_MOST_POPULAR -> SortOption.MOST_POPULAR;
        case SORT_CHOICE_HIGHEST_RATED -> SortOption.HIGHEST_RATED;
        default -> SortOption.NEWEST;
      };
      printProducts(productSearchService.searchProducts("", builder.build(), sortOption));
    } catch (DomainException | NumberFormatException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Browses categories and their products.
   */
  public void browseCategories() {
    try {
      List<Category> categories = categoryService.getActiveCategories();
      if (categories.isEmpty()) {
        io.printLine(CliMessages.EMPTY_LIST);
        return;
      }
      for (Category category : categories) {
        io.printLine(
            String.format(CliMessages.ID_NAME_FORMAT, category.getId(), category.getName()));
      }
      String categoryId = io.readLine(CliMessages.PROMPT_CATEGORY_ID);
      printProducts(productSearchService.getActiveProductsByCategory(categoryId));
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Adds a review for a purchased product.
   */
  public void addReview() {
    try {
      String productId = io.readLine(CliMessages.PROMPT_PRODUCT_ID);
      int rating = io.readInt(CliMessages.PROMPT_RATING);
      String comment = io.readLine(CliMessages.PROMPT_COMMENT);
      reviewService.addReview(
          sessionContext.requireUser(),
          productId,
          new ReviewRequest(rating, comment));
      io.printLine(CliMessages.REVIEW_ADDED);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  private void printProducts(List<Product> products) {
    if (products.isEmpty()) {
      io.printLine(CliMessages.EMPTY_LIST);
      return;
    }
    for (Product product : products) {
      io.printLine(formatter.formatProductRow(product));
    }
  }
}
