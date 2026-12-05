package org.example.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Sha256PasswordHasherTest extends PasswordHasherContract {

  @Override
  protected PasswordHasher createHasher() {
    return new Sha256PasswordHasher();
  }

  @Test
  void storedFormatIsSaltColonHash() {
    assertTrue(createHasher().hash("Admin@123").contains(":"));
  }
}
