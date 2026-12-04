package org.example.service;

import java.util.List;
import org.example.model.Address;
import org.example.model.User;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.EntityNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.PhoneNumber;
import org.example.service.request.AddressRequest;

/**
 * Manages customer addresses stored on the user aggregate.
 */
public class AddressService {

  /**
   * Adds a new address for the user.
   *
   * @param user address owner
   * @param request address request
   * @return created address
   */
  public Address addAddress(User user, AddressRequest request) {
    requireUser(user);
    Address address = buildAddress(request);
    user.addAddress(address);
    return address;
  }

  /**
   * Updates an owned address.
   *
   * @param user address owner
   * @param addressId address identifier
   * @param request address request
   */
  public void updateAddress(User user, String addressId, AddressRequest request) {
    requireUser(user);
    Address existing = requireOwnedAddress(user, addressId);
    Address changes = buildAddress(request);
    existing.applyChanges(changes);
  }

  /**
   * Deletes an owned address.
   *
   * @param user address owner
   * @param addressId address identifier
   */
  public void deleteAddress(User user, String addressId) {
    requireUser(user);
    requireOwnedAddress(user, addressId);
    user.removeAddress(addressId);
  }

  /**
   * Makes an owned address the default.
   *
   * @param user address owner
   * @param addressId address identifier
   */
  public void makeDefault(User user, String addressId) {
    requireUser(user);
    requireOwnedAddress(user, addressId);
    user.makeDefaultAddress(addressId);
  }

  /**
   * Lists addresses for the user.
   *
   * @param user address owner
   * @return addresses
   */
  public List<Address> listAddresses(User user) {
    requireUser(user);
    return user.getAddresses();
  }

  private static Address buildAddress(AddressRequest request) {
    if (request == null) {
      throw new ValidationException("Address request must not be null");
    }
    return Address.builder()
        .title(request.title())
        .recipientName(request.recipientName())
        .phone(PhoneNumber.of(request.phone()))
        .country(request.country())
        .city(request.city())
        .street(request.street())
        .postalCode(request.postalCode())
        .build();
  }

  private static Address requireOwnedAddress(User user, String addressId) {
    if (addressId == null || addressId.isBlank()) {
      throw new ValidationException("Address id must not be blank");
    }
    if (!user.ownsAddress(addressId)) {
      throw new AccessDeniedException(
          "Address " + addressId + " does not belong to user " + user.getId());
    }
    return user.findAddress(addressId).orElseThrow(
        () -> new EntityNotFoundException("Address not found: " + addressId));
  }

  private static void requireUser(User user) {
    if (user == null) {
      throw new ValidationException("User must not be null");
    }
  }
}
