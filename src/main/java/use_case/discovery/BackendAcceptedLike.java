package usecase.discovery;

import entity.matchmaking.ProfileId;
import java.time.Instant;
import java.util.Objects;

/** An already-accepted like from the trusted backend, with the original interaction payload. */
public final class BackendAcceptedLike {
  private final ProfileId viewer;
  private final ProfileId candidate;
  private final FeedbackEvent event;
  private final Instant acceptedAt;

  /** Creates a new BackendAcceptedLike. */
  public BackendAcceptedLike(
      ProfileId viewer, ProfileId candidate, FeedbackEvent event, Instant acceptedAt) {
    this.viewer = Objects.requireNonNull(viewer);
    this.candidate = Objects.requireNonNull(candidate);
    this.event = Objects.requireNonNull(event);
    this.acceptedAt = Objects.requireNonNull(acceptedAt);
    if (viewer.equals(candidate) || event.type() != FeedbackEvent.Type.LIKE) {
      throw new IllegalArgumentException("Invalid accepted like");
    }
  }

  /**
   * Performs the viewer operation.
    *
   * @return the viewer
   */
  public ProfileId viewer() {
    return viewer;
  }

  /**
   * Performs the candidate operation.
    *
   * @return the candidate
   */
  public ProfileId candidate() {
    return candidate;
  }

  /**
   * Performs the event operation.
    *
   * @return the event
   */
  public FeedbackEvent event() {
    return event;
  }

  /**
   * Performs the accepted at operation.
    *
   * @return the accepted at
   */
  public Instant acceptedAt() {
    return acceptedAt;
  }
}
