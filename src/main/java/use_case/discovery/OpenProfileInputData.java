package usecase.discovery;

import java.util.Objects;
import java.util.UUID;

/** Represents OpenProfileInputData. */
public final class OpenProfileInputData {
  private final UUID requestId;
  private final UUID sessionToken;
  private final UUID exposureId;

  /** Creates a new OpenProfileInputData. */
  public OpenProfileInputData(UUID requestId, UUID sessionToken, UUID exposureId) {
    this.requestId = Objects.requireNonNull(requestId);
    this.sessionToken = Objects.requireNonNull(sessionToken);
    this.exposureId = Objects.requireNonNull(exposureId);
  }

  /**
   * Returns the request id.
    *
   * @return the request id
   */
  public UUID getRequestId() {
    return requestId;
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
   * Returns the exposure id.
    *
   * @return the exposure id
   */
  public UUID getExposureId() {
    return exposureId;
  }
}
