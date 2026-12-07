package usecase.managematches.unmatch;

/** Represents UnmatchInputData. */
public class UnmatchInputData {
  private final int userId;
  private final int otherUserId;

  public UnmatchInputData(int userId, int otherUserId) {
    this.userId = userId;
    this.otherUserId = otherUserId;
  }

  public int getUserId() {
    return userId;
  }

  public int getOtherUserId() {
    return otherUserId;
  }
}
