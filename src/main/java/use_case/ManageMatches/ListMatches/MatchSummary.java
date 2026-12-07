package usecase.managematches.listmatches;

import java.time.Instant;

/** Represents MatchSummary. */
public class MatchSummary {
  private final int otherUserId;
  private final String displayName;
  private final Instant matchedAt;

  /** Creates a new MatchSummary. */
  public MatchSummary(int otherUserId, String displayName, Instant matchedAt) {
    this.otherUserId = otherUserId;
    this.displayName = displayName;
    this.matchedAt = matchedAt;
  }

  /**
   * Returns the other user id.
    *
   * @return the other user id
   */
  public int getOtherUserId() {
    return otherUserId;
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
   * Returns the matched at.
    *
   * @return the matched at
   */
  public Instant getMatchedAt() {
    return matchedAt;
  }
}
