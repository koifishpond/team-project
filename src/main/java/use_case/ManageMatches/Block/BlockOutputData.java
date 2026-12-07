package usecase.managematches.block;

/** Represents BlockOutputData. */
public class BlockOutputData {
  private final int blockedUserId;

  /**
   * Creates a new BlockOutputData.
    *
   * @param blockedUserId the blocked user id
   */
  public BlockOutputData(int blockedUserId) {
    this.blockedUserId = blockedUserId;
  }

  /**
   * Returns the blocked user id.
    *
   * @return the blocked user id
   */
  public int getBlockedUserId() {
    return blockedUserId;
  }
}
