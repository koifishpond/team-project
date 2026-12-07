package usecase.discovery;

import static org.junit.jupiter.api.Assertions.*;
import static usecase.discovery.FeedbackEvent.Type.*;
import static usecase.discovery.FeedbackResult.*;

import entity.matchmaking.ProfileId;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

final class FeedbackHistoryTest {
  private static final String HIKING = "interest:HIKING",
      BOOKS = "interest:BOOKS",
      SMOKING = "smoking:NEVER";
  private static final Instant START = Instant.parse("2026-11-16T12:00:00Z");
  private static final LocalDate DATE = LocalDate.of(2026, 11, 16);
  private static final double EPSILON = 1e-12;
  private final ResolvedViewer viewer =
      new ResolvedViewer(new ProfileId(100000001), UUID.randomUUID(), UUID.randomUUID());
  private final ProfileId candidate = new ProfileId(100000002);
  private final FeedbackHistory history = new FeedbackHistory(2);
  /**
   * Verifies validated dwell only updates metrics and pass replaces first open.
   */

  @Test
  void validatedDwellOnlyUpdatesMetricsAndPassReplacesFirstOpen() {
    UUID id = show(candidate, Set.of(HIKING));
    assertEquals(
        REJECTED,
        history.apply(viewer, FeedbackEvent.activeView(UUID.randomUUID(), id, 2, 0), START));
    assertTrue(history.authorizeDetail(viewer, id, Set.of(HIKING)));
    FeedbackEvent open = FeedbackEvent.profileOpened(UUID.randomUUID(), id, 3, Set.of(HIKING));
    assertEquals(APPLIED, history.apply(viewer, open, START));
    assertEquals(DUPLICATE, history.apply(viewer, open, START));
    assertEquals(0.05, affinity(HIKING), EPSILON);
    assertEquals(
        REJECTED,
        history.apply(viewer, FeedbackEvent.activeView(UUID.randomUUID(), id, 2, 0), START));
    assertEquals(
        APPLIED,
        history.apply(
            viewer,
            FeedbackEvent.activeView(UUID.randomUUID(), id, 4, 30_000),
            START.plusSeconds(30)));
    assertEquals(0.05, affinity(HIKING), EPSILON);
    assertEquals(
        APPLIED,
        history.apply(
            viewer,
            FeedbackEvent.activeView(UUID.randomUUID(), id, 5, 5_000),
            START.plusSeconds(31)));
    assertEquals(0.05, affinity(HIKING), EPSILON);
    assertEquals(
        APPLIED,
        history.apply(
            viewer,
            FeedbackEvent.activeView(UUID.randomUUID(), id, 6, 600_000),
            START.plusSeconds(600)));
    assertEquals(0.05, affinity(HIKING), EPSILON);
    assertEquals(
        APPLIED,
        history.apply(
            viewer,
            FeedbackEvent.reaction(UUID.randomUUID(), id, 7, SWIPE),
            START.plusSeconds(600)));
    assertEquals(-0.20, affinity(HIKING), EPSILON);
    assertEquals(
        REJECTED,
        history.apply(
            viewer,
            FeedbackEvent.activeView(UUID.randomUUID(), id, 8, 700_000),
            START.plusSeconds(700)));
    EngagementMetrics metrics = history.metrics(START.plusSeconds(700));
    assertEquals(1, metrics.firstOpens());
    assertEquals(600_000, metrics.activeMillis());
  }
  /**
   * Verifies match replaces like by link and only counts inside the follow up window for mature rates.
   */

  @Test
  void matchReplacesLikeByLinkAndOnlyCountsInsideTheFollowUpWindowForMatureRates() {
    UUID id = show(candidate, Set.of(HIKING, BOOKS));
    UUID like = UUID.randomUUID(), match = UUID.randomUUID();
    BackendMatchConfirmation late =
        new BackendMatchConfirmation(
            match,
            viewer.getViewerId(),
            candidate,
            id,
            like,
            START.plus(FeedbackHistory.FOLLOW_UP).plusSeconds(1));
    assertEquals(PENDING, history.confirm(late));
    assertEquals(APPLIED, history.apply(viewer, FeedbackEvent.reaction(like, id, 2, LIKE), START));
    assertEquals(0.225, affinity(HIKING), EPSILON);
    assertEquals(
        REJECTED, history.apply(viewer, FeedbackEvent.reaction(like, id, 2, SWIPE), START));
    assertEquals(APPLIED, history.confirm(late));
    assertEquals(DUPLICATE, history.confirm(late));
    assertEquals(0.35, affinity(HIKING), EPSILON);
    assertEquals(0.35, affinity(BOOKS), EPSILON);
    assertEquals(1, history.metrics(late.confirmedAt()).confirmations());
    assertEquals(0, history.metrics(late.confirmedAt()).matureMatches());
  }
  /**
   * Verifies hidden features cannot learn and detail evidence is frozen.
   */

  @Test
  void hiddenFeaturesCannotLearnAndDetailEvidenceIsFrozen() {
    Set<String> visible = new HashSet<>(Set.of(HIKING));
    UUID id = show(candidate, visible);
    visible.clear();
    assertEquals(
        REJECTED,
        history.apply(
            viewer, FeedbackEvent.targetedDislike(UUID.randomUUID(), id, 2, SMOKING), START));
    assertTrue(history.authorizeDetail(viewer, id, Set.of(SMOKING, BOOKS)));
    assertEquals(
        APPLIED,
        history.apply(
            viewer, FeedbackEvent.profileOpened(UUID.randomUUID(), id, 3, Set.of(SMOKING)), START));
    assertEquals(
        REJECTED,
        history.apply(
            viewer, FeedbackEvent.profileOpened(UUID.randomUUID(), id, 4, Set.of(BOOKS)), START));
    assertEquals(
        APPLIED,
        history.apply(
            viewer, FeedbackEvent.targetedDislike(UUID.randomUUID(), id, 5, SMOKING), START));
    assertTrue(history.affinities().isEmpty());
  }
  /**
   * Verifies rolling window evicts distinct candidates and late matches do not reinsert them.
   */

  @Test
  void rollingWindowEvictsDistinctCandidatesAndLateMatchesDoNotReinsertThem() {
    UUID id = show(candidate, Set.of(HIKING));
    UUID like = UUID.randomUUID();
    assertEquals(APPLIED, history.apply(viewer, FeedbackEvent.reaction(like, id, 2, LIKE), START));
    act(show(new ProfileId(100000003), Set.of(BOOKS)), RECOMMEND_LESS);
    act(show(new ProfileId(100000004), Set.of("interest:ART")), DISLIKE);
    assertEquals(Map.of(BOOKS, -0.35, "interest:ART", -0.90), history.affinities());
    assertEquals(
        APPLIED,
        history.confirm(
            new BackendMatchConfirmation(
                UUID.randomUUID(), viewer.getViewerId(), candidate, id, like, START)));
    assertFalse(history.affinities().containsKey(HIKING));
    assertEquals(1, history.metrics(START).confirmations());
    assertEquals(3, history.metrics(START).impressions());
  }
  /**
   * Verifies repeated candidate keeps one effective contribution and reset leaves metrics intact.
   */

  @Test
  void repeatedCandidateKeepsOneEffectiveContributionAndResetLeavesMetricsIntact() {
    UUID first = show(candidate, Set.of(HIKING));
    UUID like = UUID.randomUUID();
    assertEquals(
        APPLIED, history.apply(viewer, FeedbackEvent.reaction(like, first, 2, LIKE), START));
    UUID second = show(candidate, Set.of(BOOKS));
    assertTrue(history.authorizeDetail(viewer, second, Set.of(BOOKS)));
    assertEquals(
        APPLIED,
        history.apply(
            viewer,
            FeedbackEvent.profileOpened(UUID.randomUUID(), second, 2, Set.of(BOOKS)),
            START));
    assertEquals(0.45, affinity(HIKING), EPSILON);
    assertEquals(
        APPLIED,
        history.apply(
            viewer, FeedbackEvent.reaction(UUID.randomUUID(), second, 3, RECOMMEND_LESS), START));
    assertEquals(Map.of(BOOKS, -0.35), history.affinities());
    history.resetLearning();
    assertEquals(
        APPLIED,
        history.confirm(
            new BackendMatchConfirmation(
                UUID.randomUUID(), viewer.getViewerId(), candidate, first, like, START)));
    assertTrue(history.affinities().isEmpty());
    assertEquals(2, history.metrics(START).impressions());
    assertEquals(1, history.metrics(START).firstOpens());
    assertEquals(1, history.metrics(START).confirmations());
  }
  /**
   * Verifies feedback requires its original viewer and both sessions.
   */

  @Test
  void feedbackRequiresItsOriginalViewerAndBothSessions() {
    UUID id = show(candidate, Set.of(HIKING));
    FeedbackEvent like = FeedbackEvent.reaction(UUID.randomUUID(), id, 2, LIKE);
    assertEquals(
        REJECTED,
        history.apply(
            new ResolvedViewer(
                candidate, viewer.getLoginSessionId(), viewer.getDiscoverySessionId()),
            like,
            START));
    assertEquals(
        REJECTED,
        history.apply(
            new ResolvedViewer(
                viewer.getViewerId(), UUID.randomUUID(), viewer.getDiscoverySessionId()),
            like,
            START));
    assertEquals(
        REJECTED,
        history.apply(
            new ResolvedViewer(viewer.getViewerId(), viewer.getLoginSessionId(), UUID.randomUUID()),
            like,
            START));
    assertTrue(history.affinities().isEmpty());
    assertEquals(APPLIED, history.apply(viewer, like, START));
  }
  /**
   * Verifies no shown keys means no learning even from adislike.
   */

  @Test
  void noShownKeysMeansNoLearningEvenFromADislike() {
    act(show(candidate, Set.of()), DISLIKE);
    assertTrue(history.affinities().isEmpty());
    assertEquals(1, history.metrics(START).deliberateDislikes());
  }
  /**
   * Verifies missing render and duplicate likes are rejected across offers.
   */

  @Test
  void missingRenderAndDuplicateLikesAreRejectedAcrossOffers() {
    FeedbackHistory ledger = new FeedbackHistory();
    UUID unshown = UUID.randomUUID();
    assertTrue(
        ledger.capture(
            viewer, new FeedbackExposure(unshown, candidate, 1, 1, DATE, Set.of(HIKING))));
    FeedbackEvent tooEarly = FeedbackEvent.reaction(UUID.randomUUID(), unshown, 1, LIKE);
    assertEquals(REJECTED, ledger.apply(viewer, tooEarly, START));
    assertEquals(
        APPLIED,
        ledger.apply(
            viewer,
            FeedbackEvent.previewShown(UUID.randomUUID(), unshown, 1, Set.of(HIKING)),
            START));
    FeedbackEvent accepted = FeedbackEvent.reaction(UUID.randomUUID(), unshown, 2, LIKE);
    assertEquals(APPLIED, ledger.apply(viewer, accepted, START));
    UUID duplicate = UUID.randomUUID();
    assertTrue(
        ledger.capture(
            viewer, new FeedbackExposure(duplicate, candidate, 1, 1, DATE, Set.of(HIKING))));
    assertEquals(
        APPLIED,
        ledger.apply(
            viewer,
            FeedbackEvent.previewShown(UUID.randomUUID(), duplicate, 1, Set.of(HIKING)),
            START));
    assertEquals(
        REJECTED,
        ledger.apply(viewer, FeedbackEvent.reaction(UUID.randomUUID(), duplicate, 2, LIKE), START));
    assertEquals(1, ledger.metrics(START).likes());
    assertEquals(1, ledger.metrics(START).observedSessions());
  }
  /**
   * Verifies authoritative confirmation rejects unshown exposure and timestamp before accepted replay.
   */

  @Test
  void authoritativeConfirmationRejectsUnshownExposureAndTimestampBeforeAcceptedReplay() {
    UUID id = UUID.randomUUID();
    UUID match = UUID.randomUUID();
    assertTrue(
        history.capture(viewer, new FeedbackExposure(id, candidate, 1, 1, DATE, Set.of(HIKING))));
    FeedbackEvent like = FeedbackEvent.reaction(UUID.randomUUID(), id, 2, LIKE);
    assertEquals(
        REJECTED,
        history.confirm(
            new BackendMatchConfirmation(
                match, viewer.getViewerId(), candidate, id, like.id(), START)));
    assertEquals(
        APPLIED,
        history.apply(
            viewer, FeedbackEvent.previewShown(UUID.randomUUID(), id, 1, Set.of(HIKING)), START));
    Instant acceptedAt = START.plusSeconds(5);
    assertEquals(
        APPLIED,
        history.replayAcceptedLike(
            new BackendAcceptedLike(viewer.getViewerId(), candidate, like, acceptedAt)));
    assertEquals(
        REJECTED,
        history.confirm(
            new BackendMatchConfirmation(
                match, viewer.getViewerId(), candidate, id, like.id(), START.plusSeconds(4))));
    assertEquals(0.45, affinity(HIKING), EPSILON);
    assertEquals(
        APPLIED,
        history.confirm(
            new BackendMatchConfirmation(
                match, viewer.getViewerId(), candidate, id, like.id(), acceptedAt)));
    assertEquals(0.70, affinity(HIKING), EPSILON);
    assertEquals(1, history.metrics(acceptedAt).confirmations());
  }
  /**
   * Verifies rejects invalid events and offers before they can reach aviewer.
   */

  @Test
  void rejectsInvalidEventsAndOffersBeforeTheyCanReachAViewer() {
    assertThrows(IllegalArgumentException.class, () -> new FeedbackHistory(0));
    UUID id = UUID.randomUUID();
    assertThrows(
        IllegalArgumentException.class,
        () -> new FeedbackExposure(id, candidate, 0, 1, DATE, Set.of(HIKING)));
    assertThrows(
        IllegalArgumentException.class,
        () -> FeedbackEvent.activeView(UUID.randomUUID(), id, 2, -1));
    assertThrows(
        IllegalArgumentException.class,
        () -> FeedbackEvent.targetedDislike(UUID.randomUUID(), id, 2, "distance:999"));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new BackendMatchConfirmation(
                UUID.randomUUID(), candidate, candidate, id, UUID.randomUUID(), START));
    assertTrue(history.exposure(viewer, id).isEmpty());
    assertThrows(IllegalArgumentException.class, () -> DiscoveryFeatures.indexOf("old-feature"));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            DiscoveryFeatures.preferences(
                new entity.matchmaking.PartnerPreferences(
                    entity.matchmaking.AudienceMode.ANY, Set.of(), Set.of(), null, null),
                Map.of(HIKING, Double.NaN)));

    FeedbackExposure offer = new FeedbackExposure(id, candidate, 1, 1, DATE, Set.of(HIKING));
    assertTrue(history.capture(viewer, offer));
    assertFalse(history.capture(viewer, offer));
  }
  /**
   * Verifies authoritative replay and confirmation reject the same receipt with conflicting payloads.
   */

  @Test
  void authoritativeReplayAndConfirmationRejectTheSameReceiptWithConflictingPayloads() {
    UUID exposure = show(candidate, Set.of(HIKING));
    FeedbackEvent like = FeedbackEvent.reaction(UUID.randomUUID(), exposure, 2, LIKE);
    Instant acceptedAt = START.plusSeconds(2);
    assertEquals(
        APPLIED,
        history.replayAcceptedLike(
            new BackendAcceptedLike(viewer.getViewerId(), candidate, like, acceptedAt)));
    assertEquals(
        REJECTED,
        history.replayAcceptedLike(
            new BackendAcceptedLike(
                viewer.getViewerId(), candidate, like, acceptedAt.plusSeconds(1))));
    BackendMatchConfirmation first =
        new BackendMatchConfirmation(
            UUID.randomUUID(), viewer.getViewerId(), candidate, exposure, like.id(), acceptedAt);
    assertEquals(APPLIED, history.confirm(first));
    assertEquals(
        REJECTED,
        history.confirm(
            new BackendMatchConfirmation(
                UUID.randomUUID(),
                viewer.getViewerId(),
                candidate,
                exposure,
                like.id(),
                acceptedAt)));
    assertEquals(0.70, affinity(HIKING), EPSILON);
  }
  /**
   * Verifies delayed likes preserve receipts but do not reactivate evicted or reset learning.
   */

  @Test
  void delayedLikesPreserveReceiptsButDoNotReactivateEvictedOrResetLearning() {
    UUID evicted = show(candidate, Set.of(HIKING));
    assertTrue(history.authorizeDetail(viewer, evicted, Set.of(HIKING)));
    assertEquals(
        APPLIED,
        history.apply(
            viewer,
            FeedbackEvent.profileOpened(UUID.randomUUID(), evicted, 2, Set.of(HIKING)),
            START));
    history.invalidateOffer(viewer, evicted);
    act(show(new ProfileId(100000003), Set.of(BOOKS)), SWIPE);
    act(show(new ProfileId(100000004), Set.of("interest:ART")), SWIPE);
    FeedbackEvent oldLike = FeedbackEvent.reaction(UUID.randomUUID(), evicted, 3, LIKE);
    assertEquals(
        APPLIED,
        history.replayAcceptedLike(
            new BackendAcceptedLike(viewer.getViewerId(), candidate, oldLike, START)));
    assertFalse(history.affinities().containsKey(HIKING));

    ProfileId resetCandidate = new ProfileId(100000005);
    UUID beforeEdit = show(resetCandidate, Set.of(HIKING));
    FeedbackEvent resetLike = FeedbackEvent.reaction(UUID.randomUUID(), beforeEdit, 2, LIKE);
    history.resetLearning();
    assertEquals(
        APPLIED,
        history.replayAcceptedLike(
            new BackendAcceptedLike(viewer.getViewerId(), resetCandidate, resetLike, START)));
    assertTrue(history.affinities().isEmpty());
    assertEquals(2, history.metrics(START).likes());
  }
  /**
   * Handles affinity behavior.
   *
   * @param key the key value
   *
   * @return the affinity result
   */

  private double affinity(String key) {
    return history.affinities().get(key);
  }
  /**
   * Verifies act.
   *
   * @param id the id value
   * @param type the type value
   */

  private void act(UUID id, FeedbackEvent.Type type) {
    assertEquals(
        APPLIED,
        history.apply(viewer, FeedbackEvent.reaction(UUID.randomUUID(), id, 2, type), START));
  }
  /**
   * Handles show behavior.
   *
   * @param id the id value
   * @param shown the shown value
   *
   * @return the show result
   */

  private UUID show(ProfileId id, Set<String> shown) {
    UUID exposure = UUID.randomUUID();
    assertTrue(history.capture(viewer, new FeedbackExposure(exposure, id, 3, 3, DATE, shown)));
    assertEquals(
        APPLIED,
        history.apply(
            viewer, FeedbackEvent.previewShown(UUID.randomUUID(), exposure, 1, shown), START));
    return exposure;
  }
}
