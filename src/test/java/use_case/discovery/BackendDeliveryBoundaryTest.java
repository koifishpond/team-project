package usecase.discovery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.matchmaking.ProfileId;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

final class BackendDeliveryBoundaryTest {
  private static final ProfileId VIEWER = new ProfileId(100000001);
  private static final ProfileId CANDIDATE = new ProfileId(100000002);
  private static final Instant NOW = Instant.parse("2026-11-29T19:00:00Z");
  private final UUID session = UUID.randomUUID();
  private final UUID exposure = UUID.randomUUID();
  private final UUID request = UUID.randomUUID();
  private final FeedbackEvent like =
      FeedbackEvent.reaction(UUID.randomUUID(), exposure, 2, FeedbackEvent.Type.LIKE);
  /**
   * Verifies unavailable profile store presents exactly one correlated retry with no detail.
   */

  @Test
  void unavailableProfileStorePresentsExactlyOneCorrelatedRetryWithNoDetail() {
    List<OpenProfileOutputData> output = new ArrayList<>();
    OpenProfileDataAccessInterface offline =
        (token, id) -> {
          assertEquals(session, token);
          assertEquals(exposure, id);
          throw new DataAccessException("Store offline");
        };
    new OpenProfileInteractor(offline, output::add)
        .execute(new OpenProfileInputData(request, session, exposure));
    assertEquals(1, output.size());
    assertEquals(OpenProfileResult.Status.RETRYABLE_FAILURE, output.get(0).getStatus());
    assertEquals(request, output.get(0).getRequestId());
    assertEquals(exposure, output.get(0).getExposureId());
    assertEquals(java.util.Optional.empty(), output.get(0).getDetail());
  }
  /**
   * Verifies authoritative commands remain retryable when their store fails.
   */

  @Test
  void authoritativeCommandsRemainRetryableWhenTheirStoreFails() {
    BackendAcceptedLike accepted = new BackendAcceptedLike(VIEWER, CANDIDATE, like, NOW);
    assertEquals(
        FeedbackResult.RETRYABLE_FAILURE,
        new ReplayAcceptedLikeInteractor(
                delivery -> {
                  assertEquals(like, delivery.event());
                  throw new DataAccessException("Like journal offline");
                })
            .execute(accepted));
    BackendMatchConfirmation confirmation =
        new BackendMatchConfirmation(
            UUID.randomUUID(), VIEWER, CANDIDATE, exposure, like.id(), NOW);
    assertEquals(
        FeedbackResult.RETRYABLE_FAILURE,
        new ConfirmMatchInteractor(
                delivery -> {
                  assertEquals(confirmation.matchId(), delivery.matchId());
                  throw new DataAccessException("Match journal offline");
                })
            .execute(confirmation));
  }
  /**
   * Verifies rejects self replay and wrong event kinds and protects client from pending backend status.
   */

  @Test
  void rejectsSelfReplayAndWrongEventKindsAndProtectsClientFromPendingBackendStatus() {
    assertThrows(
        IllegalArgumentException.class, () -> new BackendAcceptedLike(VIEWER, VIEWER, like, NOW));
    FeedbackEvent pass =
        FeedbackEvent.reaction(UUID.randomUUID(), exposure, 2, FeedbackEvent.Type.SWIPE);
    assertThrows(
        IllegalArgumentException.class,
        () -> new BackendAcceptedLike(VIEWER, CANDIDATE, pass, NOW));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            FeedbackEvent.reaction(
                UUID.randomUUID(), exposure, 1, FeedbackEvent.Type.PREVIEW_SHOWN));
    assertThrows(
        IllegalArgumentException.class,
        () -> new InteractionOutputData(like, FeedbackResult.PENDING));
  }
}
