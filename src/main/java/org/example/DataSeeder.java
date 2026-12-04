package org.example;

import java.math.BigDecimal;
import java.util.List;
import org.example.model.Category;
import org.example.model.User;
import org.example.service.request.ProductRequest;

/**
 * Seeds demo admin, categories, and products into the application context.
 */
public class DataSeeder {

  private static final String ADMIN_EMAIL = "admin@shop.com";
  private static final String ADMIN_PASSWORD = "Admin@123";

  /**
   * Seeds baseline data required for a usable demo shop.
   *
   * @param context application context
   */
  public void seed(AppContext context) {
    User admin = context.getUserService().registerAdmin(ADMIN_EMAIL, ADMIN_PASSWORD);
    Category electronics = context.getCategoryService().createCategory("Electronics");
    Category books = context.getCategoryService().createCategory("Books");
    Category home = context.getCategoryService().createCategory("Home");

    context.getProductService().createProduct(
        admin,
        new ProductRequest(
            "Wireless Headphones",
            "Noise-cancelling over-ear headphones",
            new BigDecimal("129.99"),
            25,
            electronics.getId(),
            "SoundMax",
            List.of("https://example.com/headphones.jpg")));

    context.getProductService().createProduct(
        admin,
        new ProductRequest(
            "USB-C Charger",
            "65W fast charger",
            new BigDecimal("39.90"),
            50,
            electronics.getId(),
            "Powerly",
            List.of()));

    context.getProductService().createProduct(
        admin,
        new ProductRequest(
            "Clean Code",
            "A handbook of agile software craftsmanship",
            new BigDecimal("34.50"),
            40,
            books.getId(),
            "Prentice Hall",
            List.of()));

    context.getProductService().createProduct(
        admin,
        new ProductRequest(
            "Desk Lamp",
            "Adjustable LED desk lamp",
            new BigDecimal("24.00"),
            30,
            home.getId(),
            "BrightHome",
            List.of()));
  }
}
