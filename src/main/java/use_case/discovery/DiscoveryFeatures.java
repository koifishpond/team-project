package usecase.discovery;

import entity.matchmaking.CandidateAttributeVector;
import entity.matchmaking.Frequency;
import entity.matchmaking.InterestTag;
import entity.matchmaking.MatchingProfile;
import entity.matchmaking.PartnerPreferences;
import entity.matchmaking.RelationshipIntent;
import entity.matchmaking.ViewerPreferenceVector;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;

/** Version 1 feature schema. Keys are namespaced catalog codes, never user-entered text. */
public final class DiscoveryFeatures {
  public static final int VERSION = 1;
  private static final int MAX_AGE = 120;
  private static final int DISTANCE_STEP_KM = 5;
  private static final int MAX_DISTANCE_KM = 500;
  private static final String OLDER = "age:over120";
  private static final String FARTHER = "distance:over500";

  enum Group {
    INTEREST,
    AGE,
    DISTANCE,
    INTENT,
    SMOKING,
    DRINKING;

    /**
     * Performs the scored operation.
      *
     * @return the scored
     */
    boolean scored() {
      return this == INTEREST || this == AGE || this == DISTANCE;
    }
  }

  private static final Map<String, Integer> INDEX;
  private static final List<Group> GROUPS;

  static {
    Map<String, Group> schema = new LinkedHashMap<>();
    for (InterestTag tag : InterestTag.values()) {
      schema.put("interest:" + tag.name(), Group.INTEREST);
    }
    for (int age = 18; age <= MAX_AGE; age++) {
      schema.put("age:" + age, Group.AGE);
    }
    schema.put(OLDER, Group.AGE);
    for (int km = 0; km <= MAX_DISTANCE_KM; km += DISTANCE_STEP_KM) {
      schema.put("distance:" + km, Group.DISTANCE);
    }
    schema.put(FARTHER, Group.DISTANCE);
    for (RelationshipIntent intent : RelationshipIntent.values()) {
      schema.put("intent:" + intent.name(), Group.INTENT);
    }
    for (Frequency value : Frequency.values()) {
      schema.put("smoking:" + value.name(), Group.SMOKING);
    }
    for (Frequency value : Frequency.values()) {
      schema.put("drinking:" + value.name(), Group.DRINKING);
    }
    Map<String, Integer> indexes = new HashMap<>();
    for (String key : schema.keySet()) {
      indexes.put(key, indexes.size());
    }
    INDEX = Map.copyOf(indexes);
    GROUPS = List.copyOf(schema.values());
  }

  /**
   * Creates a new DiscoveryFeatures.
   */
  private DiscoveryFeatures() {}

  /**
   * Performs the dimension operation.
    *
   * @return the dimension
   */
  public static int dimension() {
    return GROUPS.size();
  }

  /** Performs the indexOf operation. */
  public static int indexOf(String feature) {
    Integer index = INDEX.get(feature);
    if (index == null) {
      throw new IllegalArgumentException("Unknown discovery feature: " + feature);
    }
    return index;
  }

  /**
   * Performs the recognizes operation.
    *
   * @param feature the feature
   * @return the recognizes
   */
  public static boolean recognizes(String feature) {
    return INDEX.containsKey(feature);
  }

  /**
   * Performs the group at operation.
    *
   * @param index the index
   * @return the group at
   */
  static Group groupAt(int index) {
    return GROUPS.get(index);
  }

  /**
   * Performs the learns operation.
    *
   * @param key the key
   * @return the learns
   */
  static boolean learns(String key) {
    return groupAt(indexOf(key)).scored();
  }

  /** Performs the requireCurrent operation. */
  public static void requireCurrent(int version, int dimension) {
    if (version != VERSION || dimension != dimension()) {
      throw new IllegalArgumentException("Unsupported discovery vector schema");
    }
  }

  /** Performs the candidate operation. */
  public static CandidateAttributeVector candidate(MatchingProfile profile, OptionalInt metres) {
    double[] values = new double[dimension()];
    BitSet known = new BitSet(dimension());
    profile
        .getInterestTags()
        .ifPresent(
            tags -> {
              for (InterestTag tag : InterestTag.values()) {
                int index = indexOf("interest:" + tag.name());
                known.set(index);
                values[index] = tags.contains(tag) ? 1 : -1;
              }
            });
    if (profile.getAgeYears().isPresent() && profile.getAgeYears().getAsInt() >= 18) {
      int age = profile.getAgeYears().getAsInt();
      setCategory(values, known, Group.AGE, age > MAX_AGE ? OLDER : "age:" + age);
    }
    if (metres.isPresent()) {
      int distance = metres.getAsInt();
      if (distance < 0) {
        throw new IllegalArgumentException("Negative distance");
      }
      setCategory(values, known, Group.DISTANCE, distanceKey(distance));
    }
    profile
        .getRelationshipIntent()
        .ifPresent(v -> setCategory(values, known, Group.INTENT, "intent:" + v.name()));
    profile
        .getSmoking()
        .ifPresent(v -> setCategory(values, known, Group.SMOKING, "smoking:" + v.name()));
    profile
        .getDrinking()
        .ifPresent(v -> setCategory(values, known, Group.DRINKING, "drinking:" + v.name()));
    return new CandidateAttributeVector(VERSION, values, known);
  }

  /**
   * Performs the age key operation.
    *
   * @param age the age
   * @return the age key
   */
  static String ageKey(int age) {
    return age > MAX_AGE ? OLDER : "age:" + age;
  }

  /**
   * Performs the distance key operation.
    *
   * @param distance the distance
   * @return the distance key
   */
  static String distanceKey(int distance) {
    long upperKm = DISTANCE_STEP_KM * ((distance + 4999L) / 5000);
    return upperKm > MAX_DISTANCE_KM ? FARTHER : "distance:" + upperKm;
  }

  /** Performs the publicKeys operation. */
  public static Set<String> publicKeys(
      int age, OptionalInt distance, Collection<InterestTag> interests) {
    Set<String> keys = new HashSet<>();
    keys.add(ageKey(age));
    if (distance.isPresent()) {
      keys.add(distanceKey(distance.getAsInt()));
    }
    for (InterestTag tag : interests) {
      keys.add("interest:" + tag.name());
    }
    return Set.copyOf(keys);
  }

  /** Performs the detailKeys operation. */
  public static Set<String> detailKeys(MatchingProfile profile, OptionalInt distance) {
    Set<String> keys =
        new HashSet<>(
            publicKeys(
                profile.getAgeYears().orElseThrow(),
                distance,
                profile.getInterestTags().orElse(Set.of())));
    profile.getRelationshipIntent().ifPresent(intent -> keys.add("intent:" + intent.name()));
    profile.getSmoking().ifPresent(value -> keys.add("smoking:" + value.name()));
    profile.getDrinking().ifPresent(value -> keys.add("drinking:" + value.name()));
    return Set.copyOf(keys);
  }

  /**
   * Sets the category.
    *
   * @param values the values
   * @param known the known
   * @param group the group
   * @param activeKey the active key
   */
  private static void setCategory(double[] values, BitSet known, Group group, String activeKey) {
    for (int i = 0; i < dimension(); i++) {
      if (groupAt(i) == group) {
        known.set(i);
      }
    }
    values[indexOf(activeKey)] = 1;
  }

  /**
   * Performs the preferences operation.
    *
   * @param stated the stated
   * @return the preferences
   */
  public static ViewerPreferenceVector preferences(PartnerPreferences stated) {
    return preferences(stated, Collections.emptyMap());
  }

  /** Performs the preferences operation. */
  public static ViewerPreferenceVector preferences(
      PartnerPreferences stated, Map<String, Double> learned) {
    double[] values = new double[dimension()];
    for (InterestTag tag : stated.getPreferredInterestTags()) {
      values[indexOf("interest:" + tag.name())] = 0.5;
    }
    stated
        .getAgePreference()
        .ifPresent(
            age -> {
              for (int years = 18; years <= MAX_AGE; years++) {
                int outside =
                    Math.max(0, Math.max(age.getMinYears() - years, years - age.getMaxYears()));
                values[indexOf("age:" + years)] = 0.5 * Math.max(0, 1 - outside / 10.0);
              }
              int outside = MAX_AGE + 1 - age.getMaxYears();
              values[indexOf(OLDER)] = 0.5 * Math.max(0, 1 - outside / 10.0);
            });
    stated
        .getDistancePreference()
        .ifPresent(
            distance -> {
              for (int km = 0; km <= MAX_DISTANCE_KM; km += DISTANCE_STEP_KM) {
                double representative = km == 0 ? 0 : km - DISTANCE_STEP_KM / 2.0;
                values[indexOf("distance:" + km)] =
                    0.5 * Math.max(0, 1 - representative / distance.getMaxKm());
              }
            });
    learned.forEach(
        (key, delta) -> {
          if (!Double.isFinite(delta)) {
            throw new IllegalArgumentException("Nonfinite learned affinity");
          }
          int index = indexOf(key);
          if (learns(key)) {
            values[index] = clamp(values[index] + clamp(delta));
          }
        });
    return new ViewerPreferenceVector(VERSION, values);
  }

  /**
   * Performs the clamp operation.
    *
   * @param value the value
   * @return the clamp
   */
  private static double clamp(double value) {
    return Math.max(-1, Math.min(1, value));
  }
}
