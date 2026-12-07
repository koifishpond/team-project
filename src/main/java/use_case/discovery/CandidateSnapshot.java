package usecase.discovery;

import entity.matchmaking.MatchingProfile;
import entity.matchmaking.PairState;
import entity.matchmaking.PublicProfileSummary;
import java.util.Objects;

/** Represents CandidateSnapshot. */
public final class CandidateSnapshot {
  private final MatchingProfile profile;
  private final PublicProfileSummary publicProfile;
  private final PairState pairState;

  /** Creates a new CandidateSnapshot. */
  public CandidateSnapshot(
      MatchingProfile profile, PublicProfileSummary publicProfile, PairState pairState) {
    this.profile = Objects.requireNonNull(profile);
    this.publicProfile = Objects.requireNonNull(publicProfile);
    this.pairState = Objects.requireNonNull(pairState);
    if (!profile.getProfileId().equals(publicProfile.getProfileId())
        || profile.getProfileRevision() != publicProfile.getProfileRevision()
        || profile.getAgeYears().orElse(-1) != publicProfile.getAgeYears()
        || !profile.getInterestTags().equals(publicProfile.getInterestTags())) {
      throw new IllegalArgumentException("Inconsistent projections");
    }
  }

  /**
   * Returns the profile.
    *
   * @return the profile
   */
  public MatchingProfile getProfile() {
    return profile;
  }

  /**
   * Returns the public profile.
    *
   * @return the public profile
   */
  public PublicProfileSummary getPublicProfile() {
    return publicProfile;
  }

  /**
   * Returns the pair state.
    *
   * @return the pair state
   */
  public PairState getPairState() {
    return pairState;
  }
}
