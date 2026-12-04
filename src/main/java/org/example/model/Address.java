package org.example.model;

import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.PhoneNumber;
import org.example.model.valueobject.ShippingAddress;

/**
 * Customer delivery address owned by a user.
 */
public class Address {

  private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^[0-9]{5,10}$");

  private final String id;
  private String title;
  private String recipientName;
  private PhoneNumber phone;
  private String country;
  private String city;
  private String street;
  private String postalCode;
  private boolean defaultAddress;

  private Address(Builder builder) {
    this.id = UUID.randomUUID().toString();
    this.title = builder.title;
    this.recipientName = builder.recipientName;
    this.phone = builder.phone;
    this.country = builder.country;
    this.city = builder.city;
    this.street = builder.street;
    this.postalCode = builder.postalCode;
    this.defaultAddress = false;
  }

  /**
   * Creates a new address builder.
   *
   * @return builder
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Copies editable fields from another address, excluding id and default flag.
   *
   * @param source address providing new values
   */
  public void applyChanges(Address source) {
    if (source == null) {
      throw new ValidationException("Source address must not be null");
    }
    this.title = source.title;
    this.recipientName = source.recipientName;
    this.phone = source.phone;
    this.country = source.country;
    this.city = source.city;
    this.street = source.street;
    this.postalCode = source.postalCode;
  }

  /**
   * Marks this address as the default address.
   */
  public void markAsDefault() {
    this.defaultAddress = true;
  }

  /**
   * Clears the default flag on this address.
   */
  public void unmarkAsDefault() {
    this.defaultAddress = false;
  }

  /**
   * Checks whether this address is the default.
   *
   * @return true when default
   */
  public boolean isDefaultAddress() {
    return defaultAddress;
  }

  /**
   * Converts this address into a shipping snapshot.
   *
   * @return shipping address
   */
  public ShippingAddress toShippingAddress() {
    return ShippingAddress.from(this);
  }

  /**
   * Returns the address identifier.
   *
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the address title.
   *
   * @return title
   */
  public String getTitle() {
    return title;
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
   * @return phone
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
    if (!(other instanceof Address address)) {
      return false;
    }
    return id.equals(address.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  /**
   * Builder for validated address instances.
   */
  public static final class Builder {

    private String title;
    private String recipientName;
    private PhoneNumber phone;
    private String country;
    private String city;
    private String street;
    private String postalCode;

    private Builder() {
    }

    /**
     * Sets the address title.
     *
     * @param title title text
     * @return this builder
     */
    public Builder title(String title) {
      this.title = title;
      return this;
    }

    /**
     * Sets the recipient name.
     *
     * @param recipientName recipient name
     * @return this builder
     */
    public Builder recipientName(String recipientName) {
      this.recipientName = recipientName;
      return this;
    }

    /**
     * Sets the phone number.
     *
     * @param phone phone number
     * @return this builder
     */
    public Builder phone(PhoneNumber phone) {
      this.phone = phone;
      return this;
    }

    /**
     * Sets the country.
     *
     * @param country country name
     * @return this builder
     */
    public Builder country(String country) {
      this.country = country;
      return this;
    }

    /**
     * Sets the city.
     *
     * @param city city name
     * @return this builder
     */
    public Builder city(String city) {
      this.city = city;
      return this;
    }

    /**
     * Sets the street.
     *
     * @param street street text
     * @return this builder
     */
    public Builder street(String street) {
      this.street = street;
      return this;
    }

    /**
     * Sets the postal code.
     *
     * @param postalCode postal code digits
     * @return this builder
     */
    public Builder postalCode(String postalCode) {
      this.postalCode = postalCode;
      return this;
    }

    /**
     * Builds a validated address.
     *
     * @return address entity
     */
    public Address build() {
      requireText(title, "title");
      requireText(recipientName, "recipientName");
      if (phone == null) {
        throw new ValidationException("Address phone must not be null");
      }
      requireText(country, "country");
      requireText(city, "city");
      requireText(street, "street");
      requireText(postalCode, "postalCode");
      if (!POSTAL_CODE_PATTERN.matcher(postalCode.trim()).matches()) {
        throw new ValidationException(
            "Postal code must be 5 to 10 digits: " + postalCode);
      }
      this.title = title.trim();
      this.recipientName = recipientName.trim();
      this.country = country.trim();
      this.city = city.trim();
      this.street = street.trim();
      this.postalCode = postalCode.trim();
      return new Address(this);
    }

    private static void requireText(String value, String fieldName) {
      if (value == null || value.isBlank()) {
        throw new ValidationException("Address " + fieldName + " must not be blank");
      }
    }
  }
}
