package usecase.managematches.unmatch;

/** Represents UnmatchInputData. */
public class UnmatchInputData {
  private final int userId;
  private final int otherUserId;

  /**
   * Creates a new UnmatchInputData.
    *
   * @param userId the user id
   * @param otherUserId the other user id
   */
  public UnmatchInputData(int userId, int otherUserId) {
    this.userId = userId;
    this.otherUserId = otherUserId;
  }

  /**
   * Returns the user id.
    *
   * @return the user id
   */
  public int getUserId() {
    return userId;
  }

  /**
   * Returns the other user id.
    *
   * @return the other user id
   */
  public int getOtherUserId() {
    return otherUserId;
  }
}
