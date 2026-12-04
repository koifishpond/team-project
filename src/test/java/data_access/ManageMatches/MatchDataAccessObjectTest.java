package data_access.ManageMatches;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import data_access.Profile.ProfileDataAccessObject;
import data_access.Profile.ProfileDatabase;
import entity.Profile;

class MatchDataAccessObjectTest {
    private static final Instant NOV_1 = Instant.parse("2026-11-01T10:00:00Z");

    private int alice;
    private int bob;
    private int cara;
    private MatchDataAccessObject store;

    @BeforeEach
    void setUp() {
        ProfileDataAccessObject profiles = new ProfileDataAccessObject(new ProfileDatabase());
        Profile aliceProfile = new Profile("alice", "pw", "alice@example.com", "4165550001");
        Profile bobProfile = new Profile("bob", "pw", "bob@example.com", "4165550002");
        Profile caraProfile = new Profile("cara", "pw", "cara@example.com", "4165550003");
        profiles.saveProfile(aliceProfile);
        profiles.saveProfile(bobProfile);
        profiles.saveProfile(caraProfile);
        alice = aliceProfile.getUserId();
        bob = bobProfile.getUserId();
        cara = caraProfile.getUserId();
        store = new MatchDataAccessObject(profiles);
    }

    @Test
    void savedMatchIsFoundForBothUsers() {
        store.saveMatch(alice, bob, NOV_1);

        assertEquals(1, store.getMatchesFor(alice).size());
        assertEquals(1, store.getMatchesFor(bob).size());
        assertEquals(0, store.getMatchesFor(cara).size());
    }

    @Test
    void savingTheSamePairTwiceDoesNotDuplicate() {
        store.saveMatch(alice, bob, NOV_1);
        store.saveMatch(bob, alice, NOV_1);

        assertEquals(1, store.getMatchesFor(alice).size());
    }

    @Test
    void blocksOnlyGoOneWay() {
        store.addBlock(alice, bob);

        assertTrue(store.hasBlocked(alice, bob));
        assertFalse(store.hasBlocked(bob, alice));
    }

    @Test
    void displayNameComesFromTheProfile() {
        assertEquals("alice", store.getDisplayName(alice));
        assertNull(store.getDisplayName(999999999));
    }
    @Test
    void endedMatchIsNoLongerActive() {
        store.saveMatch(alice, bob, NOV_1);
        store.getActiveMatch(alice, bob).end();

        assertNull(store.getActiveMatch(alice, bob));
        assertEquals(1, store.getMatchesFor(alice).size());
    }
}