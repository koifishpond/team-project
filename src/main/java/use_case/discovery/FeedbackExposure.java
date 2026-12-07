package usecase.discovery;

import entity.matchmaking.CandidateAttributeVector;
import entity.matchmaking.ProfileId;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/**
 * Immutable, revision-bound preview offer. A render acknowledgement freezes a subset of its keys.
 */
public final class FeedbackExposure {
  private final UUID id;
  private final ProfileId candidate;
  private final long viewerRevision;
  private final long candidateRevision;
  private final LocalDate date;
  private final Set<String> previewKeys;

  /** Creates a new FeedbackExposure. */
  public FeedbackExposure(
      UUID id,
      ProfileId candidate,
      long viewerRevision,
      long candidateRevision,
      LocalDate date,
      Set<String> previewKeys) {
    this.id = Objects.requireNonNull(id);
    this.candidate = Objects.requireNonNull(candidate);
    if (viewerRevision < 1 || candidateRevision < 1) {
      throw new IllegalArgumentException("Invalid revision");
    }
    this.viewerRevision = viewerRevision;
    this.candidateRevision = candidateRevision;
    this.date = Objects.requireNonNull(date);
    this.previewKeys = Set.copyOf(previewKeys);
  }

  /**
   * Performs the id operation.
    *
   * @return the id
   */
  public UUID id() {
    return id;
  }

  /**
   * Performs the candidate operation.
    *
   * @return the candidate
   */
  public ProfileId candidate() {
    return candidate;
  }

  /**
   * Performs the viewer revision operation.
    *
   * @return the viewer revision
   */
  public long viewerRevision() {
    return viewerRevision;
  }

  /**
   * Performs the candidate revision operation.
    *
   * @return the candidate revision
   */
  public long candidateRevision() {
    return candidateRevision;
  }

  /**
   * Performs the date operation.
    *
   * @return the date
   */
  public LocalDate date() {
    return date;
  }

  /**
   * Performs the preview keys operation.
    *
   * @return the preview keys
   */
  public Set<String> previewKeys() {
    return previewKeys;
  }

  /** Performs the presentKeys operation. */
  public static Set<String> presentKeys(CandidateAttributeVector attributes, Set<String> offered) {
    DiscoveryFeatures.requireCurrent(attributes.version(), attributes.dimension());
    Set<String> known = new TreeSet<>();
    for (String key : offered) {
      int index = DiscoveryFeatures.indexOf(key);
      if (attributes.isKnown(index) && attributes.valueAt(index) > 0) {
        known.add(key);
      }
    }
    return Collections.unmodifiableSet(known);
  }
}
