package org.example.cli;

import org.example.model.Cart;
import org.example.model.exception.DomainException;
import org.example.service.CartService;

/**
 * Shopping cart management menu.
 */
public class CartMenu {

  private static final int MENU_OPTION_BACK = 0;
  private static final int MENU_OPTION_ADD_PRODUCT = 1;
  private static final int MENU_OPTION_CHANGE_QUANTITY = 2;
  private static final int MENU_OPTION_REMOVE_PRODUCT = 3;
  private static final int MENU_OPTION_CLEAR_CART = 4;

  private final CartService cartService;
  private final ConsoleIO io;
  private final SessionContext sessionContext;
  private final ConsoleFormatter formatter;

  /**
   * Creates the cart menu.
   *
   * @param cartService cart service
   * @param io console IO
   * @param sessionContext session context
   * @param formatter console formatter
   */
  public CartMenu(
      CartService cartService,
      ConsoleIO io,
      SessionContext sessionContext,
      ConsoleFormatter formatter) {
    this.cartService = cartService;
    this.io = io;
    this.sessionContext = sessionContext;
    this.formatter = formatter;
  }

  /**
   * Shows the cart submenu.
   */
  public void show() {
    while (true) {
      io.printHeader(CliMessages.CART_MENU);
      try {
        Cart cart = cartService.getCart(sessionContext.requireUser());
        io.printLine(formatter.formatCart(cart));
      } catch (DomainException exception) {
        io.printError(exception.getMessage());
      }
      io.printLine(CliMessages.MENU_ADD_PRODUCT);
      io.printLine(CliMessages.MENU_CHANGE_QUANTITY);
      io.printLine(CliMessages.MENU_REMOVE_PRODUCT);
      io.printLine(CliMessages.MENU_CLEAR_CART);
      io.printLine(CliMessages.MENU_BACK);
      int choice = io.readInt(CliMessages.PROMPT_CHOICE);
      switch (choice) {
        case MENU_OPTION_ADD_PRODUCT -> addProduct();
        case MENU_OPTION_CHANGE_QUANTITY -> changeQuantity();
        case MENU_OPTION_REMOVE_PRODUCT -> removeProduct();
        case MENU_OPTION_CLEAR_CART -> clearCart();
        case MENU_OPTION_BACK -> {
          return;
        }
        default -> io.printError(CliMessages.INVALID_MENU_CHOICE);
      }
    }
  }

  /**
   * Adds a product to the cart.
   */
  public void addProduct() {
    try {
      String productId = io.readLine(CliMessages.PROMPT_PRODUCT_ID);
      int quantity = io.readInt(CliMessages.PROMPT_QUANTITY);
      cartService.addToCart(sessionContext.requireUser(), productId, quantity);
      io.printLine(CliMessages.CART_UPDATED);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Changes a cart line quantity.
   */
  public void changeQuantity() {
    try {
      String productId = io.readLine(CliMessages.PROMPT_PRODUCT_ID);
      int quantity = io.readInt(CliMessages.PROMPT_QUANTITY);
      cartService.changeQuantity(sessionContext.requireUser(), productId, quantity);
      io.printLine(CliMessages.CART_UPDATED);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Removes a product from the cart.
   */
  public void removeProduct() {
    try {
      String productId = io.readLine(CliMessages.PROMPT_PRODUCT_ID);
      cartService.removeFromCart(sessionContext.requireUser(), productId);
      io.printLine(CliMessages.CART_UPDATED);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Clears the cart.
   */
  public void clearCart() {
    try {
      cartService.clearCart(sessionContext.requireUser());
      io.printLine(CliMessages.CART_UPDATED);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }
}
