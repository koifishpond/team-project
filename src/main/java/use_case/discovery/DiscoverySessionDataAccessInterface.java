package usecase.discovery;

import entity.matchmaking.ProfileId;
import java.util.UUID;

/** Binds discovery to an account already authenticated by the application's login owner. */
public interface DiscoverySessionDataAccessInterface extends ViewerSessionDataAccessInterface {
  /**
   * Performs the start session operation.
    *
   * @param authenticatedAccount the authenticated account
   * @return the start session
   */
  UUID startSession(ProfileId authenticatedAccount);

  /**
   * Performs the end session operation.
    *
   * @param token the token
   */
  void endSession(UUID token);
}
