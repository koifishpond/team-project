package interface_adapter.ManageMatches;

import interface_adapter.Profile.Login.LoginToken;
import use_case.ManageMatches.Block.BlockInputBoundary;
import use_case.ManageMatches.Block.BlockInputData;
import use_case.ManageMatches.ListMatches.ListMatchesInputBoundary;
import use_case.ManageMatches.ListMatches.ListMatchesInputData;
import use_case.ManageMatches.Unmatch.UnmatchInputBoundary;
import use_case.ManageMatches.Unmatch.UnmatchInputData;

/** Turns button clicks on the Matches screen into use case requests for the logged-in user. */
public class MatchesController {
    private static final int NOT_LOGGED_IN = 0;

    private final ListMatchesInputBoundary listMatches;
    private final UnmatchInputBoundary unmatch;
    private final BlockInputBoundary block;
    private final LoginToken loginToken;

    public MatchesController(ListMatchesInputBoundary listMatches, UnmatchInputBoundary unmatch,
                             BlockInputBoundary block, LoginToken loginToken) {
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