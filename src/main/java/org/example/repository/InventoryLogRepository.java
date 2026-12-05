package org.example.repository;

import java.util.List;
import org.example.model.InventoryLog;

/** Append-only store of inventory audit logs. */
public interface InventoryLogRepository {

  void add(InventoryLog log);

  List<InventoryLog> findByProductId(String productId);
}