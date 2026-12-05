package org.example;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import org.example.cli.AdminMenu;
import org.example.cli.AuthMenu;
import org.example.cli.CartMenu;
import org.example.cli.CatalogMenu;
import org.example.cli.ConsoleFormatter;
import org.example.cli.ConsoleIO;
import org.example.cli.MainMenu;
import org.example.cli.OrderMenu;
import org.example.cli.ProfileMenu;
import org.example.cli.SessionContext;
import org.example.model.Address;
import org.example.model.Order;
import org.example.model.Product;
import org.example.model.User;
import org.example.service.request.AddressRequest;
import org.junit.jupiter.api.Test;

/**
 * Drives the real CLI menus with scripted stdin and captures the transcript.
 */
class CliFlowTranscriptTest {

  @Test
  void scriptedCustomerAndAdminFlow() throws Exception {
    AppContext context = AppContext.create();
    new DataSeeder().seed(context);
    Product product = context.getProductService().listActiveProducts().get(0);
    String productId = product.getId();

    User user = context.getUserService().registerCustomer("flow2@shop.com", null, "Password1");
    Address address = context.getAddressService().addAddress(
        user,
        new AddressRequest(
            "Home",
            "Flow User",
            "09120001122",
            "Iran",
            "Tehran",
            "Main",
            "1234567890"));
    context.getCartService().addToCart(user, productId, 1);
    Order order = context.getOrderService().placeOrder(user, address.getId());

    String input = String.join(
        "\n",
        "1",
        "2",
        "flow2@shop.com",
        "Password1",
        "1",
        "3",
        "Wireless",
        "4",
        "",
        "",
        "",
        "",
        "",
        "n",
        "3",
        "0",
        "3",
        "2",
        order.getId(),
        "4111111111110000",
        "12/30",
        "123",
        "2",
        order.getId(),
        "4111111111111111",
        "12/30",
        "123",
        "0",
        "1",
        "6",
        productId,
        "5",
        "Excellent after paid order",
        "0",
        "5",
        "1",
        "2",
        "admin@shop.com",
        "Admin@123",
        "1",
        "1",
        "2",
        productId,
        "1",
        "6",
        "3",
        "5",
        productId,
        "1",
        "0",
        "4",
        "0",
        "");

    String transcript = runMenus(context, input);
    Files.writeString(Path.of("CLI_SMOKE_TRANSCRIPT.txt"), transcript, StandardCharsets.UTF_8);

    assertTrue(transcript.contains("Login successful"));
    assertTrue(transcript.contains("Payment failed"));
    assertTrue(transcript.contains("Payment successful"));
    assertTrue(transcript.contains("Review submitted"));
    assertTrue(transcript.contains("Logged out"));
    assertTrue(transcript.contains("Stock adjusted"));
    assertTrue(transcript.contains("Product deactivated"));
    assertTrue(transcript.contains("active=false"));
    assertTrue(transcript.contains("Goodbye"));
  }

  private static String runMenus(AppContext context, String input) {
    InputStream originalIn = System.in;
    PrintStream originalOut = System.out;
    ByteArrayOutputStream captured = new ByteArrayOutputStream();
    try {
      System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
      ConsoleIO io = new ConsoleIO(new Scanner(System.in));
      SessionContext sessionContext = new SessionContext();
      ConsoleFormatter formatter = new ConsoleFormatter();
      AuthMenu authMenu = new AuthMenu(
          context.getAuthService(),
          context.getUserService(),
          context.getPasswordRecoveryService(),
          io,
          sessionContext);
      ProfileMenu profileMenu = new ProfileMenu(
          context.getUserService(),
          context.getAddressService(),
          io,
          sessionContext,
          formatter);
      CatalogMenu catalogMenu = new CatalogMenu(
          context.getProductService(),
          context.getProductSearchService(),
          context.getCategoryService(),
          context.getReviewService(),
          io,
          sessionContext,
          formatter);
      CartMenu cartMenu = new CartMenu(
          context.getCartService(),
          io,
          sessionContext,
          formatter);
      OrderMenu orderMenu = new OrderMenu(
          context.getOrderService(),
          context.getPaymentService(),
          context.getAddressService(),
          io,
          sessionContext,
          formatter);
      AdminMenu adminMenu = new AdminMenu(
          context.getProductService(),
          context.getInventoryService(),
          context.getOrderService(),
          context.getCategoryService(),
          io,
          sessionContext,
          formatter);
      new MainMenu(
          io,
          sessionContext,
          authMenu,
          profileMenu,
          catalogMenu,
          cartMenu,
          orderMenu,
          adminMenu).run();
    } finally {
      System.setIn(originalIn);
      System.setOut(originalOut);
    }
    return captured.toString(StandardCharsets.UTF_8);
  }
}
