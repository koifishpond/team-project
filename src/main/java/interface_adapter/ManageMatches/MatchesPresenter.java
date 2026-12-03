package interface_adapter.ManageMatches;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import use_case.ManageMatches.Block.BlockOutputBoundary;
import use_case.ManageMatches.Block.BlockOutputData;
import use_case.ManageMatches.ListMatches.ListMatchesOutputBoundary;
import use_case.ManageMatches.ListMatches.ListMatchesOutputData;
import use_case.ManageMatches.ListMatches.MatchSummary;
import use_case.ManageMatches.Unmatch.UnmatchOutputBoundary;
import use_case.ManageMatches.Unmatch.UnmatchOutputData;

/**
 * Turns the results of the three Manage Matches use cases into what the Matches screen shows.
 * Each interactor only sees its own output boundary.
 */
public class MatchesPresenter implements ListMatchesOutputBoundary,
        UnmatchOutputBoundary, BlockOutputBoundary {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy").withZone(ZoneId.systemDefault());

    private final MatchesViewModel viewModel;

    public MatchesPresenter(MatchesViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ListMatchesOutputData outputData) {
        List<MatchesViewModel.Row> rows = new ArrayList<>();
        for (MatchSummary summary : outputData.getMatches()) {
            rows.add(new MatchesViewModel.Row(summary.getOtherUserId(), summary.getDisplayName(),
                    DATE_FORMAT.format(summary.getMatchedAt())));
        }
        String message = rows.isEmpty() ? "No matches yet." : "";
        viewModel.setState(rows, message, false);
    }

    @Override
    public void prepareSuccessView(UnmatchOutputData outputData) {
        removeRowAndShow(outputData.getUnmatchedUserId(), "unmatched");
    }

    @Override
    public void prepareSuccessView(BlockOutputData outputData) {
        removeRowAndShow(outputData.getBlockedUserId(), "blocked");
    }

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
