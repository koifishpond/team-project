package use_case.discovery;

import entity.matchmaking.ProfileId;
import java.util.UUID;

/** Binds discovery to an account already authenticated by the application's login owner. */
public interface DiscoverySessionDataAccessInterface extends ViewerSessionDataAccessInterface {
    UUID startSession(ProfileId authenticatedAccount);
    void endSession(UUID token);
}
