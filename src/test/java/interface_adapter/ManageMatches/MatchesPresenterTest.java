package interfaceadapter.managematches;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.managematches.block.BlockOutputData;
import usecase.managematches.listmatches.ListMatchesOutputData;
import usecase.managematches.listmatches.MatchSummary;
import usecase.managematches.unmatch.UnmatchOutputData;

class MatchesPresenterTest {
  private static final int BOB = 100000002;
  private static final int CARA = 100000003;

  private MatchesViewModel viewModel;
  private MatchesPresenter presenter;
  /**
   * Initializes test fixtures before each test.
   */

  @BeforeEach
  void setUp() {
    viewModel = new MatchesViewModel();
    presenter = new MatchesPresenter(viewModel);
    List<MatchSummary> matches = new ArrayList<>();
    matches.add(new MatchSummary(CARA, "cara", Instant.parse("2026-11-05T10:00:00Z")));
    matches.add(new MatchSummary(BOB, "bob", Instant.parse("2026-11-01T10:00:00Z")));
    presenter.prepareSuccessView(new ListMatchesOutputData(matches));
  }
  /**
   * Verifies list shows one row per match.
   */

  @Test
  void listShowsOneRowPerMatch() {
    assertEquals(2, viewModel.getState().getRows().size());
    assertEquals("cara", viewModel.getState().getRows().get(0).getDisplayName());
  }
  /**
   * Verifies empty list shows no matches message.
   */

  @Test
  void emptyListShowsNoMatchesMessage() {
    presenter.prepareSuccessView(new ListMatchesOutputData(new ArrayList<>()));

    assertEquals("No matches yet.", viewModel.getState().getMessage());
  }
  /**
   * Verifies unmatch removes the row and says who.
   */

  @Test
  void unmatchRemovesTheRowAndSaysWho() {
    presenter.prepareSuccessView(new UnmatchOutputData(BOB));

    assertEquals(1, viewModel.getState().getRows().size());
    assertEquals("You unmatched bob.", viewModel.getState().getMessage());
    assertFalse(viewModel.getState().isError());
  }
  /**
   * Verifies block removes the row and says who.
   */

  @Test
  void blockRemovesTheRowAndSaysWho() {
    presenter.prepareSuccessView(new BlockOutputData(CARA));

    assertEquals(1, viewModel.getState().getRows().size());
    assertEquals("You blocked cara.", viewModel.getState().getMessage());
  }
  /**
   * Verifies failure keeps the list and shows the error.
   */

  @Test
  void failureKeepsTheListAndShowsTheError() {
    presenter.prepareFailView("This match has already ended.");

    assertEquals(2, viewModel.getState().getRows().size());
    assertEquals("This match has already ended.", viewModel.getState().getMessage());
    assertTrue(viewModel.getState().isError());
  }
}
