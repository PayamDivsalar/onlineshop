package org.example.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.example.AppContext;
import org.example.DataSeeder;
import org.example.cli.SessionContext;
import org.example.model.Address;
import org.example.model.Order;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.AccessDeniedException;
import org.example.service.request.AddressRequest;
import org.example.service.request.CardDetails;
import org.example.service.request.ProductRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InventoryAndSessionFixTest {

  private AppContext context;
  private User admin;

  @BeforeEach
  void setUp() {
    context = AppContext.create();
    new DataSeeder().seed(context);
    admin = context.getUserService().findByIdentifier("admin@shop.com").orElseThrow();
  }

  @Test
  void inventoryOverviewIncludesInactiveProducts() {
    Product product = context.getProductService().listActiveProducts().get(0);
    context.getProductService().deactivateProduct(admin, product.getId());
    List<Product> overview = context.getInventoryService().getInventoryOverview(admin);
    assertTrue(overview.stream().anyMatch(item -> item.getId().equals(product.getId())));
    assertTrue(overview.stream().anyMatch(item -> !item.isActive()));
  }

  @Test
  void listAllProductsRejectsNonAdmin() {
    User customer = context.getUserService()
        .registerCustomer("cust@shop.com", null, "Password1");
    assertThrows(
        AccessDeniedException.class,
        () -> context.getProductService().listAllProducts(customer));
  }

  @Test
  void getCurrentSessionSupportsLogout() {
    context.getUserService().registerCustomer("sess@shop.com", null, "Password1");
    UserSession session = context.getAuthService().login("sess@shop.com", "Password1");
    SessionContext sessionContext = new SessionContext();
    sessionContext.startSession(session);
    assertTrue(sessionContext.getCurrentSession().isPresent());
    sessionContext.getCurrentSession().ifPresent(context.getAuthService()::logout);
    sessionContext.endSession();
    assertFalse(sessionContext.isLoggedIn());
    assertTrue(sessionContext.getCurrentSession().isEmpty());
  }

  @Test
  void deactivateKeepsOrderSnapshotAndShowsInInventory() {
    Product created = context.getProductService().createProduct(
        admin,
        new ProductRequest(
            "Temp Cam",
            "Camera",
            new BigDecimal("99.00"),
            3,
            context.getCategoryService().getActiveCategories().get(0).getId(),
            "CamBrand",
            List.of()));
    User user = context.getUserService().registerCustomer("buy@shop.com", null, "Password1");
    context.getCartService().addToCart(user, created.getId(), 1);
    Address address = context.getAddressService().addAddress(
        user,
        new AddressRequest(
            "Home",
            "Buyer",
            "09120001122",
            "Iran",
            "Tehran",
            "Street",
            "1234567890"));
    Order order = context.getOrderService().placeOrder(user, address.getId());
    context.getPaymentService().payOrder(
        user,
        order.getId(),
        new CardDetails("4111111111111111", "12/30", "123"));
    context.getProductService().deactivateProduct(admin, created.getId());
    assertFalse(created.isActive());
    assertTrue(order.getItems().get(0).getProductName().equals("Temp Cam"));
    assertTrue(context.getInventoryService().getInventoryOverview(admin).stream()
        .anyMatch(product -> product.getId().equals(created.getId())));
  }
}
