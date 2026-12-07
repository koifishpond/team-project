package entity.matchmaking;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/** Matching projection only; it cannot expose the raw birth date or account credentials. */
public final class MatchingProfile {
  private final ProfileId profileId;
  private final long profileRevision;
  private final DiscoveryStatus discoveryStatus;
  private final boolean publicationValid;
  private final OptionalInt ageYears;
  private final Optional<Gender> gender;
  private final Optional<LocationArea> locationArea;
  private final Optional<Set<InterestTag>> interestTags;
  private final Optional<RelationshipIntent> relationshipIntent;
  private final Optional<Frequency> smoking;
  private final Optional<Frequency> drinking;
  private final PartnerPreferences preferences;

  /** Creates a new MatchingProfile. */
  public MatchingProfile(
      ProfileId id,
      long revision,
      DiscoveryStatus status,
      boolean valid,
      OptionalInt age,
      Optional<Gender> gender,
      Optional<LocationArea> location,
      Optional<Set<InterestTag>> interests,
      Optional<RelationshipIntent> intent,
      Optional<Frequency> smoking,
      Optional<Frequency> drinking,
      PartnerPreferences preferences) {
    profileId = Objects.requireNonNull(id);
    if (revision < 1 || (age.isPresent() && age.getAsInt() < 0)) {
      throw new IllegalArgumentException("Revision or age");
    }
    profileRevision = revision;
    discoveryStatus = Objects.requireNonNull(status);
    publicationValid = valid;
    ageYears = Objects.requireNonNull(age);
    this.gender = Objects.requireNonNull(gender);
    locationArea = Objects.requireNonNull(location);
    interestTags = Objects.requireNonNull(interests).map(Set::copyOf);
    if (interestTags.isPresent() && interestTags.get().size() > 10) {
      throw new IllegalArgumentException("Interests");
    }
    relationshipIntent = Objects.requireNonNull(intent);
    this.smoking = Objects.requireNonNull(smoking);
    this.drinking = Objects.requireNonNull(drinking);
    this.preferences = Objects.requireNonNull(preferences);
    if (valid
        && (!age.isPresent()
            || age.getAsInt() < 18
            || preferences.getAudience() == AudienceMode.UNSET)) {
      throw new IllegalArgumentException("Publication projection");
    }
  }

  /**
   * Returns the profile id.
   *
   * @return the requested value
   */
  public ProfileId getProfileId() {
    return profileId;
  }

  /**
   * Returns the profile revision.
   *
   * @return the requested value
   */
  public long getProfileRevision() {
    return profileRevision;
  }

  /**
   * Returns the discovery status.
   *
   * @return the requested value
   */
  public DiscoveryStatus getDiscoveryStatus() {
    return discoveryStatus;
  }

  /**
   * Returns the publication valid.
   *
   * @return the requested value
   */
  public boolean isPublicationValid() {
    return publicationValid;
  }

  /**
   * Returns the age years.
   *
   * @return the requested value
   */
  public OptionalInt getAgeYears() {
    return ageYears;
  }

  /**
   * Returns the gender.
   *
   * @return the requested value
   */
  public Optional<Gender> getGender() {
    return gender;
  }

  /**
   * Returns the location area.
   *
   * @return the requested value
   */
  public Optional<LocationArea> getLocationArea() {
    return locationArea;
  }

  /**
   * Returns the interest tags.
   *
   * @return the requested value
   */
  public Optional<Set<InterestTag>> getInterestTags() {
    return interestTags;
  }

  /**
   * Returns the relationship intent.
   *
   * @return the requested value
   */
  public Optional<RelationshipIntent> getRelationshipIntent() {
    return relationshipIntent;
  }

  /**
   * Returns the smoking.
   *
   * @return the requested value
   */
  public Optional<Frequency> getSmoking() {
    return smoking;
  }

  /**
   * Returns the drinking.
   *
   * @return the requested value
   */
  public Optional<Frequency> getDrinking() {
    return drinking;
  }

  /**
   * Returns the preferences.
   *
   * @return the requested value
   */
  public PartnerPreferences getPreferences() {
    return preferences;
  }
}
