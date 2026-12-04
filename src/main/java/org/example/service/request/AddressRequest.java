package org.example.service.request;

/**
 * Request payload for creating or updating an address.
 *
 * @param title address title
 * @param recipientName recipient name
 * @param phone phone text
 * @param country country
 * @param city city
 * @param street street
 * @param postalCode postal code
 */
public record AddressRequest(
    String title,
    String recipientName,
    String phone,
    String country,
    String city,
    String street,
    String postalCode) {
}
