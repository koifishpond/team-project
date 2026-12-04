package data_access.discovery;

import entity.Preference;
import entity.matchmaking.DiscoveryProfile;
import entity.matchmaking.DiscoveryStatus;
import entity.matchmaking.ProfileId;
import org.junit.jupiter.api.Test;
import use_case.discovery.ProfileCommitResult;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PreferenceDiscoveryBridgeTest {

    private static final ProfileId ALEX =
            new ProfileId(100000001);

    private static final ProfileId MORGAN =
            new ProfileId(100000002);

    private Preference preference() {
        Preference preference = new Preference(ALEX.getValue());

        preference.firstName = "Alex";
        preference.lastName = "Smith";
        preference.dateOfBirth = LocalDate.of(2000, 5, 12);
        preference.gender = "Male";
        preference.attractedTo = Set.of("Female");

        return preference;
    }

    @Test
    void initializesDiscoveryProfileFromPreferences() {
        InMemoryDiscoveryDataAccess data =
                new InMemoryDiscoveryDataAccess(Clock.systemUTC());

        UUID token = data.startSession(ALEX);

        PreferenceDiscoveryBridge bridge =
                new PreferenceDiscoveryBridge(data);

        ProfileCommitResult result =
                bridge.initializeProfile(token, preference());

        assertEquals(ProfileCommitResult.Status.SUCCESS,
                result.getStatus());

        DiscoveryProfile profile =
                result.getProfile().orElseThrow();

        assertEquals(ALEX, profile.getProfileId());

        assertEquals(DiscoveryStatus.DRAFT,
                profile.getDiscoveryStatus());

        assertEquals("Alex Smith",
                profile.getFields().getDisplayName().orElseThrow());
    }

    @Test
    void cannotInitializeAnotherUsersProfile() {
        InMemoryDiscoveryDataAccess data =
                new InMemoryDiscoveryDataAccess(Clock.systemUTC());

        UUID token = data.startSession(MORGAN);

        PreferenceDiscoveryBridge bridge =
                new PreferenceDiscoveryBridge(data);

        ProfileCommitResult result =
                bridge.initializeProfile(token, preference());

        assertEquals(ProfileCommitResult.Status.PROFILE_UNAVAILABLE,
                result.getStatus());

        assertTrue(data.getOwnedProfile(token, MORGAN).isEmpty());
    }

    @Test
    void doesNotOverwriteExistingProfile() {
        InMemoryDiscoveryDataAccess data =
                new InMemoryDiscoveryDataAccess(Clock.systemUTC());

        UUID token = data.startSession(ALEX);

        PreferenceDiscoveryBridge bridge =
                new PreferenceDiscoveryBridge(data);

        assertEquals(ProfileCommitResult.Status.SUCCESS,
                bridge.initializeProfile(token, preference()).getStatus());

        Preference updated = preference();
        updated.firstName = "Changed";

        assertEquals(ProfileCommitResult.Status.INVALID_TRANSITION,
                bridge.initializeProfile(token, updated).getStatus());

        DiscoveryProfile existing =
                data.getOwnedProfile(token, ALEX).orElseThrow();

        assertEquals("Alex Smith",
                existing.getFields().getDisplayName().orElseThrow());
    }

    @Test
    void invalidPreferencesCanBeCorrectedAndResubmitted() {
        InMemoryDiscoveryDataAccess data =
                new InMemoryDiscoveryDataAccess(Clock.systemUTC());

        UUID token = data.startSession(ALEX);

        PreferenceDiscoveryBridge bridge =
                new PreferenceDiscoveryBridge(data);

        Preference invalid = preference();
        invalid.dateOfBirth = LocalDate.now().plusYears(1);

        ProfileCommitResult failed =
                bridge.initializeProfile(token, invalid);

        assertEquals(ProfileCommitResult.Status.VALIDATION_FAILED,
                failed.getStatus());

        assertTrue(data.getOwnedProfile(token, ALEX).isEmpty());

        invalid.dateOfBirth = LocalDate.of(2000, 5, 12);

        ProfileCommitResult corrected =
                bridge.initializeProfile(token, invalid);

        assertEquals(ProfileCommitResult.Status.SUCCESS,
                corrected.getStatus());

        assertTrue(data.getOwnedProfile(token, ALEX).isPresent());
    }

    @Test
    void initializedProfileCanBePublished() {
        InMemoryDiscoveryDataAccess data =
                new InMemoryDiscoveryDataAccess(Clock.systemUTC());

        UUID token = data.startSession(ALEX);

        PreferenceDiscoveryBridge bridge =
                new PreferenceDiscoveryBridge(data);

        ProfileCommitResult initialized =
                bridge.initializeProfile(token, preference());

        assertEquals(ProfileCommitResult.Status.SUCCESS,
                initialized.getStatus());

        DiscoveryProfile draft =
                initialized.getProfile().orElseThrow();

        ProfileCommitResult published = data.commit(
                token,
                ALEX,
                draft.getProfileRevision(),
                InMemoryDiscoveryDataAccess.Operation.PUBLISH,
                null
        );

        assertEquals(ProfileCommitResult.Status.SUCCESS,
                published.getStatus());

        assertEquals(DiscoveryStatus.ACTIVE,
                published.getProfile().orElseThrow()
                        .getDiscoveryStatus());
    }
}