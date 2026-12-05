package org.example.service;

import static org.example.service.Guards.requireUser;

import java.util.Optional;
import org.example.model.User;
import org.example.model.exception.DuplicateEntityException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.PhoneNumber;
import org.example.repository.UserRepository;
import org.example.service.request.ProfileUpdateRequest;

/**
 * Manages user registration and profile updates.
 */
public class UserService implements UserLookup {

  private final UserRepository userRepository;
  private final PasswordHasher passwordHasher;

  /**
   * Creates a user service.
   *
   * @param userRepository user store
   * @param passwordHasher password hasher
   */
  public UserService(UserRepository userRepository, PasswordHasher passwordHasher) {
    if (userRepository == null || passwordHasher == null) {
      throw new ValidationException("UserService dependencies must not be null");
    }
    this.userRepository = userRepository;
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
    userRepository.add(user);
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
    userRepository.add(admin);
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
  @Override
  public Optional<User> findByIdentifier(String identifier) {
    if (identifier == null || identifier.isBlank()) {
      return Optional.empty();
    }
    return userRepository.findByIdentifier(identifier.trim());
  }

  private void assertUniqueContacts(Email email, PhoneNumber phone, String ignoredUserId) {
    if (email != null && isTakenByAnotherUser(userRepository.findByEmail(email), ignoredUserId)) {
      throw new DuplicateEntityException("Email already registered: " + email.getValue());
    }
    if (phone != null && isTakenByAnotherUser(userRepository.findByPhone(phone), ignoredUserId)) {
      throw new DuplicateEntityException("Phone already registered: " + phone.getValue());
    }
  }

  private static boolean isTakenByAnotherUser(Optional<User> owner, String ignoredUserId) {
    return owner.filter(user -> !user.getId().equals(ignoredUserId)).isPresent();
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
}
