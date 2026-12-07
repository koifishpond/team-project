package usecase.discovery;

import entity.matchmaking.ProfileId;
import java.util.Objects;
import java.util.UUID;

/** Represents ResolvedViewer. */
public final class ResolvedViewer {
  private final ProfileId viewerId;
  private final UUID loginSessionId;
  private final UUID discoverySessionId;

  /** Creates a new ResolvedViewer. */
  public ResolvedViewer(ProfileId viewerId, UUID loginSessionId, UUID discoverySessionId) {

    this.viewerId = Objects.requireNonNull(viewerId);
    this.loginSessionId = Objects.requireNonNull(loginSessionId);
    this.discoverySessionId = Objects.requireNonNull(discoverySessionId);
  }

  /**
   * Returns the viewer id.
    *
   * @return the viewer id
   */
  public ProfileId getViewerId() {
    return viewerId;
  }

  /**
   * Returns the login session id.
    *
   * @return the login session id
   */
  public UUID getLoginSessionId() {
    return loginSessionId;
  }

  /**
   * Returns the discovery session id.
    *
   * @return the discovery session id
   */
  public UUID getDiscoverySessionId() {
    return discoverySessionId;
  }
}
