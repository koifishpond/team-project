package usecase.discovery;

import entity.matchmaking.DiscoveryProfile;
import entity.matchmaking.FieldError;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Local fixture profile commit result. Live Profile integration remains owned by its team. */
public final class ProfileCommitResult {
  /** Defines the available Status values. */
  public enum Status {
    SUCCESS,
    VALIDATION_FAILED,
    STALE_REVISION,
    INVALID_TRANSITION,
    PROFILE_UNAVAILABLE,
    SESSION_EXPIRED,
    RETRYABLE_FAILURE
  }

  private final Status status;
  private final DiscoveryProfile profile;
  private final Map<String, FieldError> fieldErrors;

  /**
   * Creates a new ProfileCommitResult.
    *
   * @param status the status
   * @param profile the profile
   * @param errors the errors
   */
  private ProfileCommitResult(
      Status status, DiscoveryProfile profile, Map<String, FieldError> errors) {
    this.status = Objects.requireNonNull(status);
    this.profile = profile;
    fieldErrors = Map.copyOf(errors);
  }

  /**
   * Performs the success operation.
    *
   * @param profile the profile
   * @return the success
   */
  public static ProfileCommitResult success(DiscoveryProfile profile) {
    return new ProfileCommitResult(Status.SUCCESS, Objects.requireNonNull(profile), Map.of());
  }

  /** Performs the failure operation. */
  public static ProfileCommitResult failure(Status status) {
    if (status == Status.SUCCESS || status == Status.VALIDATION_FAILED) {
      throw new IllegalArgumentException("Payload required");
    }
    return new ProfileCommitResult(status, null, Map.of());
  }

  /** Performs the invalid operation. */
  public static ProfileCommitResult invalid(Map<String, FieldError> errors) {
    if (errors.isEmpty()) {
      throw new IllegalArgumentException("Errors required");
    }
    return new ProfileCommitResult(Status.VALIDATION_FAILED, null, errors);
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
   * Returns the profile.
    *
   * @return the profile
   */
  public Optional<DiscoveryProfile> getProfile() {
    return Optional.ofNullable(profile);
  }

  /**
   * Returns the field errors.
    *
   * @return the field errors
   */
  public Map<String, FieldError> getFieldErrors() {
    return fieldErrors;
  }
}
