package usecase.managematches.unmatch;

import entity.Match;
import usecase.managematches.MatchStorageException;

/** Represents UnmatchInteractor. */
public class UnmatchInteractor implements UnmatchInputBoundary {
  private final UnmatchDataAccessInterface dataAccess;
  private final UnmatchOutputBoundary presenter;

  /**
   * Creates a new UnmatchInteractor.
    *
   * @param dataAccess the data access
   * @param presenter the presenter
   */
  public UnmatchInteractor(UnmatchDataAccessInterface dataAccess, UnmatchOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  /**
   * Performs the execute operation.
    *
   * @param inputData the input data
   */
  @Override
  public void execute(UnmatchInputData inputData) {
    int userId = inputData.getUserId();
    int otherUserId = inputData.getOtherUserId();

    Match match = dataAccess.getActiveMatch(userId, otherUserId);
    if (match == null) {
      presenter.prepareFailView("This match has already ended.");
      return;
    }
    try {
      dataAccess.endMatch(match);
    } catch (MatchStorageException exception) {
      presenter.prepareFailView("Couldn't save your change. Please try again.");
      return;
    }
    presenter.prepareSuccessView(new UnmatchOutputData(otherUserId));
  }
}
