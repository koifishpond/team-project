package data_access.discovery;

import entity.Preference;
import entity.matchmaking.DiscoveryProfile;
import entity.matchmaking.ProfileId;
import entity.matchmaking.ProfileFields;
import entity.matchmaking.ProfileValidationException;
import use_case.discovery.ProfileCommitResult;
import use_case.discovery.SessionReadResult;

import java.util.Objects;
import java.util.UUID;

/**
 * Connects existing user preferences to discovery profile creation.
 */
public final class PreferenceDiscoveryBridge {

    /** The discovery data access object. */
    private final InMemoryDiscoveryDataAccess discovery;

    /**
     * Creates a bridge for initializing discovery profiles.
     *
     * @param discoveryData the discovery data access object
     */
    public PreferenceDiscoveryBridge(
            final InMemoryDiscoveryDataAccess discoveryData) {
        this.discovery = Objects.requireNonNull(discoveryData);
    }

    /**
     * Initializes a discovery draft from existing user preferences.
     *
     * @param sessionToken the authenticated discovery session
     * @param preference the user's existing preferences
     * @return the result of initializing the discovery profile
     */
    public ProfileCommitResult initializeProfile(
            final UUID sessionToken, final Preference preference) {

        Objects.requireNonNull(sessionToken);
        Objects.requireNonNull(preference);

        synchronized (discovery) {
            SessionReadResult session = discovery.resolve(sessionToken);

            if (session.getStatus() == SessionReadResult.Status.UNAVAILABLE) {
                return ProfileCommitResult.failure(
                        ProfileCommitResult.Status.RETRYABLE_FAILURE);
            }

            if (session.getStatus()
                    == SessionReadResult.Status.SESSION_EXPIRED) {
                return ProfileCommitResult.failure(
                        ProfileCommitResult.Status.SESSION_EXPIRED);
            }

            ProfileId id = session.getViewer()
                    .orElseThrow().getViewerId();

            if (id.getValue() != preference.getUserId()) {
                return ProfileCommitResult.failure(
                        ProfileCommitResult.Status.PROFILE_UNAVAILABLE);
            }

            if (discovery.getOwnedProfile(sessionToken, id).isPresent()) {
                return ProfileCommitResult.failure(
                        ProfileCommitResult.Status.INVALID_TRANSITION);
            }

            ProfileFields.Input input =
                    PreferenceProfileMapper.map(preference);

            try {
                discovery.validateDraftFields(input);
            } catch (ProfileValidationException e) {
                return ProfileCommitResult.invalid(e.getErrors());
            }

            ProfileCommitResult created =
                    discovery.createDraft(sessionToken);

            if (created.getStatus() != ProfileCommitResult.Status.SUCCESS) {
                return created;
            }

            DiscoveryProfile profile =
                    created.getProfile().orElseThrow();

            return discovery.commit(
                    sessionToken,
                    id,
                    profile.getProfileRevision(),
                    InMemoryDiscoveryDataAccess.Operation.SAVE,
                    input
            );
        }
    }
}
