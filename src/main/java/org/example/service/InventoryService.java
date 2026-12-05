package org.example.service;

import static org.example.service.Guards.requireAdmin;

import java.util.List;
import org.example.repository.InventoryLogRepository;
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

  private final InventoryLogRepository inventoryLogRepository;
  private final ProductLookup productLookup;

  /**
   * Creates an inventory service.
   *
   * @param inventoryLogRepository log store
   * @param productLookup product lookup
   */
  public InventoryService(
      InventoryLogRepository inventoryLogRepository,
      ProductLookup productLookup) {
    if (inventoryLogRepository == null || productLookup == null) {
      throw new ValidationException("InventoryService dependencies must not be null");
    }
    this.inventoryLogRepository = inventoryLogRepository;
    this.productLookup = productLookup;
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
    Product product = productLookup.findProductById(productId);
    StockChange change = StockChange.manual(quantityChange);
    product.adjustStock(change.getQuantityChange());
    inventoryLogRepository.add(InventoryLog.of(product, admin, change));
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
      Product product = productLookup.findProductById(item.getProductId());
      StockChange change = StockChange.forPaidOrder(item.getQuantity());
      product.adjustStock(change.getQuantityChange());
      product.increaseSalesCount(item.getQuantity());
      inventoryLogRepository.add(InventoryLog.of(product, customer, change));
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
    productLookup.findProductById(productId);
    return inventoryLogRepository.findByProductId(productId);
  }
}
