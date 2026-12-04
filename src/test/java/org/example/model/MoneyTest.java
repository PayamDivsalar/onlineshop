package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;
import org.junit.jupiter.api.Test;

class MoneyTest {

  @Test
  void createsScaledNonNegativeAmount() {
    Money money = Money.of(new BigDecimal("10.5"));
    assertEquals(new BigDecimal("10.50"), money.getAmount());
  }

  @Test
  void rejectsNegativeAmount() {
    assertThrows(ValidationException.class, () -> Money.of("-1.00"));
  }

  @Test
  void addsAndMultiplies() {
    Money total = Money.of("10.00").add(Money.of("2.50")).multiply(2);
    assertEquals(Money.of("25.00"), total);
    assertTrue(total.isGreaterThan(Money.of("20.00")));
    assertFalse(Money.zero().isGreaterThan(Money.zero()));
    assertTrue(Money.zero().isZero());
  }
}
