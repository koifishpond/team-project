package use_case.discovery;

import entity.matchmaking.*;
import java.util.EnumMap;
import java.util.Map;
import java.util.OptionalInt;
import entity.matchmaking.GeoDistance.Coordinates;

/** Discovery-specific mutual hard rules. Scoring cannot bypass this policy. */
public final class EligibilityPolicy {
    private final Map<LocationArea, Coordinates> coordinates;

    public EligibilityPolicy() {
        this(Map::of);
    }

    public EligibilityPolicy(GeocodingDataAccessInterface geocoding) {
        Map<LocationArea, Coordinates> areas = new EnumMap<>(LocationArea.class);
        for (LocationArea area : LocationArea.values()) {
            areas.put(area, new Coordinates(area.getLatitude(), area.getLongitude()));
        }
        areas.putAll(geocoding.loadCoordinates());
        coordinates = Map.copyOf(areas);
    }

    public boolean available(MatchingProfile profile) {
        return profile.getDiscoveryStatus() == DiscoveryStatus.ACTIVE && profile.isPublicationValid();
    }
    public OptionalInt distance(MatchingProfile a, MatchingProfile b) {
        if (a.getLocationArea().isEmpty() || b.getLocationArea().isEmpty()) {
            return OptionalInt.empty();
        }
        LocationArea first = a.getLocationArea().orElseThrow();
        LocationArea second = b.getLocationArea().orElseThrow();
        return OptionalInt.of(first == second ? 0 : GeoDistance.between(coordinates.get(first), coordinates.get(second)));
    }
    public boolean eligible(MatchingProfile viewer, MatchingProfile candidate, PairState pair) {
        return eligible(viewer, candidate, pair, distance(viewer, candidate));
    }
    /** Supplied metres make exact boundary cases independently testable. */
    public boolean eligible(MatchingProfile viewer, MatchingProfile candidate, PairState pair, OptionalInt metres) {
        if (metres.isPresent() && metres.getAsInt() < 0) throw new IllegalArgumentException("Distance");
        return !viewer.getProfileId().equals(candidate.getProfileId()) && available(viewer) && available(candidate)
                && !pair.excludes() && accepts(viewer, candidate, metres) && accepts(candidate, viewer, metres);
    }
    private boolean accepts(MatchingProfile owner, MatchingProfile other, OptionalInt metres) {
        PartnerPreferences p = owner.getPreferences();
        if (p.getAudience() == AudienceMode.SELECTED
                && (!other.getGender().isPresent() || !p.getAcceptedGenders().contains(other.getGender().get()))) return false;
        if (p.getAgePreference().isPresent()) {
            AgePreference age = p.getAgePreference().get();
            if (age.getMode() == PreferenceMode.HARD && (!other.getAgeYears().isPresent()
                    || other.getAgeYears().getAsInt() < age.getMinYears() || other.getAgeYears().getAsInt() > age.getMaxYears())) return false;
        }
        if (p.getDistancePreference().isPresent()) {
            DistancePreference distance = p.getDistancePreference().get();
            if (distance.getMode() == PreferenceMode.HARD
                    && (!metres.isPresent() || metres.getAsInt() > distance.getMaxKm() * 1000)) return false;
        }
        return true;
    }
}
