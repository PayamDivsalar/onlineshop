package org.example.cli;

import org.example.model.User;
import org.example.model.enums.UserRole;
import org.example.model.exception.DomainException;

/**
 * Top-level CLI loop that routes guests, customers, and admins.
 */
public class MainMenu {

  private static final int MENU_OPTION_EXIT = 0;
  private static final int MENU_OPTION_ONE = 1;
  private static final int MENU_OPTION_TWO = 2;
  private static final int MENU_OPTION_THREE = 3;
  private static final int MENU_OPTION_FOUR = 4;
  private static final int MENU_OPTION_FIVE = 5;

  private final ConsoleIO io;
  private final SessionContext sessionContext;
  private final AuthMenu authMenu;
  private final ProfileMenu profileMenu;
  private final CatalogMenu catalogMenu;
  private final CartMenu cartMenu;
  private final OrderMenu orderMenu;
  private final AdminMenu adminMenu;

  /**
   * Creates the main menu with all submenus.
   *
   * @param io console IO
   * @param sessionContext session context
   * @param authMenu auth menu
   * @param profileMenu profile menu
   * @param catalogMenu catalog menu
   * @param cartMenu cart menu
   * @param orderMenu order menu
   * @param adminMenu admin menu
   */
  public MainMenu(
      ConsoleIO io,
      SessionContext sessionContext,
      AuthMenu authMenu,
      ProfileMenu profileMenu,
      CatalogMenu catalogMenu,
      CartMenu cartMenu,
      OrderMenu orderMenu,
      AdminMenu adminMenu) {
    this.io = io;
    this.sessionContext = sessionContext;
    this.authMenu = authMenu;
    this.profileMenu = profileMenu;
    this.catalogMenu = catalogMenu;
    this.cartMenu = cartMenu;
    this.orderMenu = orderMenu;
    this.adminMenu = adminMenu;
  }

  /**
   * Runs the main interactive loop until exit.
   */
  public void run() {
    io.printHeader(CliMessages.APP_TITLE);
    boolean running = true;
    while (running) {
      try {
        if (!sessionContext.isLoggedIn()) {
          running = showGuestMain();
        } else {
          User user = sessionContext.requireUser();
          if (user.getRole() == UserRole.ADMIN) {
            running = showAdminMain();
          } else {
            running = showCustomerMain();
          }
        }
      } catch (DomainException exception) {
        io.printError(exception.getMessage());
      }
    }
    io.printLine(CliMessages.GOODBYE);
  }

  private boolean showGuestMain() {
    io.printHeader(CliMessages.GUEST_MENU);
    io.printLine(CliMessages.MENU_AUTH);
    io.printLine(CliMessages.MENU_BROWSE_CATALOG);
    io.printLine(CliMessages.MENU_EXIT);
    int choice = io.readInt(CliMessages.PROMPT_CHOICE);
    return switch (choice) {
      case MENU_OPTION_ONE -> {
        authMenu.showGuestMenu();
        yield true;
      }
      case MENU_OPTION_TWO -> {
        catalogMenu.show();
        yield true;
      }
      case MENU_OPTION_EXIT -> false;
      default -> {
        io.printError(CliMessages.INVALID_MENU_CHOICE);
        yield true;
      }
    };
  }

  private boolean showCustomerMain() {
    io.printHeader(CliMessages.CUSTOMER_MENU);
    io.printLine(CliMessages.MENU_CATALOG);
    io.printLine(CliMessages.MENU_CART);
    io.printLine(CliMessages.MENU_ORDERS);
    io.printLine(CliMessages.MENU_PROFILE);
    io.printLine(CliMessages.MENU_LOGOUT);
    io.printLine(CliMessages.MENU_EXIT);
    int choice = io.readInt(CliMessages.PROMPT_CHOICE);
    return switch (choice) {
      case MENU_OPTION_ONE -> {
        catalogMenu.show();
        yield true;
      }
      case MENU_OPTION_TWO -> {
        cartMenu.show();
        yield true;
      }
      case MENU_OPTION_THREE -> {
        orderMenu.show();
        yield true;
      }
      case MENU_OPTION_FOUR -> {
        profileMenu.show();
        yield true;
      }
      case MENU_OPTION_FIVE -> {
        authMenu.logout();
        yield true;
      }
      case MENU_OPTION_EXIT -> false;
      default -> {
        io.printError(CliMessages.INVALID_MENU_CHOICE);
        yield true;
      }
    };
  }

  private boolean showAdminMain() {
    io.printHeader(CliMessages.ADMIN_MENU);
    io.printLine(CliMessages.MENU_ADMIN_TOOLS);
    io.printLine(CliMessages.MENU_ADMIN_CATALOG);
    io.printLine(CliMessages.MENU_ADMIN_PROFILE);
    io.printLine(CliMessages.MENU_ADMIN_LOGOUT);
    io.printLine(CliMessages.MENU_EXIT);
    int choice = io.readInt(CliMessages.PROMPT_CHOICE);
    return switch (choice) {
      case MENU_OPTION_ONE -> {
        adminMenu.show();
        yield true;
      }
      case MENU_OPTION_TWO -> {
        catalogMenu.show();
        yield true;
      }
      case MENU_OPTION_THREE -> {
        profileMenu.show();
        yield true;
      }
      case MENU_OPTION_FOUR -> {
        authMenu.logout();
        yield true;
      }
      case MENU_OPTION_EXIT -> false;
      default -> {
        io.printError(CliMessages.INVALID_MENU_CHOICE);
        yield true;
      }
    };
  }
}
