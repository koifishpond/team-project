package dataaccess;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dataaccess.discovery.EditPreferenceDataAccess;
import dataaccess.discovery.InMemoryDiscoveryDataAccess;
import dataaccess.discovery.StoredPreferencePublisher;
import entity.Preference;
import entity.matchmaking.DiscoveryProfile;
import entity.matchmaking.LocationArea;
import entity.matchmaking.ProfileId;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.discovery.EligibilityPolicy;
import usecase.discovery.ProfileCommitResult;

final class PersistentPreferenceDataAccessTest {
  /**
   * Verifies saved preference reloads with all fields.
   *
   * @throws IOException if saved preference reloads with all fields fails
   */
  @TempDir Path temp;

  @Test
  void savedPreferenceReloadsWithAllFields() throws IOException {
    Path file = temp.resolve("preferences.json");
    PersistentPreferenceDataAccess before = new PersistentPreferenceDataAccess(file);
    Preference preference = new Preference(100000001);
    preference.firstName = "Alex";
    preference.gender = "Male";
    preference.attractedTo = Set.of("Female");
    preference.dateOfBirth = LocalDate.of(1998, 5, 4);
    preference.age = 28;
    preference.intent = "Long";
    preference.location = new float[] {-79.38f, 43.65f};
    preference.locationArea = "TORONTO";
    preference.interests = new String[] {"Books"};
    before.savePreference(preference);

    PersistentPreferenceDataAccess after = new PersistentPreferenceDataAccess(file);
    after.load();

    Preference loaded = after.getPreference(100000001);
    assertEquals("Alex", loaded.firstName);
    assertNull(loaded.lastName);
    assertEquals(Set.of("Female"), loaded.attractedTo);
    assertEquals(LocalDate.of(1998, 5, 4), loaded.dateOfBirth);
    assertEquals("Long", loaded.intent);
    assertArrayEquals(new float[] {-79.38f, 43.65f}, loaded.location);
    assertEquals("TORONTO", loaded.locationArea);
    assertArrayEquals(new String[] {"Books"}, loaded.interests);
    assertTrue(after.existsByUserId(100000001));
    assertFalse(after.existsByUserId(100000002));
  }
  /**
   * Verifies publishes saved city immediately and at startup while legacy city remains unknown.
   *
   * @throws IOException if publishes saved city immediately and at startup while legacy city remains unknown fails
   */

  @Test
  void publishesSavedCityImmediatelyAndAtStartupWhileLegacyCityRemainsUnknown() throws IOException {
    Path file = temp.resolve("preferences.json");
    Files.writeString(
        file,
        "{\"preferences\":[{\"userId\":100000002,\"firstName\":\"Morgan\","
            + "\"dateOfBirth\":\"1998-05-04\",\"gender\":\"Female\",\"attractedTo\":[\"Male\"],"
            + "\"location\":[-79.64,43.59]}]}");
    PersistentPreferenceDataAccess store = new PersistentPreferenceDataAccess(file);
    store.load();
    assertNull(store.getPreference(100000002).locationArea);

    Clock clock = Clock.systemUTC();
    InMemoryDiscoveryDataAccess discovery = new InMemoryDiscoveryDataAccess(clock);
    Preference alex = new Preference(100000001);
    alex.firstName = "Alex";
    alex.dateOfBirth = LocalDate.of(1998, 5, 4);
    alex.gender = "Male";
    alex.attractedTo = Set.of("Female");
    alex.locationArea = "TORONTO";
    ProfileCommitResult saved =
        new EditPreferenceDataAccess(store, discovery, alex::getUserId).saveAndPublish(alex);
    assertEquals(ProfileCommitResult.Status.SUCCESS, saved.getStatus());
    assertEquals(
        LocationArea.TORONTO,
        saved.getProfile().orElseThrow().getFields().getLocationArea().orElseThrow());

    PersistentPreferenceDataAccess reloaded = new PersistentPreferenceDataAccess(file);
    reloaded.load();
    InMemoryDiscoveryDataAccess restarted = new InMemoryDiscoveryDataAccess(clock);
    assertEquals(2, StoredPreferencePublisher.publishAll(restarted, reloaded.all()));
    DiscoveryProfile toronto = publishedProfile(restarted, 100000001);
    DiscoveryProfile legacy = publishedProfile(restarted, 100000002);
    assertEquals(LocationArea.TORONTO, toronto.getFields().getLocationArea().orElseThrow());
    assertTrue(legacy.getFields().getLocationArea().isEmpty());
    LocalDate date = LocalDate.now(clock);
    assertTrue(
        new EligibilityPolicy()
            .distance(toronto.matchingOn(date), legacy.matchingOn(date))
            .isEmpty());
  }
  /**
   * Handles published profile behavior.
   *
   * @return the published profile result
   */

  private static DiscoveryProfile publishedProfile(
      InMemoryDiscoveryDataAccess discovery, int userId) {
    ProfileId id = new ProfileId(userId);
    var token = discovery.startSession(id);
    try {
      return discovery.getOwnedProfile(token, id).orElseThrow();
    } finally {
      discovery.endSession(token);
    }
  }
}
