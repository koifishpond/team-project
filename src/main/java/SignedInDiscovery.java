import entity.matchmaking.ProfileId;
import interface_adapter.Profile.Login.LoginToken;
import java.util.Objects;
import java.util.UUID;
import use_case.discovery.DiscoverySessionDataAccessInterface;

/** The login owner's authenticated account and the Profile owner's setup callback. */
public final class SignedInDiscovery implements AutoCloseable {
    private final ProfileId account;
    private final DiscoverySessionDataAccessInterface sessions;
    private final Runnable profileSetup;
    private UUID token;
    private boolean closed;

    public SignedInDiscovery(LoginToken login, DiscoverySessionDataAccessInterface sessions, Runnable profileSetup) {
        this.account = new ProfileId(Objects.requireNonNull(login.getUserId(), "Sign in to open Explore"));
        this.sessions = Objects.requireNonNull(sessions);
        this.profileSetup = Objects.requireNonNull(profileSetup);
    }

    DiscoverySessionDataAccessInterface sessions() {
        return sessions;
    }

    /** Invoked on a worker. The account's token is reused across Explore navigation. */
    synchronized UUID token() {
        if (closed) {
            throw new IllegalStateException("Discovery session closed");
        }
        if (token == null) {
            token = sessions.startSession(account);
        }
        return token;
    }

    void requestSetup() {
        profileSetup.run();
    }

    /** Invoke on a worker when the owner signs out or ends the discovery session. */
    @Override
    public synchronized void close() {
        closed = true;
        if (token != null) {
            sessions.endSession(token);
            token = null;
        }
    }
}
