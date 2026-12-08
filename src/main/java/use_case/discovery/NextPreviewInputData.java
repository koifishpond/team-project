package use_case.discovery;

import java.util.Objects;
import java.util.UUID;

public final class NextPreviewInputData {
  private final UUID requestId;
  private final UUID sessionToken;

  public NextPreviewInputData(UUID requestId, UUID sessionToken) {

    this.requestId = Objects.requireNonNull(requestId);
    this.sessionToken = Objects.requireNonNull(sessionToken);
  }

  public UUID getRequestId() {
    return requestId;
  }

  public UUID getSessionToken() {
    return sessionToken;
  }
}
