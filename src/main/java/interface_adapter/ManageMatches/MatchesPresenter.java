package interfaceadapter.managematches;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import usecase.managematches.block.BlockOutputBoundary;
import usecase.managematches.block.BlockOutputData;
import usecase.managematches.listmatches.ListMatchesOutputBoundary;
import usecase.managematches.listmatches.ListMatchesOutputData;
import usecase.managematches.listmatches.MatchSummary;
import usecase.managematches.unmatch.UnmatchOutputBoundary;
import usecase.managematches.unmatch.UnmatchOutputData;

/**
 * Turns the results of the three Manage Matches use cases into what the Matches screen shows. Each
 * interactor only sees its own output boundary.
 */
public class MatchesPresenter
    implements ListMatchesOutputBoundary, UnmatchOutputBoundary, BlockOutputBoundary {
  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("MMM d, yyyy").withZone(ZoneId.systemDefault());

  private final MatchesViewModel viewModel;

  /**
   * Creates a new MatchesPresenter.
    *
   * @param viewModel the view model
   */
  public MatchesPresenter(MatchesViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /**
   * Prepares the view for success view.
    *
   * @param outputData the output data
   */
  @Override
  public void prepareSuccessView(ListMatchesOutputData outputData) {
    List<MatchesViewModel.Row> rows = new ArrayList<>();
    for (MatchSummary summary : outputData.getMatches()) {
      rows.add(
          new MatchesViewModel.Row(
              summary.getOtherUserId(),
              summary.getDisplayName(),
              DATE_FORMAT.format(summary.getMatchedAt())));
    }
    String message = rows.isEmpty() ? "No matches yet." : "";
    viewModel.setState(rows, message, false);
  }

  /**
   * Prepares the view for success view.
    *
   * @param outputData the output data
   */
  @Override
  public void prepareSuccessView(UnmatchOutputData outputData) {
    removeRowAndShow(outputData.getUnmatchedUserId(), "unmatched");
  }

  /**
   * Prepares the view for success view.
    *
   * @param outputData the output data
   */
  @Override
  public void prepareSuccessView(BlockOutputData outputData) {
    removeRowAndShow(outputData.getBlockedUserId(), "blocked");
  }

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setState(viewModel.getState().getRows(), errorMessage, true);
  }

  /** Takes the user's row off the list and shows a message like "You unmatched bob." */
  private void removeRowAndShow(int userId, String action) {
    List<MatchesViewModel.Row> rows = new ArrayList<>(viewModel.getState().getRows());
    String name = "that user";
    for (int i = 0; i < rows.size(); i++) {
      if (rows.get(i).getUserId() == userId) {
        name = rows.get(i).getDisplayName();
        rows.remove(i);
        break;
      }
    }
    viewModel.setState(rows, "You " + action + " " + name + ".", false);
  }
}
