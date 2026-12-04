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

public final class PreferenceDiscoveryBridge {

    private final InMemoryDiscoveryDataAccess discovery;

    public PreferenceDiscoveryBridge(InMemoryDiscoveryDataAccess discovery) {
        this.discovery = Objects.requireNonNull(discovery);
    }

    public ProfileCommitResult initializeProfile(
            UUID sessionToken, Preference preference) {

        Objects.requireNonNull(sessionToken);
        Objects.requireNonNull(preference);

        synchronized (discovery) {
            SessionReadResult session = discovery.resolve(sessionToken);

            if (session.getStatus() == SessionReadResult.Status.UNAVAILABLE) {
                return ProfileCommitResult.failure(
                        ProfileCommitResult.Status.RETRYABLE_FAILURE);
            }

            if (session.getStatus() == SessionReadResult.Status.SESSION_EXPIRED) {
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