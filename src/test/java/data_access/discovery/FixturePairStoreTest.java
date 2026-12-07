package dataaccess.discovery;

import static org.junit.jupiter.api.Assertions.*;

import entity.matchmaking.PairState;
import entity.matchmaking.ProfileId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import usecase.discovery.FeedbackEvent;
import usecase.discovery.ResolvedViewer;

final class FixturePairStoreTest {
  private final FixturePairStore store = new FixturePairStore();
  private final ProfileId alex = new ProfileId(100000001), taylor = new ProfileId(100000002);
  /**
   * Verifies reseeding authoritative facts does not erase an accepted pass.
   */

  @Test
  void reseedingAuthoritativeFactsDoesNotEraseAnAcceptedPass() {
    ResolvedViewer initial = session(alex);
    store.seed(initial, taylor, PairState.clear());
    store.apply(initial, taylor, FeedbackEvent.Type.SWIPE);
    store.seed(initial, taylor, PairState.clear());
    assertTrue(store.read(initial, taylor).orElseThrow().suppressedInCurrentSession());
    assertFalse(store.read(session(alex), taylor).orElseThrow().suppressedInCurrentSession());
  }
  /**
   * Verifies reverse pair shares blocks and matches but does not inherit outgoing dislike.
   */

  @Test
  void reversePairSharesBlocksAndMatchesButDoesNotInheritOutgoingDislike() {
    ResolvedViewer a = session(alex), b = session(taylor);
    store.seed(a, taylor, new PairState(true, false, false, false, false, false, false));
    assertTrue(store.read(b, alex).orElseThrow().candidateBlockedViewer());
    store.seed(a, taylor, PairState.clear());
    store.apply(a, taylor, FeedbackEvent.Type.DISLIKE);
    assertTrue(store.read(session(alex), taylor).orElseThrow().viewerDislikedCandidate());
    assertFalse(store.read(b, alex).orElseThrow().excludes());
    store.match(alex, taylor);
    assertTrue(store.read(b, alex).orElseThrow().matched());
  }
  /**
   * Handles session behavior.
   *
   * @param profile the profile value
   *
   * @return the session result
   */

  private static ResolvedViewer session(ProfileId profile) {
    return new ResolvedViewer(profile, UUID.randomUUID(), UUID.randomUUID());
  }
}
