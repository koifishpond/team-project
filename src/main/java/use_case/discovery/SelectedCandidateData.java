package usecase.discovery;

import entity.matchmaking.InterestTag;
import entity.matchmaking.ProfileId;
import entity.matchmaking.PublicProfileSummary;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Public-only output: exact metres are for Presenter formatting, never the View Model. */
public final class SelectedCandidateData {
  private final ProfileId profileId;
  private final long profileRevision;
  private final long feedRevision;
  private final LocalDate effectiveDate;
  private final String displayName;
  private final int ageYears;
  private final Optional<UUID> primaryPhotoId;
  private final OptionalInt distanceMetres;
  private final Optional<String> bioExcerpt;
  private final List<InterestTag> previewInterestTags;

  /** Creates a new SelectedCandidateData. */
  public SelectedCandidateData(
      PublicProfileSummary source, long feedRevision, LocalDate date, OptionalInt metres) {
    if (feedRevision < 1 || (metres.isPresent() && metres.getAsInt() < 0)) {
      throw new IllegalArgumentException("Revision or distance");
    }
    profileId = source.getProfileId();
    profileRevision = source.getProfileRevision();
    this.feedRevision = feedRevision;
    effectiveDate = Objects.requireNonNull(date);
    displayName = source.getDisplayName();
    ageYears = source.getAgeYears();
    primaryPhotoId = source.getPrimaryPhotoId();
    distanceMetres = Objects.requireNonNull(metres);
    bioExcerpt = source.getBio().map(SelectedCandidateData::excerpt);
    previewInterestTags =
        List.copyOf(
            source.getInterestTags().orElse(Set.of()).stream()
                .sorted()
                .limit(3)
                .collect(Collectors.toList()));
  }

  /**
   * Performs the excerpt operation.
    *
   * @param bio the bio
   * @return the excerpt
   */
  private static String excerpt(String bio) {
    String flat = bio.replaceAll("(?U)\\s+", " ").strip();
    return flat.codePointCount(0, flat.length()) <= 120
        ? flat
        : flat.substring(0, flat.offsetByCodePoints(0, 119)) + "…";
  }

  /**
   * Returns the profile id.
    *
   * @return the profile id
   */
  public ProfileId getProfileId() {
    return profileId;
  }

  /**
   * Returns the profile revision.
    *
   * @return the profile revision
   */
  public long getProfileRevision() {
    return profileRevision;
  }

  /**
   * Returns the feed revision.
    *
   * @return the feed revision
   */
  public long getFeedRevision() {
    return feedRevision;
  }

  /**
   * Returns the effective date.
    *
   * @return the effective date
   */
  public LocalDate getEffectiveDate() {
    return effectiveDate;
  }

  /**
   * Returns the display name.
    *
   * @return the display name
   */
  public String getDisplayName() {
    return displayName;
  }

  /**
   * Returns the age years.
    *
   * @return the age years
   */
  public int getAgeYears() {
    return ageYears;
  }

  /**
   * Returns the primary photo id.
    *
   * @return the primary photo id
   */
  public Optional<UUID> getPrimaryPhotoId() {
    return primaryPhotoId;
  }

  /**
   * Returns the distance metres.
    *
   * @return the distance metres
   */
  public OptionalInt getDistanceMetres() {
    return distanceMetres;
  }

  /**
   * Returns the bio excerpt.
    *
   * @return the bio excerpt
   */
  public Optional<String> getBioExcerpt() {
    return bioExcerpt;
  }

  /**
   * Returns the preview interest tags.
    *
   * @return the preview interest tags
   */
  public List<InterestTag> getPreviewInterestTags() {
    return previewInterestTags;
  }

  /**
   * Returns the exposure keys.
    *
   * @return the exposure keys
   */
  public Set<String> getExposureKeys() {
    return DiscoveryFeatures.publicKeys(ageYears, distanceMetres, previewInterestTags);
  }
}
