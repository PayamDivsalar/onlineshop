package org.example.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.ValidationException;

/**
 * Authenticated user session with start and end timestamps.
 */
public class UserSession {

  private final String id;
  private final User user;
  private final LocalDateTime startedAt;
  private LocalDateTime endedAt;

  private UserSession(User user) {
    this.id = UUID.randomUUID().toString();
    this.user = user;
    this.startedAt = LocalDateTime.now();
  }

  /**
   * Starts a new session for the given user.
   *
   * @param user authenticated user
   * @return active session
   */
  public static UserSession start(User user) {
    if (user == null) {
      throw new ValidationException("User must not be null");
    }
    return new UserSession(user);
  }

  /**
   * Ends this session.
   */
  public void end() {
    if (!isActive()) {
      throw new InvalidOperationException("Session already ended: " + id);
    }
    this.endedAt = LocalDateTime.now();
  }

  /**
   * Checks whether this session is still active.
   *
   * @return true when not ended
   */
  public boolean isActive() {
    return endedAt == null;
  }

  /**
   * Returns the session identifier.
   *
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the session user.
   *
   * @return user
   */
  public User getUser() {
    return user;
  }

  /**
   * Returns the start timestamp.
   *
   * @return started at
   */
  public LocalDateTime getStartedAt() {
    return startedAt;
  }

  /**
   * Returns the end timestamp when ended.
   *
   * @return optional ended at
   */
  public Optional<LocalDateTime> getEndedAt() {
    return Optional.ofNullable(endedAt);
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof UserSession session)) {
      return false;
    }
    return id.equals(session.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
