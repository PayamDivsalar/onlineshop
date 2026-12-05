package org.example.cli;

import org.example.model.PasswordResetToken;
import org.example.model.UserSession;
import org.example.model.exception.DomainException;
import org.example.service.AuthService;
import org.example.service.PasswordRecoveryService;
import org.example.service.UserService;

/**
 * Guest authentication and account recovery menu.
 */
public class AuthMenu {

  private static final int MENU_OPTION_BACK = 0;
  private static final int MENU_OPTION_REGISTER = 1;
  private static final int MENU_OPTION_LOGIN = 2;
  private static final int MENU_OPTION_RECOVER = 3;

  private final AuthService authService;
  private final UserService userService;
  private final PasswordRecoveryService passwordRecoveryService;
  private final ConsoleIO io;
  private final SessionContext sessionContext;

  /**
   * Creates the auth menu.
   *
   * @param authService auth service
   * @param userService user service
   * @param passwordRecoveryService password recovery service
   * @param io console IO
   * @param sessionContext session context
   */
  public AuthMenu(
      AuthService authService,
      UserService userService,
      PasswordRecoveryService passwordRecoveryService,
      ConsoleIO io,
      SessionContext sessionContext) {
    this.authService = authService;
    this.userService = userService;
    this.passwordRecoveryService = passwordRecoveryService;
    this.io = io;
    this.sessionContext = sessionContext;
  }

  /**
   * Shows guest authentication actions.
   */
  public void showGuestMenu() {
    io.printHeader(CliMessages.GUEST_MENU);
    io.printLine(CliMessages.MENU_REGISTER);
    io.printLine(CliMessages.MENU_LOGIN);
    io.printLine(CliMessages.MENU_RECOVER_PASSWORD);
    io.printLine(CliMessages.MENU_BACK);
    int choice = io.readInt(CliMessages.PROMPT_CHOICE);
    switch (choice) {
      case MENU_OPTION_REGISTER -> register();
      case MENU_OPTION_LOGIN -> login();
      case MENU_OPTION_RECOVER -> recoverPassword();
      case MENU_OPTION_BACK -> {
        return;
      }
      default -> io.printError(CliMessages.INVALID_MENU_CHOICE);
    }
  }

  /**
   * Registers a new customer.
   */
  public void register() {
    try {
      String email = io.readLine(CliMessages.PROMPT_EMAIL);
      String phone = io.readLine(CliMessages.PROMPT_PHONE);
      String password = io.readLine(CliMessages.PROMPT_PASSWORD);
      userService.registerCustomer(email, phone, password);
      io.printLine(CliMessages.REGISTER_SUCCESS);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Logs a user in.
   */
  public void login() {
    try {
      String identifier = io.readLine(CliMessages.PROMPT_IDENTIFIER);
      String password = io.readLine(CliMessages.PROMPT_PASSWORD);
      UserSession session = authService.login(identifier, password);
      sessionContext.startSession(session);
      io.printLine(CliMessages.LOGIN_SUCCESS);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Logs the current user out.
   */
  public void logout() {
    try {
      sessionContext.getCurrentSession().ifPresent(authService::logout);
      sessionContext.endSession();
      io.printLine(CliMessages.LOGOUT_SUCCESS);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }

  /**
   * Recovers a password using a reset token flow.
   */
  public void recoverPassword() {
    try {
      String identifier = io.readLine(CliMessages.PROMPT_IDENTIFIER);
      PasswordResetToken token = passwordRecoveryService.requestPasswordReset(identifier);
      io.printLine(CliMessages.RESET_TOKEN_ISSUED + token.getToken());
      String tokenValue = io.readLine(CliMessages.PROMPT_TOKEN);
      String newPassword = io.readLine(CliMessages.PROMPT_NEW_PASSWORD);
      passwordRecoveryService.resetPassword(tokenValue, newPassword);
      io.printLine(CliMessages.PASSWORD_RESET_SUCCESS);
    } catch (DomainException exception) {
      io.printError(exception.getMessage());
    }
  }
}
