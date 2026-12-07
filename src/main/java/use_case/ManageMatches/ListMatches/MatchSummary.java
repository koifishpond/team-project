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

  public int getOtherUserId() {
    return otherUserId;
  }

  public String getDisplayName() {
    return displayName;
  }

  public Instant getMatchedAt() {
    return matchedAt;
  }
}
