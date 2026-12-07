package usecase.managematches.unmatch;

/** Represents UnmatchOutputData. */
public class UnmatchOutputData {
  private final int unmatchedUserId;

  public UnmatchOutputData(int unmatchedUserId) {
    this.unmatchedUserId = unmatchedUserId;
  }

  /** The user who was removed from the matches list. */
  public int getUnmatchedUserId() {
    return unmatchedUserId;
  }
}
