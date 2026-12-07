package usecase.managematches.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Match;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.managematches.MatchStorageException;

class BlockInteractorTest {
  private static final int ALICE = 100000001;
  private static final int BOB = 100000002;
  private static final int CARA = 100000003;

  private FakeDataAccess dataAccess;
  private CapturingPresenter presenter;
  private BlockInteractor interactor;
  /**
   * Initializes test fixtures before each test.
   */

  @BeforeEach
  void setUp() {
    dataAccess = new FakeDataAccess();
    presenter = new CapturingPresenter();
    interactor = new BlockInteractor(dataAccess, presenter);
  }
  /**
   * Verifies blocking amatch records the block and ends the match in one save.
   */

  @Test
  void blockingAMatchRecordsTheBlockAndEndsTheMatchInOneSave() {
    Match match = new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z"));
    dataAccess.matches.add(match);

    interactor.execute(new BlockInputData(ALICE, BOB));

    assertTrue(dataAccess.hasBlocked(ALICE, BOB));
    assertFalse(match.isActive());
    assertEquals(1, dataAccess.saveCount);
    assertEquals(BOB, presenter.output.getBlockedUserId());
    assertNull(presenter.error);
  }
  /**
   * Verifies blocking someone you have not matched with still records the block.
   */

  @Test
  void blockingSomeoneYouHaveNotMatchedWithStillRecordsTheBlock() {
    interactor.execute(new BlockInputData(ALICE, CARA));

    assertTrue(dataAccess.hasBlocked(ALICE, CARA));
    assertEquals(1, dataAccess.saveCount);
    assertEquals(CARA, presenter.output.getBlockedUserId());
  }
  /**
   * Verifies block only goes one way.
   */

  @Test
  void blockOnlyGoesOneWay() {
    interactor.execute(new BlockInputData(ALICE, BOB));

    assertFalse(dataAccess.hasBlocked(BOB, ALICE));
  }
  /**
   * Verifies cannot block yourself.
   */

  @Test
  void cannotBlockYourself() {
    interactor.execute(new BlockInputData(ALICE, ALICE));

    assertNull(presenter.output);
    assertEquals("You cannot block yourself.", presenter.error);
  }
  /**
   * Verifies cannot block the same user twice.
   */

  @Test
  void cannotBlockTheSameUserTwice() {
    interactor.execute(new BlockInputData(ALICE, BOB));
    interactor.execute(new BlockInputData(ALICE, BOB));

    assertEquals("You have already blocked this user.", presenter.error);
  }
  /**
   * Verifies failed save changes nothing and shows an error.
   */

  @Test
  void failedSaveChangesNothingAndShowsAnError() {
    Match match = new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z"));
    dataAccess.matches.add(match);
    dataAccess.failSaves = true;

    interactor.execute(new BlockInputData(ALICE, BOB));

    assertFalse(dataAccess.hasBlocked(ALICE, BOB));
    assertTrue(match.isActive());
    assertNull(presenter.output);
    assertEquals("Couldn't save your change. Please try again.", presenter.error);
  }
  /**
   * Verifies can retry after afailed save.
   */

  @Test
  void canRetryAfterAFailedSave() {
    Match match = new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z"));
    dataAccess.matches.add(match);
    dataAccess.failSaves = true;
    interactor.execute(new BlockInputData(ALICE, BOB));

    dataAccess.failSaves = false;
    interactor.execute(new BlockInputData(ALICE, BOB));

    assertTrue(dataAccess.hasBlocked(ALICE, BOB));
    assertFalse(match.isActive());
    assertEquals(BOB, presenter.output.getBlockedUserId());
  }

  private static final class FakeDataAccess implements BlockDataAccessInterface {
    private final List<Match> matches = new ArrayList<>();
    private final Set<String> blocks = new HashSet<>();
    private int saveCount;
    private boolean failSaves;
  /**
   * Handles has blocked behavior.
   *
   * @param blockerId the blockerId value
   * @param blockedId the blockedId value
   *
   * @return the has blocked result
   */

    @Override
    public boolean hasBlocked(int blockerId, int blockedId) {
      return blocks.contains(blockerId + ">" + blockedId);
    }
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
   * Verifies save block.
   *
   * @param blockerId the blockerId value
   * @param blockedId the blockedId value
   * @param matchToEnd the matchToEnd value
   */

    @Override
    public void saveBlock(int blockerId, int blockedId, Match matchToEnd)
        throws MatchStorageException {
      if (failSaves) {
        throw new MatchStorageException("disk full", null);
      }
      blocks.add(blockerId + ">" + blockedId);
      if (matchToEnd != null) {
        matchToEnd.end();
      }
      saveCount++;
    }
  }

  private static final class CapturingPresenter implements BlockOutputBoundary {
    private BlockOutputData output;
    private String error;
  /**
   * Verifies prepare success view.
   *
   * @param outputData the outputData value
   */

    @Override
    public void prepareSuccessView(BlockOutputData outputData) {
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
