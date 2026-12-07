package usecase.managematches.listmatches;

/** Represents ListMatchesInputData. */
public class ListMatchesInputData {
  private final int userId;

  public ListMatchesInputData(int userId) {
    this.userId = userId;
  }

  public int getUserId() {
    return userId;
  }
}
