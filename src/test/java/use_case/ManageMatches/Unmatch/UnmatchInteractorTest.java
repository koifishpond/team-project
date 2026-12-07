package usecase.managematches.unmatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Match;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.managematches.MatchStorageException;

class UnmatchInteractorTest {
  private static final int ALICE = 100000001;
  private static final int BOB = 100000002;
  private static final int CARA = 100000003;

  private FakeDataAccess dataAccess;
  private CapturingPresenter presenter;
  private UnmatchInteractor interactor;
  /**
   * Initializes test fixtures before each test.
   */

  @BeforeEach
  void setUp() {
    dataAccess = new FakeDataAccess();
    presenter = new CapturingPresenter();
    interactor = new UnmatchInteractor(dataAccess, presenter);
  }
  /**
   * Verifies unmatch ends the match.
   */

  @Test
  void unmatchEndsTheMatch() {
    Match match = new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z"));
    dataAccess.matches.add(match);

    interactor.execute(new UnmatchInputData(ALICE, BOB));

    assertFalse(match.isActive());
    assertEquals(1, dataAccess.saveCount);
    assertEquals(BOB, presenter.output.getUnmatchedUserId());
    assertNull(presenter.error);
  }
  /**
   * Verifies either user can unmatch.
   */

  @Test
  void eitherUserCanUnmatch() {
    Match match = new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z"));
    dataAccess.matches.add(match);

    interactor.execute(new UnmatchInputData(BOB, ALICE));

    assertFalse(match.isActive());
  }
  /**
   * Verifies unmatching without an active match fails.
   */

  @Test
  void unmatchingWithoutAnActiveMatchFails() {
    interactor.execute(new UnmatchInputData(ALICE, CARA));

    assertNull(presenter.output);
    assertEquals("This match has already ended.", presenter.error);
    assertEquals(0, dataAccess.saveCount);
  }
  /**
   * Verifies unmatching twice fails the second time.
   */

  @Test
  void unmatchingTwiceFailsTheSecondTime() {
    dataAccess.matches.add(new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z")));

    interactor.execute(new UnmatchInputData(ALICE, BOB));
    interactor.execute(new UnmatchInputData(ALICE, BOB));

    assertEquals("This match has already ended.", presenter.error);
  }
  /**
   * Verifies failed save keeps the match and shows an error.
   */

  @Test
  void failedSaveKeepsTheMatchAndShowsAnError() {
    Match match = new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z"));
    dataAccess.matches.add(match);
    dataAccess.failSaves = true;

    interactor.execute(new UnmatchInputData(ALICE, BOB));

    assertTrue(match.isActive());
    assertNull(presenter.output);
    assertEquals("Couldn't save your change. Please try again.", presenter.error);
  }

  private static final class FakeDataAccess implements UnmatchDataAccessInterface {
    private final List<Match> matches = new ArrayList<>();
    private int saveCount;
    private boolean failSaves;
  /**
   * Handles get active match behavior.
   *
   * @param userId the userId value
   * @param otherUserId the otherUserId value
   *
   * @return the get active match result
   */

    @Override
    public Match getActiveMatch(int userId, int otherUserId) {
      for (Match match : matches) {
        if (match.isActive() && match.involves(userId) && match.involves(otherUserId)) {
          return match;
        }
      }
      return null;
    }
  /**
   * Verifies end match.
   *
   * @param match the match value
   *
   * @throws MatchStorageException if end match fails
   */

    @Override
    public void endMatch(Match match) throws MatchStorageException {
      if (failSaves) {
        throw new MatchStorageException("disk full", null);
      }
      match.end();
      saveCount++;
    }
  }

  private static final class CapturingPresenter implements UnmatchOutputBoundary {
    private UnmatchOutputData output;
    private String error;
  /**
   * Verifies prepare success view.
   *
   * @param outputData the outputData value
   */

    @Override
    public void prepareSuccessView(UnmatchOutputData outputData) {
      output = outputData;
      error = null;
    }
  /**
   * Verifies prepare fail view.
   *
   * @param errorMessage the errorMessage value
   */

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }
}
