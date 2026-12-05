package org.example.repository.memory;

import java.util.ArrayList;
import java.util.List;
import org.example.model.InventoryLog;
import org.example.repository.InventoryLogRepository;

public class InMemoryInventoryLogRepository implements InventoryLogRepository {

  private final List<InventoryLog> logs = new ArrayList<>();

  @Override
  public void add(InventoryLog log) {
    logs.add(log);
  }

  @Override
  public List<InventoryLog> findByProductId(String productId) {
    return logs.stream()
        .filter(log -> log.getProduct().getId().equals(productId))
        .toList();
  }
}