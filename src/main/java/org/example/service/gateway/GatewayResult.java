package org.example.service.gateway;

import org.example.model.valueobject.Money;

/**
 * Result returned by a payment gateway charge attempt.
 *
 * @param successful whether the charge succeeded
 * @param reference gateway reference
 * @param paidAmount amount reported by the gateway
 * @param failureReason failure explanation when unsuccessful
 */
public record GatewayResult(
    boolean successful,
    String reference,
    Money paidAmount,
    String failureReason) {
}
