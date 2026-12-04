package use_case.ManageMatches.Unmatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.Match;

class UnmatchInteractorTest {
    private static final int ALICE = 100000001;
    private static final int BOB = 100000002;
    private static final int CARA = 100000003;

    private FakeDataAccess dataAccess;
    private CapturingPresenter presenter;
    private UnmatchInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new FakeDataAccess();
        presenter = new CapturingPresenter();
        interactor = new UnmatchInteractor(dataAccess, presenter);
    }

    @Test
    void unmatchEndsTheMatch() {
        Match match = new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z"));
        dataAccess.matches.add(match);

        interactor.execute(new UnmatchInputData(ALICE, BOB));

        assertFalse(match.isActive());
        assertEquals(1, dataAccess.updateCount);
        assertEquals(BOB, presenter.output.getUnmatchedUserId());
        assertNull(presenter.error);
    }

    @Test
    void eitherUserCanUnmatch() {
        Match match = new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z"));
        dataAccess.matches.add(match);

        interactor.execute(new UnmatchInputData(BOB, ALICE));

        assertFalse(match.isActive());
    }

    @Test
    void unmatchingWithoutAnActiveMatchFails() {
        interactor.execute(new UnmatchInputData(ALICE, CARA));

        assertNull(presenter.output);
        assertEquals("This match has already ended.", presenter.error);
        assertEquals(0, dataAccess.updateCount);
    }

    @Test
    void unmatchingTwiceFailsTheSecondTime() {
        dataAccess.matches.add(new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z")));

        interactor.execute(new UnmatchInputData(ALICE, BOB));
        interactor.execute(new UnmatchInputData(ALICE, BOB));

        assertEquals("This match has already ended.", presenter.error);
    }

    private static final class FakeDataAccess implements UnmatchDataAccessInterface {
        private final List<Match> matches = new ArrayList<>();
        private int updateCount;

        @Override
        public Match getActiveMatch(int userId, int otherUserId) {
            for (Match match : matches) {
                if (match.isActive() && match.involves(userId) && match.involves(otherUserId)) {
                    return match;
                }
            }
            return null;
        }

        @Override
        public void updateMatch(Match match) {
            updateCount++;
        }
    }

    private static final class CapturingPresenter implements UnmatchOutputBoundary {
        private UnmatchOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(UnmatchOutputData outputData) {
            output = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}