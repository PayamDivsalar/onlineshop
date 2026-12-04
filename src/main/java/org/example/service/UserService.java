package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.User;
import org.example.model.exception.DuplicateEntityException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.PhoneNumber;
import org.example.service.request.ProfileUpdateRequest;

/**
 * Manages in-memory user registration and profile updates.
 */
public class UserService {

  private final Map<String, User> usersById = new HashMap<>();
  private final PasswordHasher passwordHasher;

  /**
   * Creates a user service with the given password hasher.
   *
   * @param passwordHasher password hasher
   */
  public UserService(PasswordHasher passwordHasher) {
    if (passwordHasher == null) {
      throw new ValidationException("PasswordHasher must not be null");
    }
    this.passwordHasher = passwordHasher;
  }

  /**
   * Registers a customer account.
   *
   * @param email email text, optional when phone is provided
   * @param phone phone text, optional when email is provided
   * @param rawPassword plain password
   * @return registered customer
   */
  public User registerCustomer(String email, String phone, String rawPassword) {
    requirePassword(rawPassword);
    Email emailValue = parseOptionalEmail(email);
    PhoneNumber phoneValue = parseOptionalPhone(phone);
    if (emailValue == null && phoneValue == null) {
      throw new ValidationException("Email or phone is required");
    }
    assertUniqueContacts(emailValue, phoneValue, null);
    User user = User.registerCustomer(emailValue, phoneValue, passwordHasher.hash(rawPassword));
    usersById.put(user.getId(), user);
    return user;
  }

  /**
   * Registers an administrator account.
   *
   * @param email admin email
   * @param rawPassword plain password
   * @return registered admin
   */
  public User registerAdmin(String email, String rawPassword) {
    requirePassword(rawPassword);
    Email emailValue = Email.of(email);
    assertUniqueContacts(emailValue, null, null);
    User admin = User.createAdmin(emailValue, passwordHasher.hash(rawPassword));
    usersById.put(admin.getId(), admin);
    return admin;
  }

  /**
   * Returns the profile of the given user.
   *
   * @param user current user
   * @return same user profile
   */
  public User getProfile(User user) {
    requireUser(user);
    return user;
  }

  /**
   * Updates the profile of the given user.
   *
   * @param user current user
   * @param request profile update request
   */
  public void updateProfile(User user, ProfileUpdateRequest request) {
    requireUser(user);
    if (request == null) {
      throw new ValidationException("Profile update request must not be null");
    }
    Email emailValue = parseOptionalEmail(request.email());
    PhoneNumber phoneValue = parseOptionalPhone(request.phone());
    if (emailValue == null && phoneValue == null) {
      throw new ValidationException("Email or phone is required");
    }
    assertUniqueContacts(emailValue, phoneValue, user.getId());
    user.updateProfile(request.fullName(), emailValue, phoneValue);
  }

  /**
   * Finds a user by email or phone identifier.
   *
   * @param identifier email or phone
   * @return optional user
   */
  public Optional<User> findByIdentifier(String identifier) {
    if (identifier == null || identifier.isBlank()) {
      return Optional.empty();
    }
    return usersById.values().stream()
        .filter(user -> user.hasIdentifier(identifier.trim()))
        .findFirst();
  }

  private void assertUniqueContacts(Email email, PhoneNumber phone, String ignoredUserId) {
    for (User existing : usersById.values()) {
      if (ignoredUserId != null && existing.getId().equals(ignoredUserId)) {
        continue;
      }
      if (email != null && existing.getEmail().filter(email::equals).isPresent()) {
        throw new DuplicateEntityException("Email already registered: " + email.getValue());
      }
      if (phone != null && existing.getPhone().filter(phone::equals).isPresent()) {
        throw new DuplicateEntityException("Phone already registered: " + phone.getValue());
      }
    }
  }

  private static Email parseOptionalEmail(String email) {
    if (email == null || email.isBlank()) {
      return null;
    }
    return Email.of(email);
  }

  private static PhoneNumber parseOptionalPhone(String phone) {
    if (phone == null || phone.isBlank()) {
      return null;
    }
    return PhoneNumber.of(phone);
  }

  private static void requirePassword(String rawPassword) {
    if (rawPassword == null || rawPassword.isBlank()) {
      throw new ValidationException("Password must not be blank");
    }
    if (rawPassword.length() < User.MIN_PASSWORD_LENGTH) {
      throw new ValidationException(
          "Password must be at least " + User.MIN_PASSWORD_LENGTH + " characters");
    }
  }

  private static void requireUser(User user) {
    if (user == null) {
      throw new ValidationException("User must not be null");
    }
  }
}
