package org.example.repository;

import java.util.List;
import org.example.model.Payment;

/** Collection-style store of payment attempts. */
public interface PaymentRepository {

  void add(Payment payment);

  List<Payment> findByOrderId(String orderId);
}