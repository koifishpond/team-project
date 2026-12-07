package interfaceadapter.managematches;

import interfaceadapter.profile.login.LoginToken;
import usecase.managematches.block.BlockInputBoundary;
import usecase.managematches.block.BlockInputData;
import usecase.managematches.listmatches.ListMatchesInputBoundary;
import usecase.managematches.listmatches.ListMatchesInputData;
import usecase.managematches.unmatch.UnmatchInputBoundary;
import usecase.managematches.unmatch.UnmatchInputData;

/** Turns button clicks on the Matches screen into use case requests for the logged-in user. */
public class MatchesController {
  private static final int NOT_LOGGED_IN = 0;

  private final ListMatchesInputBoundary listMatches;
  private final UnmatchInputBoundary unmatch;
  private final BlockInputBoundary block;
  private final LoginToken loginToken;

  /** Creates a new MatchesController. */
  public MatchesController(
      ListMatchesInputBoundary listMatches,
      UnmatchInputBoundary unmatch,
      BlockInputBoundary block,
      LoginToken loginToken) {
    this.listMatches = listMatches;
    this.unmatch = unmatch;
    this.block = block;
    this.loginToken = loginToken;
  }

  public void loadMatches() {
    listMatches.execute(new ListMatchesInputData(currentUserId()));
  }

  public void unmatch(int otherUserId) {
    unmatch.execute(new UnmatchInputData(currentUserId(), otherUserId));
  }

  public void block(int otherUserId) {
    block.execute(new BlockInputData(currentUserId(), otherUserId));
  }

  private int currentUserId() {
    Integer userId = loginToken.getUserId();
    if (userId == null) {
      return NOT_LOGGED_IN;
    }
    return userId;
  }
}
