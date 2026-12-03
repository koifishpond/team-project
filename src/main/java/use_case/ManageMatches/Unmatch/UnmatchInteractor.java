package use_case.ManageMatches.Unmatch;

import entity.Match;

public class UnmatchInteractor implements UnmatchInputBoundary {
    private final UnmatchDataAccessInterface dataAccess;
    private final UnmatchOutputBoundary presenter;

    public UnmatchInteractor(UnmatchDataAccessInterface dataAccess,
                             UnmatchOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(UnmatchInputData inputData) {
        int userId = inputData.getUserId();
        int otherUserId = inputData.getOtherUserId();

        Match match = dataAccess.getActiveMatch(userId, otherUserId);
        if (match == null) {
            presenter.prepareFailView("This match has already ended.");
            return;
        }

        match.end();
        dataAccess.updateMatch(match);
        presenter.prepareSuccessView(new UnmatchOutputData(otherUserId));
    }
}
