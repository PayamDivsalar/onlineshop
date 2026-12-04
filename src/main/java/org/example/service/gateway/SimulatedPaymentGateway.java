package org.example.service.gateway;

import java.util.UUID;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;
import org.example.service.request.CardDetails;

/**
 * Simulated payment gateway with deterministic success and failure rules.
 */
public class SimulatedPaymentGateway implements PaymentGateway {

  private static final String FAILING_SUFFIX = "0000";
  private static final String MISMATCH_SUFFIX = "9999";
  private static final String FAILURE_REASON = "Card declined by simulated gateway";

  /**
   * Charges using simulated card-ending rules.
   *
   * @param amount amount to charge
   * @param card temporary card details
   * @return gateway result
   */
  @Override
  public GatewayResult charge(Money amount, CardDetails card) {
    if (amount == null) {
      throw new ValidationException("Charge amount must not be null");
    }
    if (card == null || card.cardNumber() == null || card.cardNumber().isBlank()) {
      throw new ValidationException("Card number must not be blank");
    }
    String cardNumber = card.cardNumber().trim();
    if (cardNumber.endsWith(FAILING_SUFFIX)) {
      return new GatewayResult(false, null, Money.zero(), FAILURE_REASON);
    }
    if (cardNumber.endsWith(MISMATCH_SUFFIX)) {
      Money mismatched = amount.add(Money.of("1.00"));
      return new GatewayResult(true, UUID.randomUUID().toString(), mismatched, null);
    }
    return new GatewayResult(true, UUID.randomUUID().toString(), amount, null);
  }
}
