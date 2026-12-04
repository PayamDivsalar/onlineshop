package org.example.cli;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.example.model.Category;
import org.example.model.InventoryLog;
import org.example.model.Order;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.DomainException;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.ProductService;
import org.example.service.request.ProductRequest;

/**
 * Administrator inventory, catalog, and order management menu.
 */
public class AdminMenu {

  private static final int MENU_OPTION_BACK = 0;
  private static final int MENU_OPTION_INVENTORY = 1;
  private static final int MENU_OPTION_ADJUST_STOCK = 2;
  private static final int MENU_OPTION_CREATE_PRODUCT = 3;
  private static final int MENU_OPTION_EDIT_PRODUCT = 4;
  private static final int MENU_OPTION_DEACTIVATE_PRODUCT = 5;
  private static final int MENU_OPTION_MANAGE_ORDERS = 6;

  private static final int ADMIN_ORDER_MENU_ALL = 1;
  private static final int ADMIN_ORDER_MENU_PENDING_PAYMENT = 2;
  private static final int ADMIN_ORDER_MENU_PAID = 3;
  private static final int ADMIN_ORDER_MENU_DETAILS = 4;

  private final ProductService productService;
  private final InventoryService inventoryService;
  private final OrderService orderService;
  private final CategoryService categoryService;
  private final ConsoleIO io;
  private final SessionContext sessionContext;
  private final ConsoleFormatter formatter;

  /**
   * Creates the admin menu.
   *
   * @param productService product service
   * @param inventoryService inventory service
   * @param orderService order service
   * @param categoryService category service
   * @param io console IO
   * @param sessionContext session context
   * @param formatter console formatter
   */
  public AdminMenu(
      ProductService productService,
      InventoryService inventoryService,
      OrderService orderService,
      CategoryService categoryService,
      ConsoleIO io,
      SessionContext sessionContext,
      ConsoleFormatter formatter) {
    this.productService = productService;
    this.inventoryService = inventoryService;
    this.orderService = orderService;
    this.categoryService = categoryService;
    this.io = io;
    this.sessionContext = sessionContext;
    this.formatter = formatter;
  }

  /**
   * Shows the admin submenu.
   */
  public void show() {
    while (true) {
      io.printHeader(CliMessages.ADMIN_MENU);
      io.printLine(CliMessages.MENU_INVENTORY);
      io.printLine(CliMessages.MENU_ADJUST_STOCK);
      io.printLine(CliMessages.MENU_CREATE_PRODUCT);
      io.printLine(CliMessages.MENU_EDIT_PRODUCT);
      io.printLine(CliMessages.MENU_DEACTIVATE_PRODUCT);
      io.printLine(CliMessages.MENU_MANAGE_ORDERS);
      io.printLine(CliMessages.MENU_BACK);
      int choice = io.readInt(CliMessages.PROMPT_CHOICE);
      switch (choice) {
        case MENU_OPTION_INVENTORY -> showInventory();
        case MENU_OPTION_ADJUST_STOCK -> adjustStock();
        case MENU_OPTION_CREATE_PRODUCT -> createProduct();
        case MENU_OPTION_EDIT_PRODUCT -> editProduct();
        case MENU_OPTION_DEACTIVATE_PRODUCT -> deactivateProduct();
        case MENU_OPTION_MANAGE_ORDERS -> manageOrders();
        case MENU_OPTION_BACK -> {
          return;
        }
        default -> io.printError(CliMessages.INVALID_MENU_CHOICE);
      }
    }
  }

  /**
   * Shows inventory overview.
   */
  public void showInventory() {
    try {
      User admin = sessionContext.requireUser();
      List<Product> products = inventoryService.getInventoryOverview(admin);
      if (products.isEmpty()) {
        io.printLine(CliMessages.EMPTY_LIST);
        return;
      }
      for (Product product : products) {
        io.printLine(formatter.formatInventory(product));
      }
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Adjusts stock for a product.
   */
  public void adjustStock() {
    try {
      User admin = sessionContext.requireUser();
      String productId = io.readLine(CliMessages.PROMPT_PRODUCT_ID);
      int change = io.readInt(CliMessages.PROMPT_STOCK_CHANGE);
      inventoryService.adjustStock(admin, productId, change);
      io.printLine(CliMessages.STOCK_ADJUSTED);
      for (InventoryLog log : inventoryService.getLogsOf(admin, productId)) {
        io.printLine(
            String.format(
                CliMessages.INVENTORY_LOG_FORMAT,
                log.getCreatedAt(),
                log.getQuantityBefore(),
                log.getQuantityAfter(),
                log.getChange().getReason()));
      }
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Creates a product.
   */
  public void createProduct() {
    try {
      Product product = productService.createProduct(
          sessionContext.requireUser(),
          readProductRequest());
      io.printLine(CliMessages.PRODUCT_CREATED + product.getId());
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Edits a product.
   */
  public void editProduct() {
    try {
      String productId = io.readLine(CliMessages.PROMPT_PRODUCT_ID);
      productService.updateProduct(
          sessionContext.requireUser(),
          productId,
          readProductRequest());
      io.printLine(CliMessages.PRODUCT_UPDATED);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Deactivates a product.
   */
  public void deactivateProduct() {
    try {
      String productId = io.readLine(CliMessages.PROMPT_PRODUCT_ID);
      productService.deactivateProduct(sessionContext.requireUser(), productId);
      io.printLine(CliMessages.PRODUCT_DEACTIVATED);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Lists and filters orders for administrators.
   */
  public void manageOrders() {
    try {
      User admin = sessionContext.requireUser();
      io.printLine(CliMessages.MENU_ALL_ORDERS);
      io.printLine(CliMessages.MENU_PENDING_PAYMENT_ORDERS);
      io.printLine(CliMessages.MENU_PAID_ORDERS);
      io.printLine(CliMessages.MENU_ORDER_DETAILS);
      int choice = io.readInt(CliMessages.PROMPT_CHOICE);
      switch (choice) {
        case ADMIN_ORDER_MENU_ALL -> printOrders(orderService.getAllOrders(admin));
        case ADMIN_ORDER_MENU_PENDING_PAYMENT ->
            printOrders(orderService.getOrdersByStatus(admin, OrderStatus.PENDING_PAYMENT));
        case ADMIN_ORDER_MENU_PAID ->
            printOrders(orderService.getOrdersByStatus(admin, OrderStatus.PAID));
        case ADMIN_ORDER_MENU_DETAILS -> {
          String orderId = io.readLine(CliMessages.PROMPT_ORDER_ID);
          io.printLine(formatter.formatOrder(orderService.getOrderForAdmin(admin, orderId)));
        }
        default -> io.printError(CliMessages.INVALID_MENU_CHOICE);
      }
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  private ProductRequest readProductRequest() {
    for (Category category : categoryService.getActiveCategories()) {
      io.printLine(
          String.format(CliMessages.ID_NAME_FORMAT, category.getId(), category.getName()));
    }
    String name = io.readLine(CliMessages.PROMPT_NAME);
    String description = io.readLine(CliMessages.PROMPT_DESCRIPTION);
    BigDecimal price = io.readDecimal(CliMessages.PROMPT_PRICE);
    int stock = io.readInt(CliMessages.PROMPT_STOCK);
    String categoryId = io.readLine(CliMessages.PROMPT_CATEGORY_ID);
    String brand = io.readLine(CliMessages.PROMPT_BRAND);
    String imageUrl = io.readLine(CliMessages.PROMPT_IMAGE_URL);
    List<String> imageUrls = new ArrayList<>();
    if (!imageUrl.isBlank()) {
      imageUrls.add(imageUrl);
    }
    return new ProductRequest(name, description, price, stock, categoryId, brand, imageUrls);
  }

  private void printOrders(List<Order> orders) {
    if (orders.isEmpty()) {
      io.printLine(CliMessages.EMPTY_LIST);
      return;
    }
    for (Order order : orders) {
      io.printLine(
          String.format(
              CliMessages.ORDER_SUMMARY_FORMAT,
              order.getId(),
              order.getStatus(),
              order.getTotalAmount()));
    }
  }
}
