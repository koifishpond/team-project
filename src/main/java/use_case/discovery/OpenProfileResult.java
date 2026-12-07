package usecase.discovery;

import java.util.Objects;
import java.util.Optional;

/** Represents OpenProfileResult. */
public final class OpenProfileResult {
  /** Defines the available Status values. */
  public enum Status {
    READY,
    PROFILE_UNAVAILABLE,
    SESSION_EXPIRED,
    RETRYABLE_FAILURE
  }

  private final Status status;
  private final PublicProfileDetailData detail;

  /**
   * Creates a new OpenProfileResult.
    *
   * @param status the status
   * @param detail the detail
   */
  private OpenProfileResult(Status status, PublicProfileDetailData detail) {
    this.status = Objects.requireNonNull(status);
    this.detail = detail;
  }

  /** Performs the unavailable operation. */
  public static OpenProfileResult unavailable(Status status) {
    if (status == Status.READY) {
      throw new IllegalArgumentException("READY needs detail");
    }
    return new OpenProfileResult(status, null);
  }

  /**
   * Performs the ready operation.
    *
   * @param detail the detail
   * @return the ready
   */
  public static OpenProfileResult ready(PublicProfileDetailData detail) {
    return new OpenProfileResult(Status.READY, Objects.requireNonNull(detail));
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
   * Returns the detail.
    *
   * @return the detail
   */
  public Optional<PublicProfileDetailData> getDetail() {
    return Optional.ofNullable(detail);
  }
}
