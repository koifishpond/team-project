package usecase.discovery;

/** Immutable observational counters, separate from the current learned vector. */
public final class EngagementMetrics {
  private final long impressions;
  private final long firstOpens;
  private final long activeMillis;
  private final long likes;
  private final long deliberateDislikes;
  private final long confirmations;
  private final long matureImpressions;
  private final long matureMatches;
  private final long observedSessions;

  /**
   * Creates a new EngagementMetrics.
    *
   * @param impressions the impressions
   * @param firstOpens the first opens
   * @param activeMillis the active millis
   * @param likes the likes
   * @param deliberateDislikes the deliberate dislikes
   * @param confirmations the confirmations
   * @param matureImpressions the mature impressions
   * @param matureMatches the mature matches
   * @param observedSessions the observed sessions
   */
  EngagementMetrics(
      long impressions,
      long firstOpens,
      long activeMillis,
      long likes,
      long deliberateDislikes,
      long confirmations,
      long matureImpressions,
      long matureMatches,
      long observedSessions) {
    this.impressions = impressions;
    this.firstOpens = firstOpens;
    this.activeMillis = activeMillis;
    this.likes = likes;
    this.deliberateDislikes = deliberateDislikes;
    this.confirmations = confirmations;
    this.matureImpressions = matureImpressions;
    this.matureMatches = matureMatches;
    this.observedSessions = observedSessions;
  }

  /**
   * Performs the impressions operation.
    *
   * @return the impressions
   */
  public long impressions() {
    return impressions;
  }

  /**
   * Performs the first opens operation.
    *
   * @return the first opens
   */
  public long firstOpens() {
    return firstOpens;
  }

  /**
   * Performs the active millis operation.
    *
   * @return the active millis
   */
  public long activeMillis() {
    return activeMillis;
  }

  /**
   * Performs the likes operation.
    *
   * @return the likes
   */
  public long likes() {
    return likes;
  }

  /**
   * Performs the deliberate dislikes operation.
    *
   * @return the deliberate dislikes
   */
  public long deliberateDislikes() {
    return deliberateDislikes;
  }

  /**
   * Performs the confirmations operation.
    *
   * @return the confirmations
   */
  public long confirmations() {
    return confirmations;
  }

  /**
   * Performs the mature impressions operation.
    *
   * @return the mature impressions
   */
  public long matureImpressions() {
    return matureImpressions;
  }

  /**
   * Performs the mature matches operation.
    *
   * @return the mature matches
   */
  public long matureMatches() {
    return matureMatches;
  }

  /**
   * Performs the observed sessions operation.
    *
   * @return the observed sessions
   */
  public long observedSessions() {
    return observedSessions;
  }

  /**
   * Performs the return sessions operation.
    *
   * @return the return sessions
   */
  public long returnSessions() {
    return Math.max(0, observedSessions - 1);
  }

  /**
   * Opens rate.
    *
   * @return the open rate
   */
  public double openRate() {
    return rate(firstOpens, impressions);
  }

  /**
   * Performs the mature match rate operation.
    *
   * @return the mature match rate
   */
  public double matureMatchRate() {
    return rate(matureMatches, matureImpressions);
  }

  /**
   * Performs the rate operation.
    *
   * @param count the count
   * @param total the total
   * @return the rate
   */
  private static double rate(long count, long total) {
    return total == 0 ? 0 : count / (double) total;
  }
}
