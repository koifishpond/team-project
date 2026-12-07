package usecase.managematches.block;

import entity.Match;
import usecase.managematches.MatchStorageException;

/** Represents BlockInteractor. */
public class BlockInteractor implements BlockInputBoundary {
  private final BlockDataAccessInterface dataAccess;
  private final BlockOutputBoundary presenter;

  /**
   * Creates a new BlockInteractor.
    *
   * @param dataAccess the data access
   * @param presenter the presenter
   */
  public BlockInteractor(BlockDataAccessInterface dataAccess, BlockOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  /**
   * Performs the execute operation.
    *
   * @param inputData the input data
   */
  @Override
  public void execute(BlockInputData inputData) {
    int userId = inputData.getUserId();
    int otherUserId = inputData.getOtherUserId();

    if (userId == otherUserId) {
      presenter.prepareFailView("You cannot block yourself.");
      return;
    }
    if (dataAccess.hasBlocked(userId, otherUserId)) {
      presenter.prepareFailView("You have already blocked this user.");
      return;
    }

    Match match = dataAccess.getActiveMatch(userId, otherUserId);
    try {
      dataAccess.saveBlock(userId, otherUserId, match);
    } catch (MatchStorageException exception) {
      presenter.prepareFailView("Couldn't save your change. Please try again.");
      return;
    }
    presenter.prepareSuccessView(new BlockOutputData(otherUserId));
  }
}
