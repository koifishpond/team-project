package data_access.discovery;

import data_access.PreferenceDataAccessInterface;
import entity.Preference;
import entity.matchmaking.ProfileId;
import use_case.Profile.EditPreference.EditPreferenceDataAccessInterface;
import use_case.discovery.ProfileCommitResult;

import java.util.UUID;
import java.util.function.Supplier;

public class EditPreferenceDataAccess
        implements EditPreferenceDataAccessInterface {

    private final PreferenceDataAccessInterface preferences;
    private final InMemoryDiscoveryDataAccess discovery;
    private final PreferenceDiscoveryBridge bridge;
    private final Supplier<Integer> currentUserId;

    public EditPreferenceDataAccess(
            final PreferenceDataAccessInterface preferences,
            final InMemoryDiscoveryDataAccess discovery,
            final Supplier<Integer> currentUserId) {

        this.preferences = preferences;
        this.discovery = discovery;
        this.bridge = new PreferenceDiscoveryBridge(discovery);
        this.currentUserId = currentUserId;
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