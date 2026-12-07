package usecase.managematches.listmatches;

/** Represents ListMatchesInputData. */
public class ListMatchesInputData {
  private final int userId;

  /**
   * Creates a new ListMatchesInputData.
    *
   * @param userId the user id
   */
  public ListMatchesInputData(int userId) {
    this.userId = userId;
  }

  /**
   * Returns the user id.
    *
   * @return the user id
   */
  public int getUserId() {
    return userId;
  }
}
