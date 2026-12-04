package org.example.service.gateway;

import org.example.model.valueobject.Money;
import org.example.service.request.CardDetails;

/**
 * Abstraction over an external payment provider.
 */
public interface PaymentGateway {

  /**
   * Charges the given amount using temporary card details.
   *
   * @param amount amount to charge
   * @param card temporary card details
   * @return gateway result
   */
  GatewayResult charge(Money amount, CardDetails card);
}
