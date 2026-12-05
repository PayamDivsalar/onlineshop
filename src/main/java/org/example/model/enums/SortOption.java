package org.example.model.enums;

import java.util.Comparator;
import org.example.model.Product;

/**
 * Supported product listing sort options.
 *
 * <p>Each constant carries its own ordering, so adding a new sort option is a change to this enum
 * only; the search service never switches on the option (OCP).
 */
public enum SortOption {
  CHEAPEST(Comparator.comparing(Product::getPrice)),
  MOST_EXPENSIVE(Comparator.comparing(Product::getPrice).reversed()),
  NEWEST(Comparator.comparing(Product::getCreatedAt).reversed()),
  MOST_POPULAR(Comparator.comparingInt(Product::getSalesCount).reversed()),
  HIGHEST_RATED(Comparator.comparingDouble(Product::getAverageRating).reversed());

  private final Comparator<Product> comparator;

  SortOption(Comparator<Product> comparator) {
    this.comparator = comparator;
  }

  /**
   * Returns the ordering that implements this option.
   *
   * @return product comparator
   */
  public Comparator<Product> comparator() {
    return comparator;
  }
}
