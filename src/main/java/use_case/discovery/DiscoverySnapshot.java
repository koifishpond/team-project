package usecase.discovery;

import entity.matchmaking.MatchingProfile;
import entity.matchmaking.ProfileId;
import entity.matchmaking.ViewerPreferenceVector;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Represents DiscoverySnapshot. */
public final class DiscoverySnapshot {
  private final long feedRevision;
  private final int schemaVersion;
  private final LocalDate effectiveDate;
  private final MatchingProfile viewer;
  private final ViewerPreferenceVector viewerPreferences;
  private final List<CandidateSnapshot> candidates;

  /** Creates a new DiscoverySnapshot. */
  public DiscoverySnapshot(
      long revision,
      int schemaVersion,
      LocalDate date,
      MatchingProfile viewer,
      List<CandidateSnapshot> candidates) {
    this(
        revision,
        schemaVersion,
        date,
        viewer,
        candidates,
        DiscoveryFeatures.preferences(viewer.getPreferences()));
  }

  /** Creates a new DiscoverySnapshot. */
  public DiscoverySnapshot(
      long revision,
      int schemaVersion,
      LocalDate date,
      MatchingProfile viewer,
      List<CandidateSnapshot> candidates,
      ViewerPreferenceVector preferences) {
    if (revision < 1 || schemaVersion != 1) {
      throw new IllegalArgumentException("Snapshot version");
    }
    feedRevision = revision;
    this.schemaVersion = schemaVersion;
    effectiveDate = Objects.requireNonNull(date);
    this.viewer = Objects.requireNonNull(viewer);
    DiscoveryFeatures.requireCurrent(preferences.version(), preferences.dimension());
    viewerPreferences = preferences;
    this.candidates = List.copyOf(candidates);
    Set<ProfileId> ids = new HashSet<>();
    for (CandidateSnapshot candidate : this.candidates) {
      if (!ids.add(candidate.getProfile().getProfileId())) {
        throw new IllegalArgumentException("Duplicate candidate");
      }
    }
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
   * Returns the schema version.
    *
   * @return the schema version
   */
  public int getSchemaVersion() {
    return schemaVersion;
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
   * Returns the viewer.
    *
   * @return the viewer
   */
  public MatchingProfile getViewer() {
    return viewer;
  }

  /**
   * Returns the viewer preferences.
    *
   * @return the viewer preferences
   */
  public ViewerPreferenceVector getViewerPreferences() {
    return viewerPreferences;
  }

  /**
   * Returns the candidates.
    *
   * @return the candidates
   */
  public List<CandidateSnapshot> getCandidates() {
    return candidates;
  }
}
