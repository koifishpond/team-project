package usecase.discovery;

import java.util.Objects;
import java.util.UUID;

/** Represents InteractionInputData. */
public final class InteractionInputData {
  private final UUID sessionToken;
  private final FeedbackEvent event;

  /**
   * Creates a new InteractionInputData.
    *
   * @param sessionToken the session token
   * @param event the event
   */
  public InteractionInputData(UUID sessionToken, FeedbackEvent event) {
    this.sessionToken = Objects.requireNonNull(sessionToken);
    this.event = Objects.requireNonNull(event);
  }

  /**
   * Returns the session token.
    *
   * @return the session token
   */
  public UUID getSessionToken() {
    return sessionToken;
  }

  /**
   * Returns the event.
    *
   * @return the event
   */
  public FeedbackEvent getEvent() {
    return event;
  }
}
