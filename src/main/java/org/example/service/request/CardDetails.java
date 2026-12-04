package org.example.service.request;

/**
 * Temporary card details used only during a payment attempt.
 *
 * @param cardNumber card number
 * @param expiryDate expiry date
 * @param cvv card verification value
 */
public record CardDetails(String cardNumber, String expiryDate, String cvv) {
}
