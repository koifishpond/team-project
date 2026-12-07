package interfaceadapter.discovery;

import java.util.Objects;
import java.util.UUID;
import usecase.discovery.NextPreviewInputBoundary;
import usecase.discovery.NextPreviewInputData;

/** Represents DiscoveryController. */
public final class DiscoveryController {
  private final NextPreviewInputBoundary input;

  public DiscoveryController(NextPreviewInputBoundary input) {
    this.input = Objects.requireNonNull(input);
  }

  public void next(UUID requestId, UUID sessionToken) {
    input.execute(new NextPreviewInputData(requestId, sessionToken));
  }

  /** Malformed text is rejected here, before a valid Use Case invocation exists. */
  public void next(String requestId, String sessionToken) {
    next(parse(requestId), parse(sessionToken));
  }

  private UUID parse(String value) {
    UUID parsed = UUID.fromString(Objects.requireNonNull(value));
    if (!parsed.toString().equalsIgnoreCase(value)) {
      throw new IllegalArgumentException("Canonical UUID required");
    }
    return parsed;
  }
}
