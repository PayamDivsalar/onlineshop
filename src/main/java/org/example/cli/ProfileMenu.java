package org.example.cli;

import org.example.model.Address;
import org.example.model.User;
import org.example.model.exception.DomainException;
import org.example.service.AddressService;
import org.example.service.UserService;
import org.example.service.request.AddressRequest;
import org.example.service.request.ProfileUpdateRequest;

/**
 * Customer profile and address management menu.
 */
public class ProfileMenu {

  private static final int MENU_OPTION_BACK = 0;
  private static final int MENU_OPTION_VIEW_PROFILE = 1;
  private static final int MENU_OPTION_EDIT_PROFILE = 2;
  private static final int MENU_OPTION_ADD_ADDRESS = 3;
  private static final int MENU_OPTION_EDIT_ADDRESS = 4;
  private static final int MENU_OPTION_DELETE_ADDRESS = 5;
  private static final int MENU_OPTION_SET_DEFAULT_ADDRESS = 6;

  private final UserService userService;
  private final AddressService addressService;
  private final ConsoleIO io;
  private final SessionContext sessionContext;
  private final ConsoleFormatter formatter;

  /**
   * Creates the profile menu.
   *
   * @param userService user service
   * @param addressService address service
   * @param io console IO
   * @param sessionContext session context
   * @param formatter console formatter
   */
  public ProfileMenu(
      UserService userService,
      AddressService addressService,
      ConsoleIO io,
      SessionContext sessionContext,
      ConsoleFormatter formatter) {
    this.userService = userService;
    this.addressService = addressService;
    this.io = io;
    this.sessionContext = sessionContext;
    this.formatter = formatter;
  }

  /**
   * Shows the profile submenu.
   */
  public void show() {
    while (true) {
      io.printHeader(CliMessages.PROFILE_MENU);
      io.printLine(CliMessages.MENU_VIEW_PROFILE);
      io.printLine(CliMessages.MENU_EDIT_PROFILE);
      io.printLine(CliMessages.MENU_ADD_ADDRESS);
      io.printLine(CliMessages.MENU_EDIT_ADDRESS);
      io.printLine(CliMessages.MENU_DELETE_ADDRESS);
      io.printLine(CliMessages.MENU_SET_DEFAULT_ADDRESS);
      io.printLine(CliMessages.MENU_BACK);
      int choice = io.readInt(CliMessages.PROMPT_CHOICE);
      switch (choice) {
        case MENU_OPTION_VIEW_PROFILE -> viewProfile();
        case MENU_OPTION_EDIT_PROFILE -> editProfile();
        case MENU_OPTION_ADD_ADDRESS -> addAddress();
        case MENU_OPTION_EDIT_ADDRESS -> editAddress();
        case MENU_OPTION_DELETE_ADDRESS -> deleteAddress();
        case MENU_OPTION_SET_DEFAULT_ADDRESS -> setDefaultAddress();
        case MENU_OPTION_BACK -> {
          return;
        }
        default -> io.printError(CliMessages.INVALID_MENU_CHOICE);
      }
    }
  }

  /**
   * Displays the current profile.
   */
  public void viewProfile() {
    try {
      User user = userService.getProfile(sessionContext.requireUser());
      io.printLine(formatter.formatProfile(user));
      for (Address address : addressService.listAddresses(user)) {
        io.printLine(formatter.formatAddress(address));
      }
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Edits the current profile.
   */
  public void editProfile() {
    try {
      User user = sessionContext.requireUser();
      String fullName = io.readLine(CliMessages.PROMPT_FULL_NAME);
      String email = io.readLine(CliMessages.PROMPT_EMAIL);
      String phone = io.readLine(CliMessages.PROMPT_PHONE);
      userService.updateProfile(user, new ProfileUpdateRequest(fullName, email, phone));
      io.printLine(CliMessages.PROFILE_UPDATED);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Adds a new address.
   */
  public void addAddress() {
    try {
      User user = sessionContext.requireUser();
      Address address = addressService.addAddress(user, readAddressRequest());
      io.printLine(CliMessages.ADDRESS_ADDED + address.getId());
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Edits an existing address.
   */
  public void editAddress() {
    try {
      String addressId = io.readLine(CliMessages.PROMPT_ADDRESS_ID);
      addressService.updateAddress(
          sessionContext.requireUser(),
          addressId,
          readAddressRequest());
      io.printLine(CliMessages.ADDRESS_UPDATED);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Deletes an address.
   */
  public void deleteAddress() {
    try {
      String addressId = io.readLine(CliMessages.PROMPT_ADDRESS_ID);
      addressService.deleteAddress(sessionContext.requireUser(), addressId);
      io.printLine(CliMessages.ADDRESS_DELETED);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Sets the default address.
   */
  public void setDefaultAddress() {
    try {
      String addressId = io.readLine(CliMessages.PROMPT_ADDRESS_ID);
      addressService.makeDefault(sessionContext.requireUser(), addressId);
      io.printLine(CliMessages.ADDRESS_DEFAULT_SET);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  private AddressRequest readAddressRequest() {
    return new AddressRequest(
        io.readLine(CliMessages.PROMPT_TITLE),
        io.readLine(CliMessages.PROMPT_RECIPIENT_NAME),
        io.readLine(CliMessages.PROMPT_PHONE),
        io.readLine(CliMessages.PROMPT_COUNTRY),
        io.readLine(CliMessages.PROMPT_CITY),
        io.readLine(CliMessages.PROMPT_STREET),
        io.readLine(CliMessages.PROMPT_POSTAL_CODE));
  }
}
