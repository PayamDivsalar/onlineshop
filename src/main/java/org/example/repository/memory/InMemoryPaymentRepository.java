package org.example.repository.memory;

import java.util.ArrayList;
import java.util.List;
import org.example.model.Payment;
import org.example.repository.PaymentRepository;

public class InMemoryPaymentRepository implements PaymentRepository {

  private final List<Payment> payments = new ArrayList<>();

  @Override
  public void add(Payment payment) {
    payments.add(payment);
  }

  @Override
  public List<Payment> findByOrderId(String orderId) {
    return payments.stream()
        .filter(payment -> payment.getOrder().getId().equals(orderId))
        .toList();
  }
}