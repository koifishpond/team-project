package entity.matchmaking;

import java.time.LocalDate;
import java.util.Objects;

/** Stored profile. Its ID is also the owning account's ID in v1. */
public final class DiscoveryProfile {
  private final ProfileId profileId;
  private final long profileRevision;
  private final DiscoveryStatus discoveryStatus;
  private final ProfileFields fields;

  /** Creates a new DiscoveryProfile. */
  public DiscoveryProfile(
      ProfileId id, long revision, DiscoveryStatus status, ProfileFields fields) {
    profileId = Objects.requireNonNull(id);
    if (revision < 1) {
      throw new IllegalArgumentException("Revision");
    }
    profileRevision = revision;
    discoveryStatus = Objects.requireNonNull(status);
    this.fields = Objects.requireNonNull(fields);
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
   * Returns the fields.
   *
   * @return the requested value
   */
  public ProfileFields getFields() {
    return fields;
  }

  /** Performs the matchingOn operation. */
  public MatchingProfile matchingOn(LocalDate date) {
    return new MatchingProfile(
        profileId,
        profileRevision,
        discoveryStatus,
        fields.publicationErrors(date).isEmpty(),
        fields.ageOn(date),
        fields.getGender(),
        fields.getLocationArea(),
        fields.getInterestTags(),
        fields.getRelationshipIntent(),
        fields.getSmoking(),
        fields.getDrinking(),
        fields.getPreferences());
  }

  /** Performs the publicOn operation. */
  public PublicProfileSummary publicOn(LocalDate date) {
    return new PublicProfileSummary(
        profileId,
        profileRevision,
        fields.getDisplayName().orElseThrow(),
        fields.ageOn(date).orElseThrow(),
        fields.getPhotoIds().stream().findFirst(),
        fields.getBio(),
        fields.getInterestTags());
  }
}
