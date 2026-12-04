package org.example.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

  @Test
  void hashesWithSaltAndVerifies() {
    PasswordHasher hasher = new PasswordHasher();
    String hash = hasher.hash("Admin@123");
    assertTrue(hash.contains(":"));
    assertTrue(hasher.matches("Admin@123", hash));
    assertFalse(hasher.matches("wrong", hash));
    assertNotEquals(hash, hasher.hash("Admin@123"));
  }
}
