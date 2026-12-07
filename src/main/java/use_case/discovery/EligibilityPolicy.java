package usecase.discovery;

import entity.matchmaking.AgePreference;
import entity.matchmaking.AudienceMode;
import entity.matchmaking.DiscoveryStatus;
import entity.matchmaking.DistancePreference;
import entity.matchmaking.GeoDistance;
import entity.matchmaking.GeoDistance.Coordinates;
import entity.matchmaking.LocationArea;
import entity.matchmaking.MatchingProfile;
import entity.matchmaking.PairState;
import entity.matchmaking.PartnerPreferences;
import entity.matchmaking.PreferenceMode;
import java.util.EnumMap;
import java.util.Map;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;

/** Discovery-specific mutual hard rules. Scoring cannot bypass this policy. */
public final class EligibilityPolicy {
  private final CompletableFuture<Map<LocationArea, Coordinates>> coordinates;

  /**
   * Creates a new EligibilityPolicy.
   */
  public EligibilityPolicy() {
    this(Map::of);
  }

  /**
   * Creates a new EligibilityPolicy.
    *
   * @param geocoding the geocoding
   */
  public EligibilityPolicy(GeocodingDataAccessInterface geocoding) {
    this(CompletableFuture.completedFuture(geocoding.loadCoordinates()));
  }

  /** Only distance lookups wait for the application's background coordinate load. */
  public static EligibilityPolicy withPendingCoordinates(
      CompletableFuture<Map<LocationArea, Coordinates>> verifiedCoordinates) {
    return new EligibilityPolicy(verifiedCoordinates);
  }

  /**
   * Creates a new EligibilityPolicy.
    *
   * @param verifiedCoordinates the verified coordinates
   */
  private EligibilityPolicy(CompletableFuture<Map<LocationArea, Coordinates>> verifiedCoordinates) {
    coordinates = verifiedCoordinates.thenApply(EligibilityPolicy::withBundledCentres);
  }

  /**
   * Performs the with bundled centres operation.
    *
   * @param verified the verified
   * @return the with bundled centres
   */
  private static Map<LocationArea, Coordinates> withBundledCentres(
      Map<LocationArea, Coordinates> verified) {
    Map<LocationArea, Coordinates> areas = new EnumMap<>(LocationArea.class);
    for (LocationArea area : LocationArea.values()) {
      areas.put(area, new Coordinates(area.getLatitude(), area.getLongitude()));
    }
    areas.putAll(verified);
    return Map.copyOf(areas);
  }

  /**
   * Performs the available operation.
    *
   * @param profile the profile
   * @return the available
   */
  public boolean available(MatchingProfile profile) {
    return profile.getDiscoveryStatus() == DiscoveryStatus.ACTIVE && profile.isPublicationValid();
  }

  /** Performs the distance operation. */
  public OptionalInt distance(MatchingProfile a, MatchingProfile b) {
    if (a.getLocationArea().isEmpty() || b.getLocationArea().isEmpty()) {
      return OptionalInt.empty();
    }
    LocationArea first = a.getLocationArea().orElseThrow();
    LocationArea second = b.getLocationArea().orElseThrow();
    if (first == second) {
      return OptionalInt.of(0);
    }
    Map<LocationArea, Coordinates> snapshot = coordinates.join();
    return OptionalInt.of(GeoDistance.between(snapshot.get(first), snapshot.get(second)));
  }

  /**
   * Performs the eligible operation.
    *
   * @param viewer the viewer
   * @param candidate the candidate
   * @param pair the pair
   * @return the eligible
   */
  public boolean eligible(MatchingProfile viewer, MatchingProfile candidate, PairState pair) {
    return eligible(viewer, candidate, pair, distance(viewer, candidate));
  }

  /** Supplied metres make exact boundary cases independently testable. */
  public boolean eligible(
      MatchingProfile viewer, MatchingProfile candidate, PairState pair, OptionalInt metres) {
    if (metres.isPresent() && metres.getAsInt() < 0) {
      throw new IllegalArgumentException("Distance");
    }
    return !viewer.getProfileId().equals(candidate.getProfileId())
        && available(viewer)
        && available(candidate)
        && !pair.excludes()
        && accepts(viewer, candidate, metres)
        && accepts(candidate, viewer, metres);
  }

  /**
   * Performs the accepts operation.
    *
   * @param owner the owner
   * @param other the other
   * @param metres the metres
   * @return the accepts
   */
  private boolean accepts(MatchingProfile owner, MatchingProfile other, OptionalInt metres) {
    PartnerPreferences p = owner.getPreferences();
    if (p.getAudience() == AudienceMode.SELECTED
        && (!other.getGender().isPresent()
            || !p.getAcceptedGenders().contains(other.getGender().get()))) {
      return false;
    }
    if (p.getAgePreference().isPresent()) {
      AgePreference age = p.getAgePreference().get();
      if (age.getMode() == PreferenceMode.HARD
          && (!other.getAgeYears().isPresent()
              || other.getAgeYears().getAsInt() < age.getMinYears()
              || other.getAgeYears().getAsInt() > age.getMaxYears())) {
        return false;
      }
    }
    if (p.getDistancePreference().isPresent()) {
      DistancePreference distance = p.getDistancePreference().get();
      if (distance.getMode() == PreferenceMode.HARD
          && (!metres.isPresent() || metres.getAsInt() > distance.getMaxKm() * 1000)) {
        return false;
      }
    }
    return true;
  }
}
