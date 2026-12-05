package org.example.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.example.AppContext;
import org.example.model.PasswordResetToken;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.DuplicateEntityException;
import org.example.model.exception.EntityNotFoundException;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;
import org.example.service.request.ProfileUpdateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PasswordRecoveryServiceTest {

  private AppContext context;

  @BeforeEach
  void setUp() {
    context = AppContext.create();
    context.getUserService().registerCustomer("forgot@shop.com", null, "Password1");
  }

  @Test
  void resetTokenChangesThePasswordExactlyOnce() {
    PasswordRecoveryService recovery = context.getPasswordRecoveryService();
    PasswordResetToken token = recovery.requestPasswordReset("forgot@shop.com");

    recovery.resetPassword(token.getToken(), "NewPassword1");

    assertDoesNotThrow(() -> context.getAuthService().login("forgot@shop.com", "NewPassword1"));
    assertThrows(
        AuthenticationException.class,
        () -> context.getAuthService().login("forgot@shop.com", "Password1"));
    assertThrows(
        InvalidOperationException.class,
        () -> recovery.resetPassword(token.getToken(), "AnotherPass1"));
  }

  @Test
  void unknownIdentifierAndUnknownTokenAreRejected() {
    PasswordRecoveryService recovery = context.getPasswordRecoveryService();
    assertThrows(
        EntityNotFoundException.class, () -> recovery.requestPasswordReset("nobody@shop.com"));
    assertThrows(
        EntityNotFoundException.class, () -> recovery.resetPassword("no-such-token", "Password9"));
    assertThrows(ValidationException.class, () -> recovery.requestPasswordReset(" "));
  }

  @Test
  void profileUpdateMayKeepOwnEmailButNotTakeSomeoneElses() {
    var owner = context.getUserService().findByIdentifier("forgot@shop.com").orElseThrow();
    context.getUserService().registerCustomer("other@shop.com", null, "Password1");

    assertDoesNotThrow(() -> context.getUserService()
        .updateProfile(owner, new ProfileUpdateRequest("Name", "forgot@shop.com", null)));
    assertThrows(
        DuplicateEntityException.class,
        () -> context.getUserService()
            .updateProfile(owner, new ProfileUpdateRequest("Name", "other@shop.com", null)));
  }
}
