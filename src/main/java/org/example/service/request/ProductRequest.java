package org.example.service.request;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request payload for creating or updating a product.
 *
 * @param name product name
 * @param description product description
 * @param price product price
 * @param stockQuantity stock quantity
 * @param categoryId category identifier
 * @param brand brand name
 * @param imageUrls image urls
 */
public record ProductRequest(
    String name,
    String description,
    BigDecimal price,
    int stockQuantity,
    String categoryId,
    String brand,
    List<String> imageUrls) {
}
