package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.example.model.enums.UserRole;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.EntityNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.PhoneNumber;

/**
 * Registered shop user with profile, role, and owned addresses.
 */
public class User {

  /** Minimum allowed password length before hashing. */
  public static final int MIN_PASSWORD_LENGTH = 8;

  private static final String DEFAULT_FULL_NAME = "";

  private final String id;
  private String fullName;
  private Email email;
  private PhoneNumber phone;
  private String passwordHash;
  private final UserRole role;
  private final LocalDateTime createdAt;
  private final List<Address> addresses;

  private User(Email email, PhoneNumber phone, String passwordHash, UserRole role) {
    this.id = UUID.randomUUID().toString();
    this.fullName = DEFAULT_FULL_NAME;
    this.email = email;
    this.phone = phone;
    this.passwordHash = passwordHash;
    this.role = role;
    this.createdAt = LocalDateTime.now();
    this.addresses = new ArrayList<>();
  }

  /**
   * Registers a new customer account.
   *
   * @param email customer email, may be null when phone is present
   * @param phone customer phone, may be null when email is present
   * @param passwordHash hashed password
   * @return customer user
   */
  public static User registerCustomer(Email email, PhoneNumber phone, String passwordHash) {
    requireContact(email, phone);
    requirePasswordHash(passwordHash);
    return new User(email, phone, passwordHash, UserRole.CUSTOMER);
  }

  /**
   * Creates an administrator account.
   *
   * @param email admin email
   * @param passwordHash hashed password
   * @return admin user
   */
  public static User createAdmin(Email email, String passwordHash) {
    if (email == null) {
      throw new ValidationException("Admin email must not be null");
    }
    requirePasswordHash(passwordHash);
    return new User(email, null, passwordHash, UserRole.ADMIN);
  }

  /**
   * Checks whether this user is an administrator.
   *
   * @return true when role is ADMIN
   */
  public boolean isAdmin() {
    return role == UserRole.ADMIN;
  }

  /**
   * Asserts that this user is an administrator.
   *
   * @throws AccessDeniedException when the user is not an admin
   */
  public void assertAdmin() {
    if (!isAdmin()) {
      throw new AccessDeniedException("Admin privileges required for user " + id);
    }
  }

  /**
   * Checks whether the identifier matches email or phone.
   *
   * @param identifier email or phone text
   * @return true when matched
   */
  public boolean hasIdentifier(String identifier) {
    if (identifier == null || identifier.isBlank()) {
      return false;
    }
    String normalized = identifier.trim();
    if (email != null && email.getValue().equalsIgnoreCase(normalized)) {
      return true;
    }
    return phone != null && phone.getValue().equals(normalized);
  }

  /**
   * Checks whether the provided hash matches the stored password hash.
   *
   * @param passwordHash candidate hash
   * @return true when equal
   */
  public boolean hasPasswordHash(String passwordHash) {
    return this.passwordHash != null && this.passwordHash.equals(passwordHash);
  }

  /**
   * Replaces the stored password hash.
   *
   * @param newPasswordHash new hashed password
   */
  public void changePasswordHash(String newPasswordHash) {
    requirePasswordHash(newPasswordHash);
    this.passwordHash = newPasswordHash;
  }

  /**
   * Updates profile contact fields.
   *
   * @param fullName display name
   * @param email new email
   * @param phone new phone
   */
  public void updateProfile(String fullName, Email email, PhoneNumber phone) {
    requireContact(email, phone);
    this.fullName = fullName == null ? DEFAULT_FULL_NAME : fullName.trim();
    this.email = email;
    this.phone = phone;
  }

  /**
   * Adds an address to this user.
   *
   * @param address address to add
   */
  public void addAddress(Address address) {
    if (address == null) {
      throw new ValidationException("Address must not be null");
    }
    addresses.add(address);
    if (addresses.size() == 1) {
      address.markAsDefault();
    }
  }

  /**
   * Removes an address by id.
   *
   * @param addressId address identifier
   */
  public void removeAddress(String addressId) {
    Address address = requireOwnedAddress(addressId);
    boolean wasDefault = address.isDefaultAddress();
    addresses.remove(address);
    if (wasDefault && !addresses.isEmpty()) {
      addresses.get(0).markAsDefault();
    }
  }

  /**
   * Finds an owned address by id.
   *
   * @param addressId address identifier
   * @return optional address
   */
  public Optional<Address> findAddress(String addressId) {
    return addresses.stream()
        .filter(address -> address.getId().equals(addressId))
        .findFirst();
  }

  /**
   * Checks whether this user owns the address.
   *
   * @param addressId address identifier
   * @return true when owned
   */
  public boolean ownsAddress(String addressId) {
    return findAddress(addressId).isPresent();
  }

  /**
   * Returns the default address when one exists.
   *
   * @return optional default address
   */
  public Optional<Address> getDefaultAddress() {
    return addresses.stream().filter(Address::isDefaultAddress).findFirst();
  }

  /**
   * Makes the given address the only default address.
   *
   * @param addressId address identifier
   */
  public void makeDefaultAddress(String addressId) {
    Address selected = requireOwnedAddress(addressId);
    for (Address address : addresses) {
      address.unmarkAsDefault();
    }
    selected.markAsDefault();
  }

  /**
   * Returns an unmodifiable view of addresses.
   *
   * @return addresses
   */
  public List<Address> getAddresses() {
    return Collections.unmodifiableList(addresses);
  }

  /**
   * Returns the user identifier.
   *
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the full name.
   *
   * @return full name
   */
  public String getFullName() {
    return fullName;
  }

  /**
   * Returns the email when present.
   *
   * @return optional email
   */
  public Optional<Email> getEmail() {
    return Optional.ofNullable(email);
  }

  /**
   * Returns the phone when present.
   *
   * @return optional phone
   */
  public Optional<PhoneNumber> getPhone() {
    return Optional.ofNullable(phone);
  }

  /**
   * Returns the password hash.
   *
   * @return password hash
   */
  public String getPasswordHash() {
    return passwordHash;
  }

  /**
   * Returns the user role.
   *
   * @return role
   */
  public UserRole getRole() {
    return role;
  }

  /**
   * Returns the creation timestamp.
   *
   * @return created at
   */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof User user)) {
      return false;
    }
    return id.equals(user.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  private Address requireOwnedAddress(String addressId) {
    return findAddress(addressId).orElseThrow(
        () -> new EntityNotFoundException("Address not found: " + addressId));
  }

  private static void requireContact(Email email, PhoneNumber phone) {
    if (email == null && phone == null) {
      throw new ValidationException("Email or phone is required");
    }
  }

  private static void requirePasswordHash(String passwordHash) {
    if (passwordHash == null || passwordHash.isBlank()) {
      throw new ValidationException("Password hash must not be blank");
    }
  }
}
