package org.example.cli;

import java.util.List;
import org.example.model.Address;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.exception.DomainException;
import org.example.service.AddressService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.request.CardDetails;

/**
 * Checkout, payment, and order history menu.
 */
public class OrderMenu {

  private static final int MENU_OPTION_BACK = 0;
  private static final int MENU_OPTION_CHECKOUT = 1;
  private static final int MENU_OPTION_PAY_ORDER = 2;
  private static final int MENU_OPTION_LIST_ORDERS = 3;
  private static final int MENU_OPTION_ORDER_DETAILS = 4;

  private final OrderService orderService;
  private final PaymentService paymentService;
  private final AddressService addressService;
  private final ConsoleIO io;
  private final SessionContext sessionContext;
  private final ConsoleFormatter formatter;

  /**
   * Creates the order menu.
   *
   * @param orderService order service
   * @param paymentService payment service
   * @param addressService address service
   * @param io console IO
   * @param sessionContext session context
   * @param formatter console formatter
   */
  public OrderMenu(
      OrderService orderService,
      PaymentService paymentService,
      AddressService addressService,
      ConsoleIO io,
      SessionContext sessionContext,
      ConsoleFormatter formatter) {
    this.orderService = orderService;
    this.paymentService = paymentService;
    this.addressService = addressService;
    this.io = io;
    this.sessionContext = sessionContext;
    this.formatter = formatter;
  }

  /**
   * Shows the order submenu.
   */
  public void show() {
    while (true) {
      io.printHeader(CliMessages.ORDERS_MENU);
      io.printLine(CliMessages.MENU_CHECKOUT);
      io.printLine(CliMessages.MENU_PAY_ORDER);
      io.printLine(CliMessages.MENU_LIST_ORDERS);
      io.printLine(CliMessages.MENU_ORDER_DETAILS);
      io.printLine(CliMessages.MENU_BACK);
      int choice = io.readInt(CliMessages.PROMPT_CHOICE);
      switch (choice) {
        case MENU_OPTION_CHECKOUT -> checkout();
        case MENU_OPTION_PAY_ORDER -> payOrder();
        case MENU_OPTION_LIST_ORDERS -> listOrders();
        case MENU_OPTION_ORDER_DETAILS -> showOrderDetails();
        case MENU_OPTION_BACK -> {
          return;
        }
        default -> io.printError(CliMessages.INVALID_MENU_CHOICE);
      }
    }
  }

  /**
   * Places an order from the current cart.
   */
  public void checkout() {
    try {
      List<Address> addresses = addressService.listAddresses(sessionContext.requireUser());
      if (addresses.isEmpty()) {
        io.printError(CliMessages.CHECKOUT_NEEDS_ADDRESS);
        return;
      }
      for (Address address : addresses) {
        io.printLine(formatter.formatAddress(address));
      }
      String addressId = io.readLine(CliMessages.PROMPT_ADDRESS_ID);
      Order order = orderService.placeOrder(sessionContext.requireUser(), addressId);
      io.printLine(CliMessages.ORDER_PLACED + order.getId());
      io.printLine(formatter.formatOrder(order));
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Pays a pending order.
   */
  public void payOrder() {
    try {
      String orderId = io.readLine(CliMessages.PROMPT_ORDER_ID);
      String cardNumber = io.readLine(CliMessages.PROMPT_CARD_NUMBER);
      String expiry = io.readLine(CliMessages.PROMPT_EXPIRY);
      String cvv = io.readLine(CliMessages.PROMPT_CVV);
      Payment payment = paymentService.payOrder(
          sessionContext.requireUser(),
          orderId,
          new CardDetails(cardNumber, expiry, cvv));
      if (payment.isSuccessful()) {
        io.printLine(CliMessages.PAYMENT_SUCCESS);
      } else {
        String reason = payment.getFailureReason().orElse(CliMessages.MISSING_VALUE);
        io.printLine(CliMessages.PAYMENT_FAILED + reason);

      }
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Lists the current user's orders.
   */
  public void listOrders() {
    try {
      List<Order> orders = orderService.getOrdersOf(sessionContext.requireUser());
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
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Shows details for one order.
   */
  public void showOrderDetails() {
    try {
      String orderId = io.readLine(CliMessages.PROMPT_ORDER_ID);
      Order order = orderService.getOrderDetails(sessionContext.requireUser(), orderId);
      io.printLine(formatter.formatOrder(order));
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }
}
