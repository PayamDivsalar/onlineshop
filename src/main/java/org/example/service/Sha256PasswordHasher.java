package org.example.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;
import org.example.model.exception.ValidationException;

/**
 * Hashes and verifies passwords using SHA-256 with a random salt.
 */
public class Sha256PasswordHasher implements PasswordHasher {

  private static final String ALGORITHM = "SHA-256";
  private static final int SALT_BYTES = 16;
  private static final String SEPARATOR = ":";

  private final SecureRandom secureRandom = new SecureRandom();

  /**
   * Hashes a raw password with a newly generated salt.
   *
   * @param rawPassword plain password
   * @return salt and hash joined by a colon
   */
  @Override
  public String hash(String rawPassword) {
    requireRawPassword(rawPassword);
    byte[] salt = new byte[SALT_BYTES];
    secureRandom.nextBytes(salt);
    String saltHex = HexFormat.of().formatHex(salt);
    String hashHex = digest(rawPassword, saltHex);
    return saltHex + SEPARATOR + hashHex;
  }

  /**
   * Checks whether a raw password matches a stored hash.
   *
   * @param rawPassword plain password
   * @param passwordHash stored salt:hash value
   * @return true when the password matches
   */
  @Override
  public boolean matches(String rawPassword, String passwordHash) {
    if (rawPassword == null || passwordHash == null || !passwordHash.contains(SEPARATOR)) {
      return false;
    }
    String[] parts = passwordHash.split(SEPARATOR, 2);
    if (parts.length != 2) {
      return false;
    }
    String expectedHash = digest(rawPassword, parts[0]);
    return MessageDigest.isEqual(
        expectedHash.getBytes(StandardCharsets.UTF_8),
        parts[1].getBytes(StandardCharsets.UTF_8));
  }

  private String digest(String rawPassword, String saltHex) {
    try {
      MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
      digest.update(saltHex.getBytes(StandardCharsets.UTF_8));
      byte[] hashed = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hashed);
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 algorithm is unavailable", exception);
    }
  }

  private static void requireRawPassword(String rawPassword) {
    if (rawPassword == null || rawPassword.isBlank()) {
      throw new ValidationException("Raw password must not be blank");
    }
  }
}
