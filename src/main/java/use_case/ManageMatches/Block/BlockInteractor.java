package use_case.ManageMatches.Block;

import entity.Match;

public class BlockInteractor implements BlockInputBoundary {
    private final BlockDataAccessInterface dataAccess;
    private final BlockOutputBoundary presenter;

    public BlockInteractor(BlockDataAccessInterface dataAccess, BlockOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(BlockInputData inputData) {
        int userId = inputData.getUserId();
        int otherUserId = inputData.getOtherUserId();

        if (userId == otherUserId) {
            presenter.prepareFailView("You cannot block yourself.");
            return;
        }
        if(dataAccess.hasBlocked(userId, otherUserId)) {
            presenter.prepareFailView("You have already blocked this user.");
            return;
        }
        dataAccess.addBlock(userId,otherUserId);

        Match match = dataAccess.getActiveMatch(userId, otherUserId);
        if (match != null) {
            match.end();
            dataAccess.updateMatch(match);
        }

        presenter.prepareSuccessView(new BlockOutputData(otherUserId));
    }
}
