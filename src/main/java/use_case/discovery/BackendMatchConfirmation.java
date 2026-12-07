package usecase.discovery;

import entity.matchmaking.ProfileId;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Participant-specific link from trusted backend Data Access. Independent of login and feed
 * sessions.
 */
public final class BackendMatchConfirmation {
  private final UUID matchId;
  private final ProfileId viewer;
  private final ProfileId candidate;
  private final UUID exposureId;
  private final UUID likeId;
  private final Instant confirmedAt;

  /** Creates a new BackendMatchConfirmation. */
  public BackendMatchConfirmation(
      UUID matchId,
      ProfileId viewer,
      ProfileId candidate,
      UUID exposureId,
      UUID likeId,
      Instant confirmedAt) {
    this.matchId = Objects.requireNonNull(matchId);
    this.viewer = Objects.requireNonNull(viewer);
    this.candidate = Objects.requireNonNull(candidate);
    if (viewer.equals(candidate)) {
      throw new IllegalArgumentException("Self match");
    }
    this.exposureId = Objects.requireNonNull(exposureId);
    this.likeId = Objects.requireNonNull(likeId);
    this.confirmedAt = Objects.requireNonNull(confirmedAt);
  }

  /**
   * Performs the match id operation.
    *
   * @return the match id
   */
  public UUID matchId() {
    return matchId;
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
   * Performs the exposure id operation.
    *
   * @return the exposure id
   */
  public UUID exposureId() {
    return exposureId;
  }

  /**
   * Performs the like id operation.
    *
   * @return the like id
   */
  public UUID likeId() {
    return likeId;
  }

  /**
   * Performs the confirmed at operation.
    *
   * @return the confirmed at
   */
  public Instant confirmedAt() {
    return confirmedAt;
  }

  /** Performs the sameDelivery operation. */
  public boolean sameDelivery(BackendMatchConfirmation other) {
    return matchId.equals(other.matchId)
        && viewer.equals(other.viewer)
        && candidate.equals(other.candidate)
        && exposureId.equals(other.exposureId)
        && likeId.equals(other.likeId)
        && confirmedAt.equals(other.confirmedAt);
  }
}
