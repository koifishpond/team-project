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

  public long getFeedRevision() {
    return feedRevision;
  }

  public int getSchemaVersion() {
    return schemaVersion;
  }

  public LocalDate getEffectiveDate() {
    return effectiveDate;
  }

  public MatchingProfile getViewer() {
    return viewer;
  }

  public ViewerPreferenceVector getViewerPreferences() {
    return viewerPreferences;
  }

  public List<CandidateSnapshot> getCandidates() {
    return candidates;
  }
}
