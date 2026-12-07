package usecase.discovery;

import java.util.Objects;
import java.util.UUID;

/** Represents NextPreviewInputData. */
public final class NextPreviewInputData {
  private final UUID requestId;
  private final UUID sessionToken;

  /** Creates a new NextPreviewInputData. */
  public NextPreviewInputData(UUID requestId, UUID sessionToken) {

    this.requestId = Objects.requireNonNull(requestId);
    this.sessionToken = Objects.requireNonNull(sessionToken);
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
}
