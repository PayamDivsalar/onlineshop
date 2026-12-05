package org.example.service;

/**
 * Abstraction over password hashing and verification.
 *
 * <p>Services depend on this contract so the hashing algorithm can change without touching
 * registration, login, or password-recovery code. Every implementation must satisfy the same
 * contract: {@code matches(p, hash(p))} is true, two hashes of the same password may differ
 * (salting), and {@code matches} never throws for malformed stored hashes - it returns false.
 */
public interface PasswordHasher {

  /**
   * Hashes a raw password.
   *
   * @param rawPassword plain password, must not be blank
   * @return self-contained hash string that can later be verified by {@link #matches}
   */
  String hash(String rawPassword);

  /**
   * Checks whether a raw password matches a stored hash.
   *
   * @param rawPassword plain password, may be null
   * @param passwordHash value previously returned by {@link #hash}, may be null or malformed
   * @return true only when the password matches the stored hash
   */
  boolean matches(String rawPassword, String passwordHash);
}
