package usecase.discovery;

import java.util.Objects;
import java.util.Optional;

/** Represents SessionReadResult. */
public final class SessionReadResult {
  /** Defines the available Status values. */
  public enum Status {
    RESOLVED,
    SESSION_EXPIRED,
    UNAVAILABLE
  }

  private final Status status;
  private final ResolvedViewer viewer;

  /**
   * Creates a new SessionReadResult.
    *
   * @param status the status
   * @param viewer the viewer
   */
  private SessionReadResult(Status status, ResolvedViewer viewer) {
    this.status = status;
    this.viewer = viewer;
  }

  /**
   * Performs the success operation.
    *
   * @param viewer the viewer
   * @return the success
   */
  public static SessionReadResult success(ResolvedViewer viewer) {
    return new SessionReadResult(Status.RESOLVED, Objects.requireNonNull(viewer));
  }

  /** Performs the failure operation. */
  public static SessionReadResult failure(Status status) {
    if (Objects.requireNonNull(status) == Status.RESOLVED) {
      throw new IllegalArgumentException("Success requires data");
    }
    return new SessionReadResult(status, null);
  }

  /**
   * Returns the status.
    *
   * @return the status
   */
  public Status getStatus() {
    return status;
  }

  /**
   * Returns the viewer.
    *
   * @return the viewer
   */
  public Optional<ResolvedViewer> getViewer() {
    return Optional.ofNullable(viewer);
  }
}
