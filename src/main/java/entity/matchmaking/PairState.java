package entity.matchmaking;

/** Incoming likes are deliberately absent: they do not exclude a candidate. */
public final class PairState {
  private final boolean viewerBlockedCandidate;
  private final boolean candidateBlockedViewer;
  private final boolean viewerLikedCandidate;
  private final boolean matched;
  private final boolean viewerDislikedCandidate;
  private final boolean viewerReportedCandidate;
  private final boolean suppressedInCurrentSession;

  /** Creates a new PairState. */
  public PairState(
      boolean viewerBlockedCandidate,
      boolean candidateBlockedViewer,
      boolean viewerLikedCandidate,
      boolean matched,
      boolean viewerDislikedCandidate,
      boolean viewerReportedCandidate,
      boolean suppressedInCurrentSession) {
    this.viewerBlockedCandidate = viewerBlockedCandidate;
    this.candidateBlockedViewer = candidateBlockedViewer;
    this.viewerLikedCandidate = viewerLikedCandidate;
    this.matched = matched;
    this.viewerDislikedCandidate = viewerDislikedCandidate;
    this.viewerReportedCandidate = viewerReportedCandidate;
    this.suppressedInCurrentSession = suppressedInCurrentSession;
  }

  /**
   * Performs clear.
   *
   * @return the requested value
   */
  public static PairState clear() {
    return new PairState(false, false, false, false, false, false, false);
  }

  /**
   * Performs viewer blocked candidate.
   *
   * @return the requested value
   */
  public boolean viewerBlockedCandidate() {
    return viewerBlockedCandidate;
  }

  /**
   * Performs candidate blocked viewer.
   *
   * @return the requested value
   */
  public boolean candidateBlockedViewer() {
    return candidateBlockedViewer;
  }

  /**
   * Performs viewer liked candidate.
   *
   * @return the requested value
   */
  public boolean viewerLikedCandidate() {
    return viewerLikedCandidate;
  }

  /**
   * Performs matched.
   *
   * @return the requested value
   */
  public boolean matched() {
    return matched;
  }

  /**
   * Performs viewer disliked candidate.
   *
   * @return the requested value
   */
  public boolean viewerDislikedCandidate() {
    return viewerDislikedCandidate;
  }

  /**
   * Performs viewer reported candidate.
   *
   * @return the requested value
   */
  public boolean viewerReportedCandidate() {
    return viewerReportedCandidate;
  }

  /**
   * Performs suppressed in current session.
   *
   * @return the requested value
   */
  public boolean suppressedInCurrentSession() {
    return suppressedInCurrentSession;
  }

  /** Performs the excludes operation. */
  public boolean excludes() {
    return viewerBlockedCandidate
        || candidateBlockedViewer
        || viewerLikedCandidate
        || matched
        || viewerDislikedCandidate
        || viewerReportedCandidate
        || suppressedInCurrentSession;
  }
}
