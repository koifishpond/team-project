package usecase.managematches.listmatches;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Match;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ListMatchesInteractorTest {
  private static final int ALICE = 100000001;
  private static final int BOB = 100000002;
  private static final int CARA = 100000003;
  private static final int DAN = 100000004;

  private FakeDataAccess dataAccess;
  private CapturingPresenter presenter;
  private ListMatchesInteractor interactor;
  /**
   * Initializes test fixtures before each test.
   */

  @BeforeEach
  void setUp() {
    dataAccess = new FakeDataAccess();
    dataAccess.names.put(ALICE, "Alice");
    dataAccess.names.put(BOB, "Bob");
    dataAccess.names.put(CARA, "Cara");
    dataAccess.names.put(DAN, "Dan");
    presenter = new CapturingPresenter();
    interactor = new ListMatchesInteractor(dataAccess, presenter);
  }
  /**
   * Verifies shows active matches newest first.
   */

  @Test
  void showsActiveMatchesNewestFirst() {
    dataAccess.matches.add(new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z")));
    dataAccess.matches.add(new Match(CARA, ALICE, Instant.parse("2026-11-05T10:00:00Z")));

    interactor.execute(new ListMatchesInputData(ALICE));

    List<MatchSummary> result = presenter.output.getMatches();
    assertEquals(2, result.size());
    assertEquals("Cara", result.get(0).getDisplayName());
    assertEquals("Bob", result.get(1).getDisplayName());
    assertNull(presenter.error);
  }
  /**
   * Verifies leaves out ended matches.
   */

  @Test
  void leavesOutEndedMatches() {
    Match ended = new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z"));
    ended.end();
    dataAccess.matches.add(ended);

    interactor.execute(new ListMatchesInputData(ALICE));

    assertTrue(presenter.output.isEmpty());
  }
  /**
   * Verifies leaves out blocked users in either direction.
   */

  @Test
  void leavesOutBlockedUsersInEitherDirection() {
    dataAccess.matches.add(new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z")));
    dataAccess.matches.add(new Match(ALICE, CARA, Instant.parse("2026-11-02T10:00:00Z")));
    dataAccess.matches.add(new Match(ALICE, DAN, Instant.parse("2026-11-03T10:00:00Z")));
    dataAccess.blocks.add(ALICE + ">" + BOB);
    dataAccess.blocks.add(CARA + ">" + ALICE);

    interactor.execute(new ListMatchesInputData(ALICE));

    List<MatchSummary> result = presenter.output.getMatches();
    assertEquals(1, result.size());
    assertEquals(DAN, result.get(0).getOtherUserId());
  }
  /**
   * Verifies messaged matches come first newest message first.
   */

  @Test
  void messagedMatchesComeFirstNewestMessageFirst() {
    dataAccess.matches.add(new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z")));
    dataAccess.matches.add(new Match(ALICE, CARA, Instant.parse("2026-11-02T10:00:00Z")));
    dataAccess.matches.add(new Match(ALICE, DAN, Instant.parse("2026-11-03T10:00:00Z")));
    Map<Integer, Instant> lastMessages = new HashMap<>();
    lastMessages.put(BOB, Instant.parse("2026-11-10T10:00:00Z"));
    lastMessages.put(CARA, Instant.parse("2026-11-12T10:00:00Z"));
    interactor =
        new ListMatchesInteractor(
            dataAccess, (userId, otherUserId) -> lastMessages.get(otherUserId), presenter);

    interactor.execute(new ListMatchesInputData(ALICE));

    List<MatchSummary> result = presenter.output.getMatches();
    assertEquals(CARA, result.get(0).getOtherUserId());
    assertEquals(BOB, result.get(1).getOtherUserId());
    assertEquals(DAN, result.get(2).getOtherUserId());
  }
  /**
   * Verifies no matches gives an empty list.
   */

  @Test
  void noMatchesGivesAnEmptyList() {
    interactor.execute(new ListMatchesInputData(ALICE));

    assertTrue(presenter.output.isEmpty());
    assertNull(presenter.error);
  }
  /**
   * Verifies unknown user fails.
   */

  @Test
  void unknownUserFails() {
    interactor.execute(new ListMatchesInputData(999999999));

    assertNull(presenter.output);
    assertEquals("User not found.", presenter.error);
  }

  private static final class FakeDataAccess implements ListMatchesDataAccessInterface {
    private final List<Match> matches = new ArrayList<>();
    private final Set<String> blocks = new HashSet<>();
    private final Map<Integer, String> names = new HashMap<>();
  /**
   * Handles get matches for behavior.
   *
   * @param userId the userId value
   *
   * @return the get matches for result
   */

    @Override
    public List<Match> getMatchesFor(int userId) {
      List<Match> result = new ArrayList<>();
      for (Match match : matches) {
        if (match.involves(userId)) {
          result.add(match);
        }
      }
      return result;
    }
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
   * Handles get display name behavior.
   *
   * @param userId the userId value
   *
   * @return the get display name result
   */

    @Override
    public String getDisplayName(int userId) {
      return names.get(userId);
    }
  }

  private static final class CapturingPresenter implements ListMatchesOutputBoundary {
    private ListMatchesOutputData output;
    private String error;
  /**
   * Verifies prepare success view.
   *
   * @param outputData the outputData value
   */

    @Override
    public void prepareSuccessView(ListMatchesOutputData outputData) {
      output = outputData;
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
