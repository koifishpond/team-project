package entity.matchmaking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;

final class ProfileValueContractsTest {
  private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);
  /**
   * Verifies catalogs supply labels independent of stored codes.
   */

  @Test
  void catalogsSupplyLabelsIndependentOfStoredCodes() {
    assertEquals("Any", AudienceMode.ANY.getLabel());
    assertEquals("Non-binary", Gender.NON_BINARY.getLabel());
    assertEquals("Paused", DiscoveryStatus.PAUSED.getLabel());
    assertEquals("Hard", PreferenceMode.HARD.getLabel());
    assertEquals("Long-term", RelationshipIntent.LONG_TERM.getLabel());
    assertEquals("Sometimes", Frequency.SOMETIMES.getLabel());
  }
  /**
   * Verifies equal saved preference ranges can be used as set keys.
   */

  @Test
  void equalSavedPreferenceRangesCanBeUsedAsSetKeys() {
    assertEquals(
        1,
        Set.copyOf(
                List.of(
                    new AgePreference(25, 35, PreferenceMode.HARD),
                    new AgePreference(25, 35, PreferenceMode.HARD)))
            .size());
    assertEquals(
        1,
        Set.copyOf(
                List.of(
                    new DistancePreference(25, PreferenceMode.SOFT),
                    new DistancePreference(25, PreferenceMode.SOFT)))
            .size());
    ProfileId id = new ProfileId(100000001);
    assertEquals("100000001", id.toString());
    assertEquals(id, new ProfileId(id.getValue()));
  }
  /**
   * Verifies invalid age range and unavailable matching projection fail closed.
   */

  @Test
  void invalidAgeRangeAndUnavailableMatchingProjectionFailClosed() {
    ProfileFields.Input input = new ProfileFields.Input();
    input.minYears = 30;
    input.maxYears = 29;
    input.ageMode = "HARD";
    ProfileValidationException invalid =
        assertThrows(ProfileValidationException.class, () -> ProfileFields.from(input, TODAY));
    assertEquals(FieldError.OUT_OF_RANGE, invalid.getErrors().get("agePreference.maxYears"));

    input.maxYears = 40;
    input.audience = "ANY";
    input.dateOfBirth = TODAY.minusYears(18);
    ProfileFields saved = ProfileFields.from(input, TODAY);
    assertEquals(Optional.of(TODAY.minusYears(18)), saved.getDateOfBirth());
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new MatchingProfile(
                new ProfileId(100000001),
                1,
                DiscoveryStatus.ACTIVE,
                true,
                OptionalInt.of(17),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                saved.getPreferences()));
  }
  /**
   * Verifies draft omits unknown age and validation collects independent preference errors.
   */

  @Test
  void draftOmitsUnknownAgeAndValidationCollectsIndependentPreferenceErrors() {
    ProfileFields draft = ProfileFields.from(new ProfileFields.Input(), TODAY);
    assertEquals(OptionalInt.empty(), draft.ageOn(TODAY));
    assertFalse(draft.equals("draft"));
    assertFalse(draft.getPreferences().equals(null));

    ProfileFields.Input input = new ProfileFields.Input();
    input.audience = "ANY";
    input.acceptedGenders = List.of("WOMAN");
    input.maxYears = 40;
    input.maxKm = 501;
    ProfileValidationException invalid =
        assertThrows(ProfileValidationException.class, () -> ProfileFields.from(input, TODAY));
    assertEquals(FieldError.INVALID_VALUE, invalid.getErrors().get("audience.acceptedGenders"));
    assertEquals(FieldError.REQUIRED, invalid.getErrors().get("agePreference.minYears"));
    assertEquals(FieldError.REQUIRED, invalid.getErrors().get("agePreference.mode"));
    assertEquals(FieldError.OUT_OF_RANGE, invalid.getErrors().get("distancePreference.maxKm"));
    assertEquals(FieldError.REQUIRED, invalid.getErrors().get("distancePreference.mode"));
  }
}
