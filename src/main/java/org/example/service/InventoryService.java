package org.example.service;

import java.util.ArrayList;
import java.util.List;
import org.example.model.InventoryLog;
import org.example.model.Order;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.OrderItem;
import org.example.model.valueobject.StockChange;

/**
 * Manages inventory adjustments and audit logs.
 */
public class InventoryService {

  private final List<InventoryLog> inventoryLogs = new ArrayList<>();
  private final ProductService productService;

  /**
   * Creates an inventory service.
   *
   * @param productService product service
   */
  public InventoryService(ProductService productService) {
    if (productService == null) {
      throw new ValidationException("ProductService must not be null");
    }
    this.productService = productService;
  }

  /**
   * Returns all products for inventory overview.
   *
   * @param admin admin user
   * @return products
   */
  public List<Product> getInventoryOverview(User admin) {
    return productService.listAllProducts(admin);
  }

  /**
   * Manually adjusts stock and records a log entry.
   *
   * @param admin admin user
   * @param productId product identifier
   * @param quantityChange signed quantity change
   */
  public void adjustStock(User admin, String productId, int quantityChange) {
    requireAdmin(admin);
    Product product = productService.findProductById(productId);
    StockChange change = StockChange.manual(quantityChange);
    product.adjustStock(change.getQuantityChange());
    inventoryLogs.add(InventoryLog.of(product, admin, change));
  }

  /**
   * Deducts stock for each paid order item and records logs.
   *
   * @param order paid order
   */
  public void deductStockForOrder(Order order) {
    if (order == null) {
      throw new ValidationException("Order must not be null");
    }
    User customer = order.getCustomer();
    for (OrderItem item : order.getItems()) {
      Product product = productService.findProductById(item.getProductId());
      StockChange change = StockChange.forPaidOrder(item.getQuantity());
      product.adjustStock(change.getQuantityChange());
      product.increaseSalesCount(item.getQuantity());
      inventoryLogs.add(InventoryLog.of(product, customer, change));
    }
  }

  /**
   * Returns inventory logs for a product.
   *
   * @param admin admin user
   * @param productId product identifier
   * @return logs
   */
  public List<InventoryLog> getLogsOf(User admin, String productId) {
    requireAdmin(admin);
    productService.findProductById(productId);
    return inventoryLogs.stream()
        .filter(log -> log.getProduct().getId().equals(productId))
        .toList();
  }

  private static void requireAdmin(User admin) {
    if (admin == null) {
      throw new ValidationException("Admin user must not be null");
    }
    admin.assertAdmin();
  }
}
