package usecase.managematches.block;

/** Represents BlockInputData. */
public class BlockInputData {
  private final int userId;
  private final int otherUserId;

  public BlockInputData(int userId, int otherUserId) {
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
