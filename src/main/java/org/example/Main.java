package org.example;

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

/**
 * Application entry point for the online shop CLI.
 */
public final class Main {

  private Main() {
  }

  /**
   * Starts the seeded online shop CLI application.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    AppContext context = AppContext.create();
    new DataSeeder().seed(context);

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

    MainMenu mainMenu = new MainMenu(
        io,
        sessionContext,
        authMenu,
        profileMenu,
        catalogMenu,
        cartMenu,
        orderMenu,
        adminMenu);
    mainMenu.run();
  }
}
