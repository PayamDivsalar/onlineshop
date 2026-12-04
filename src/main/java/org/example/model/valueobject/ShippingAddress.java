package org.example.model.valueobject;

import java.util.Objects;
import org.example.model.Address;
import org.example.model.exception.ValidationException;

/**
 * Immutable shipping address snapshot captured at order time.
 */
public final class ShippingAddress {

  private final String recipientName;
  private final PhoneNumber phone;
  private final String country;
  private final String city;
  private final String street;
  private final String postalCode;

  private ShippingAddress(
      String recipientName,
      PhoneNumber phone,
      String country,
      String city,
      String street,
      String postalCode) {
    this.recipientName = recipientName;
    this.phone = phone;
    this.country = country;
    this.city = city;
    this.street = street;
    this.postalCode = postalCode;
  }

  /**
   * Creates a shipping address snapshot from a customer address.
   *
   * @param address source address entity
   * @return shipping address snapshot
   */
  public static ShippingAddress from(Address address) {
    if (address == null) {
      throw new ValidationException("Address must not be null");
    }
    return new ShippingAddress(
        address.getRecipientName(),
        address.getPhone(),
        address.getCountry(),
        address.getCity(),
        address.getStreet(),
        address.getPostalCode());
  }

  /**
   * Returns the recipient name.
   *
   * @return recipient name
   */
  public String getRecipientName() {
    return recipientName;
  }

  /**
   * Returns the phone number.
   *
   * @return phone number
   */
  public PhoneNumber getPhone() {
    return phone;
  }

  /**
   * Returns the country.
   *
   * @return country
   */
  public String getCountry() {
    return country;
  }

  /**
   * Returns the city.
   *
   * @return city
   */
  public String getCity() {
    return city;
  }

  /**
   * Returns the street.
   *
   * @return street
   */
  public String getStreet() {
    return street;
  }

  /**
   * Returns the postal code.
   *
   * @return postal code
   */
  public String getPostalCode() {
    return postalCode;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof ShippingAddress address)) {
      return false;
    }
    return recipientName.equals(address.recipientName)
        && phone.equals(address.phone)
        && country.equals(address.country)
        && city.equals(address.city)
        && street.equals(address.street)
        && postalCode.equals(address.postalCode);
  }

  @Override
  public int hashCode() {
    return Objects.hash(recipientName, phone, country, city, street, postalCode);
  }
}
