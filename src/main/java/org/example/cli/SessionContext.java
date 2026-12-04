package org.example.cli;

import java.util.Optional;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.ValidationException;

/**
 * Holds the current authenticated session for the CLI.
 */
public class SessionContext {

  private UserSession currentSession;

  /**
   * Starts tracking the given session.
   *
   * @param session authenticated session
   */
  public void startSession(UserSession session) {
    if (session == null) {
      throw new ValidationException("Session must not be null");
    }
    this.currentSession = session;
  }

  /**
   * Ends and clears the current session.
   */
  public void endSession() {
    if (currentSession != null && currentSession.isActive()) {
      currentSession.end();
    }
    currentSession = null;
  }

  /**
   * Checks whether a user is logged in with an active session.
   *
   * @return true when logged in
   */
  public boolean isLoggedIn() {
    return currentSession != null && currentSession.isActive();
  }

  /**
   * Returns the current user when logged in.
   *
   * @return optional user
   */
  public Optional<User> getCurrentUser() {
    if (!isLoggedIn()) {
      return Optional.empty();
    }
    return Optional.of(currentSession.getUser());
  }

  /**
   * Returns the current session when logged in.
   *
   * @return optional session
   */
  public Optional<UserSession> getCurrentSession() {
    if (!isLoggedIn()) {
      return Optional.empty();
    }
    return Optional.of(currentSession);
  }

  /**
   * Returns the current user or fails when not logged in.
   *
   * @return current user
   */
  public User requireUser() {
    return getCurrentUser().orElseThrow(
        () -> new AuthenticationException(CliMessages.LOGIN_REQUIRED));
  }
}
