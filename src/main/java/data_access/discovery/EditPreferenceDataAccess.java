package data_access.discovery;

import data_access.PreferenceDataAccessInterface;
import entity.Preference;
import entity.matchmaking.ProfileId;
import use_case.Profile.EditPreference.EditPreferenceDataAccessInterface;
import use_case.discovery.ProfileCommitResult;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Connects preference storage to discovery profile publication.
 */
public final class EditPreferenceDataAccess
        implements EditPreferenceDataAccessInterface {

    /** Storage for user preferences. */
    private final PreferenceDataAccessInterface preferences;

    /** Discovery profile and session storage. */
    private final InMemoryDiscoveryDataAccess discovery;

    /** Bridge between preferences and discovery profiles. */
    private final PreferenceDiscoveryBridge bridge;

    /** Supplier of the currently authenticated user's ID. */
    private final Supplier<Integer> currentUserId;

    /**
     * Creates the preference data access adapter.
     *
     * @param preferenceStore the preference storage gateway
     * @param discoveryStore the discovery data access object
     * @param userIdSupplier the authenticated user ID supplier
     */
    public EditPreferenceDataAccess(
            final PreferenceDataAccessInterface preferenceStore,
            final InMemoryDiscoveryDataAccess discoveryStore,
            final Supplier<Integer> userIdSupplier) {

        this.preferences = preferenceStore;
        this.discovery = discoveryStore;
        this.bridge = new PreferenceDiscoveryBridge(discoveryStore);
        this.currentUserId = userIdSupplier;
    }

    @Override
    public ProfileCommitResult saveAndPublish(
            final Preference preference) {

        Integer userId = currentUserId.get();

        if (userId == null) {
            return ProfileCommitResult.failure(
                    ProfileCommitResult.Status.SESSION_EXPIRED);
        }

        if (userId != preference.getUserId()) {
            return ProfileCommitResult.failure(
                    ProfileCommitResult.Status.PROFILE_UNAVAILABLE);
        }

        UUID token = discovery.startSession(new ProfileId(userId));

        try {
            ProfileCommitResult result =
                    bridge.saveAndPublish(token, preference);

            if (result.getStatus()
                    == ProfileCommitResult.Status.SUCCESS) {
                preferences.savePreference(preference);
            }

            return result;
        } finally {
            discovery.endSession(token);
        }
    }
}
