package use_case.ManageMatches.Block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.Match;

class BlockInteractorTest {
    private static final int ALICE = 100000001;
    private static final int BOB = 100000002;
    private static final int CARA = 100000003;

    private FakeDataAccess dataAccess;
    private CapturingPresenter presenter;
    private BlockInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new FakeDataAccess();
        presenter = new CapturingPresenter();
        interactor = new BlockInteractor(dataAccess, presenter);
    }

    @Test
    void blockingAMatchRecordsTheBlockAndEndsTheMatch() {
        Match match = new Match(ALICE, BOB, Instant.parse("2026-11-01T10:00:00Z"));
        dataAccess.matches.add(match);

        interactor.execute(new BlockInputData(ALICE, BOB));

        assertTrue(dataAccess.hasBlocked(ALICE, BOB));
        assertFalse(match.isActive());
        assertEquals(1, dataAccess.updateCount);
        assertEquals(BOB, presenter.output.getBlockedUserId());
        assertNull(presenter.error);
    }

    @Test
    void blockingSomeoneYouHaveNotMatchedWithStillRecordsTheBlock() {
        interactor.execute(new BlockInputData(ALICE, CARA));

        assertTrue(dataAccess.hasBlocked(ALICE, CARA));
        assertEquals(0, dataAccess.updateCount);
        assertEquals(CARA, presenter.output.getBlockedUserId());
    }

    @Test
    void blockOnlyGoesOneWay() {
        interactor.execute(new BlockInputData(ALICE, BOB));

        assertFalse(dataAccess.hasBlocked(BOB, ALICE));
    }

    @Test
    void cannotBlockYourself() {
        interactor.execute(new BlockInputData(ALICE, ALICE));

        assertNull(presenter.output);
        assertEquals("You cannot block yourself.", presenter.error);
    }

    @Test
    void cannotBlockTheSameUserTwice() {
        interactor.execute(new BlockInputData(ALICE, BOB));
        interactor.execute(new BlockInputData(ALICE, BOB));

        assertEquals("You have already blocked this user.", presenter.error);
    }

    private static final class FakeDataAccess implements BlockDataAccessInterface {
        private final List<Match> matches = new ArrayList<>();
        private final Set<String> blocks = new HashSet<>();
        private int updateCount;

        @Override
        public boolean hasBlocked(int blockerId, int blockedId) {
            return blocks.contains(blockerId + ">" + blockedId);
        }

        @Override
        public void addBlock(int blockerId, int blockedId) {
            blocks.add(blockerId + ">" + blockedId);
        }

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

    private static final class CapturingPresenter implements BlockOutputBoundary {
        private BlockOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(BlockOutputData outputData) {
            output = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}