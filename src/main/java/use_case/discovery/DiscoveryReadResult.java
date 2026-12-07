package usecase.discovery;

import java.util.Objects;
import java.util.Optional;

/** Represents DiscoveryReadResult. */
public final class DiscoveryReadResult {
  /**
   * Data Access adapters validate raw stored structure at this boundary, before returning a read.
   */
  public static DiscoveryReadResult validated(
      java.util.function.Supplier<DiscoverySnapshot> decode) {
    try {
      return success(decode.get());
    } catch (IllegalArgumentException | NullPointerException malformedStoredData) {
      return failure(Status.UNAVAILABLE);
    }
  }

  /** Defines the available Status values. */
  public enum Status {
    LOADED,
    VIEWER_UNAVAILABLE,
    UNAVAILABLE
  }

  private final Status status;
  private final DiscoverySnapshot snapshot;

  /**
   * Creates a new DiscoveryReadResult.
    *
   * @param status the status
   * @param snapshot the snapshot
   */
  private DiscoveryReadResult(Status status, DiscoverySnapshot snapshot) {
    this.status = status;
    this.snapshot = snapshot;
  }

  /**
   * Performs the success operation.
    *
   * @param snapshot the snapshot
   * @return the success
   */
  public static DiscoveryReadResult success(DiscoverySnapshot snapshot) {
    return new DiscoveryReadResult(Status.LOADED, Objects.requireNonNull(snapshot));
  }

  /** Performs the failure operation. */
  public static DiscoveryReadResult failure(Status status) {
    if (Objects.requireNonNull(status) == Status.LOADED) {
      throw new IllegalArgumentException("Success requires data");
    }
    return new DiscoveryReadResult(status, null);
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
   * Returns the snapshot.
    *
   * @return the snapshot
   */
  public Optional<DiscoverySnapshot> getSnapshot() {
    return Optional.ofNullable(snapshot);
  }
}
