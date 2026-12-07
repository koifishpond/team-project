package usecase.discovery;

import entity.matchmaking.ProfileId;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;

/** One viewer's interaction ledger. The enclosing Data Access transaction owns synchronization. */
public final class FeedbackHistory {
  public static final int DEFAULT_WINDOW = 50;
  public static final Duration FOLLOW_UP = Duration.ofHours(24);
  private static final Map<FeedbackEvent.Type, Double> REACTION_BUDGET =
      Map.of(
          FeedbackEvent.Type.SWIPE,
          -0.20,
          FeedbackEvent.Type.RECOMMEND_LESS,
          -0.35,
          FeedbackEvent.Type.LIKE,
          0.45,
          FeedbackEvent.Type.DISLIKE,
          -0.90);
  private final int window;
  private final Map<UUID, ExposureState> exposures = new LinkedHashMap<>();
  private final Map<UUID, FeedbackEvent> accepted = new HashMap<>();
  private final Map<ProfileId, UUID> acceptedLikes = new HashMap<>();
  private final LinkedHashMap<ProfileId, ExposureState> effective = new LinkedHashMap<>();
  private final Map<ProfileId, ExposureState> latest = new HashMap<>();
  private ExposureState active;
  private long epoch;
  private long sequence;

  /**
   * Creates a new FeedbackHistory.
   */
  public FeedbackHistory() {
    this(DEFAULT_WINDOW);
  }

  /** Creates a new FeedbackHistory. */
  public FeedbackHistory(int window) {
    if (window < 1) {
      throw new IllegalArgumentException("Window must be positive");
    }
    this.window = window;
  }

  /** Performs the capture operation. */
  public boolean capture(ResolvedViewer viewer, FeedbackExposure exposure) {
    if (viewer.getViewerId().equals(exposure.candidate())
        || exposures.containsKey(exposure.id())
        || (active != null && !active.closed && active.belongsTo(viewer))) {
      return false;
    }
    if (active != null) {
      active.closed = true;
    }
    active = new ExposureState(viewer, exposure, ++sequence, epoch);
    exposures.put(exposure.id(), active);
    return true;
  }

  /** Performs the exposure operation. */
  public Optional<FeedbackExposure> exposure(ResolvedViewer viewer, UUID id) {
    ExposureState state = exposures.get(id);
    return state != null && state.belongsTo(viewer)
        ? Optional.of(state.exposure)
        : Optional.empty();
  }

  /** Performs the activeOffer operation. */
  public Optional<FeedbackExposure> activeOffer(ResolvedViewer viewer) {
    return active != null && !active.closed && active.belongsTo(viewer)
        ? Optional.of(active.exposure)
        : Optional.empty();
  }

  /** Performs the invalidateOffer operation. */
  public void invalidateOffer(ResolvedViewer viewer, UUID id) {
    activeOffer(viewer)
        .filter(offer -> offer.id().equals(id))
        .ifPresent(offer -> active.closed = true);
  }

  /**
   * Checks whether shown.
    *
   * @param id the id
   * @return the was shown
   */
  public boolean wasShown(UUID id) {
    ExposureState state = exposures.get(id);
    return state != null && state.shownAt != null;
  }

  /** Performs the authorizeDetail operation. */
  public boolean authorizeDetail(ResolvedViewer viewer, UUID id, Set<String> detailKeys) {
    ExposureState state = exposures.get(id);
    if (state == null || !state.belongsTo(viewer) || state.closed || state.shownAt == null) {
      return false;
    }
    state.detailOffer = Set.copyOf(detailKeys);
    return true;
  }

  /** Performs the replay operation. */
  public Optional<FeedbackResult> replay(ResolvedViewer viewer, FeedbackEvent event) {
    ExposureState state = exposures.get(event.exposureId);
    if (state == null || !state.belongsTo(viewer)) {
      return Optional.of(FeedbackResult.REJECTED);
    }
    FeedbackEvent prior = accepted.get(event.id);
    return prior == null
        ? Optional.empty()
        : Optional.of(
            prior.sameDelivery(event) ? FeedbackResult.DUPLICATE : FeedbackResult.REJECTED);
  }

  /** Performs the apply operation. */
  public FeedbackResult apply(ResolvedViewer viewer, FeedbackEvent event, Instant now) {
    Optional<FeedbackResult> replay = replay(viewer, event);
    if (replay.isPresent()) {
      return replay.get();
    }
    ExposureState state = exposures.get(event.exposureId);
    if (state.closed
        || event.sequence <= state.lastSequence
        || (state.lastAt != null && now.isBefore(state.lastAt))) {
      return FeedbackResult.REJECTED;
    }
    if (event.type != FeedbackEvent.Type.PREVIEW_SHOWN
        && event.type != FeedbackEvent.Type.CLOSE
        && state.shownAt == null) {
      return FeedbackResult.REJECTED;
    }
    if (event.target != null && !state.evidence().contains(event.target)) {
      return FeedbackResult.REJECTED;
    }
    if (event.type == FeedbackEvent.Type.LIKE
        && acceptedLikes.containsKey(state.exposure.candidate())) {
      return FeedbackResult.REJECTED;
    }
    if (!validViewTime(state, event, now)) {
      return FeedbackResult.REJECTED;
    }

    boolean changedLearning = false;
    switch (event.type) {
      case PREVIEW_SHOWN:
        if (state.shownAt != null || !state.exposure.previewKeys().containsAll(event.shown)) {
          return FeedbackResult.REJECTED;
        }
        state.preview = event.shown;
        state.shownAt = now;
        break;
      case OPEN:
        if (state.detailOffer == null || !state.detailOffer.containsAll(event.shown)) {
          return FeedbackResult.REJECTED;
        }
        Set<String> newlyShown = new HashSet<>(event.shown);
        newlyShown.removeAll(state.detail);
        if (state.openedAt == null) {
          state.openedAt = now;
          changedLearning = true;
        }
        if (!newlyShown.isEmpty()) {
          newlyShown.addAll(state.detail);
          state.detail = Set.copyOf(newlyShown);
          changedLearning = true;
        }
        state.detailOffer = null;
        break;
      case ACTIVE_VIEW:
        break;
      case CLOSE:
        state.acceptedClose = true;
        state.closed = true;
        break;
      default:
        acceptReaction(state, event);
        changedLearning = true;
        break;
    }
    remember(state, event, now, changedLearning);
    return FeedbackResult.APPLIED;
  }

  /** Performs the replayAcceptedLike operation. */
  public FeedbackResult replayAcceptedLike(BackendAcceptedLike like) {
    FeedbackEvent event = like.event();
    ExposureState state = exposures.get(event.exposureId);
    if (!matchesShownExposure(state, like.viewer(), like.candidate(), like.acceptedAt())) {
      return FeedbackResult.REJECTED;
    }
    FeedbackEvent prior = accepted.get(event.id);
    if (prior != null) {
      boolean sameTime =
          state.backendAcceptedAt == null || state.backendAcceptedAt.equals(like.acceptedAt());
      return prior.sameDelivery(event) && sameTime
          ? FeedbackResult.DUPLICATE
          : FeedbackResult.REJECTED;
    }
    // A retired offer still has its shown evidence. An accepted terminal action cannot be
    // overwritten.
    Instant acceptedAt = like.acceptedAt();
    if (state.reaction != null
        || state.acceptedClose
        || event.sequence <= state.lastSequence
        || acceptedLikes.containsKey(like.candidate())
        || acceptedAt.isBefore(state.lastAt)
        || !validViewTime(state, event, acceptedAt)) {
      return FeedbackResult.REJECTED;
    }
    state.backendAcceptedAt = acceptedAt;
    acceptReaction(state, event);
    remember(state, event, acceptedAt, true);
    return FeedbackResult.APPLIED;
  }

  /**
   * Performs the valid view time operation.
    *
   * @param state the state
   * @param event the event
   * @param at the at
   * @return the valid view time
   */
  private static boolean validViewTime(ExposureState state, FeedbackEvent event, Instant at) {
    if (event.type != FeedbackEvent.Type.ACTIVE_VIEW && event.cumulativeMillis == 0) {
      return true;
    }
    return state.openedAt != null
        && !at.isBefore(state.openedAt)
        && Duration.ofMillis(event.cumulativeMillis).compareTo(Duration.between(state.openedAt, at))
            <= 0;
  }

  /**
   * Performs the accept reaction operation.
    *
   * @param state the state
   * @param event the event
   */
  private static void acceptReaction(ExposureState state, FeedbackEvent event) {
    state.reaction = event;
    state.reactionEvidence = event.target == null ? state.evidence() : Set.of(event.target);
    state.closed = true;
  }

  /**
   * Performs the remember operation.
    *
   * @param state the state
   * @param event the event
   * @param now the now
   * @param changedLearning the changed learning
   */
  private void remember(
      ExposureState state, FeedbackEvent event, Instant now, boolean changedLearning) {
    state.viewMillis = Math.max(state.viewMillis, event.cumulativeMillis);
    state.lastSequence = event.sequence;
    state.lastAt = now;
    accepted.put(event.id, event);
    if (event.type == FeedbackEvent.Type.LIKE) {
      acceptedLikes.put(state.exposure.candidate(), event.id);
    }
    if (changedLearning) {
      updateEffective(state);
    }
  }

  /** Returns the acceptedLike. */
  public Optional<FeedbackEvent> getAcceptedLike(ProfileId candidate) {
    UUID likeId = acceptedLikes.get(candidate);
    if (likeId == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(accepted.get(likeId));
  }

  /** Performs the confirm operation. */
  public FeedbackResult confirm(BackendMatchConfirmation confirmation) {
    ExposureState state = exposures.get(confirmation.exposureId());
    if (!matchesShownExposure(
        state, confirmation.viewer(), confirmation.candidate(), confirmation.confirmedAt())) {
      return FeedbackResult.REJECTED;
    }
    FeedbackEvent like = accepted.get(confirmation.likeId());
    if (like == null) {
      return state.reaction != null
              || state.acceptedClose
              || acceptedLikes.containsKey(confirmation.candidate())
          ? FeedbackResult.REJECTED
          : FeedbackResult.PENDING;
    }
    if (like.type != FeedbackEvent.Type.LIKE
        || !like.exposureId.equals(confirmation.exposureId())
        || (state.backendAcceptedAt != null
            && confirmation.confirmedAt().isBefore(state.backendAcceptedAt))) {
      return FeedbackResult.REJECTED;
    }
    if (state.confirmation != null) {
      return state.confirmation.sameDelivery(confirmation)
          ? FeedbackResult.DUPLICATE
          : FeedbackResult.REJECTED;
    }
    state.confirmation = confirmation;
    // A delayed match upgrades the effective state by reference, without reactivating or refreshing
    // its slot.
    return FeedbackResult.APPLIED;
  }

  /**
   * Performs the matches shown exposure operation.
    *
   * @param state the state
   * @param viewer the viewer
   * @param candidate the candidate
   * @param at the at
   * @return the matches shown exposure
   */
  private static boolean matchesShownExposure(
      ExposureState state, ProfileId viewer, ProfileId candidate, Instant at) {
    return state != null
        && state.owner.getViewerId().equals(viewer)
        && state.exposure.candidate().equals(candidate)
        && state.shownAt != null
        && !at.isBefore(state.shownAt);
  }

  /** Performs the resetLearning operation. */
  public void resetLearning() {
    epoch++;
    latest.clear();
    effective.clear();
  }

  /**
   * Updates effective.
    *
   * @param state the state
   */
  private void updateEffective(ExposureState state) {
    if (state.epoch != epoch) {
      return;
    }
    ProfileId candidate = state.exposure.candidate();
    ExposureState prior = latest.get(candidate);
    if (prior != null
        && prior != state
        && ((state.reaction == null && prior.reaction != null)
            || (state.sequence < prior.sequence
                && (state.reaction == null || prior.reaction != null)))) {
      return;
    }
    if (prior == state && !effective.containsKey(candidate)) {
      return;
    }
    latest.put(candidate, state);
    effective.remove(candidate);
    effective.put(candidate, state);
    if (effective.size() > window) {
      effective.remove(effective.keySet().iterator().next());
    }
  }

  /** Performs the affinities operation. */
  public Map<String, Double> affinities() {
    Map<String, Double> result = new HashMap<>();
    for (ExposureState state : new TreeMap<>(effective).values()) {
      Set<String> features =
          new TreeSet<>(state.reaction == null ? state.evidence() : state.reactionEvidence);
      features.removeIf(key -> !DiscoveryFeatures.learns(key));
      if (features.isEmpty()) {
        continue;
      }
      double share = state.magnitude() / features.size();
      for (String feature : features) {
        result.merge(feature, share, Double::sum);
      }
    }
    return Map.copyOf(result);
  }

  /** Performs the metrics operation. */
  public EngagementMetrics metrics(Instant now) {
    long impressions = 0;
    long firstOpens = 0;
    long activeMillis = 0;
    long likes = 0;
    long dislikes = 0;
    long matches = 0;
    long mature = 0;
    long matureMatches = 0;
    Set<UUID> sessions = new HashSet<>();
    for (ExposureState state : exposures.values()) {
      if (state.shownAt == null) {
        continue;
      }
      impressions++;
      sessions.add(state.owner.getDiscoverySessionId());
      if (state.openedAt != null) {
        firstOpens++;
      }
      activeMillis += state.viewMillis;
      if (state.reaction != null && state.reaction.type == FeedbackEvent.Type.LIKE) {
        likes++;
      }
      if (state.reaction != null && state.reaction.type == FeedbackEvent.Type.DISLIKE) {
        dislikes++;
      }
      if (state.confirmation != null) {
        matches++;
      }
      if (state.mature(now)) {
        mature++;
        if (state.confirmation != null
            && !state.confirmation.confirmedAt().isAfter(state.shownAt.plus(FOLLOW_UP))) {
          matureMatches++;
        }
      }
    }
    return new EngagementMetrics(
        impressions,
        firstOpens,
        activeMillis,
        likes,
        dislikes,
        matches,
        mature,
        matureMatches,
        sessions.size());
  }

  private static final class ExposureState {
    private final ResolvedViewer owner;
    private final FeedbackExposure exposure;
    private final long sequence;
    private final long epoch;
    private Set<String> preview = Set.of();
    private Set<String> detail = Set.of();
    private Set<String> detailOffer;
    private Set<String> reactionEvidence = Set.of();
    private Instant shownAt;
    private Instant openedAt;
    private Instant lastAt;
    private Instant backendAcceptedAt;
    private long viewMillis;
    private long lastSequence;
    private FeedbackEvent reaction;
    private BackendMatchConfirmation confirmation;
    private boolean closed;
    private boolean acceptedClose;

    /**
     * Performs the exposure state operation.
      *
     * @param owner the owner
     * @param exposure the exposure
     * @param sequence the sequence
     * @param epoch the epoch
     * @return the exposure state
     */
    private ExposureState(
        ResolvedViewer owner, FeedbackExposure exposure, long sequence, long epoch) {
      this.owner = owner;
      this.exposure = exposure;
      this.sequence = sequence;
      this.epoch = epoch;
    }

    /**
     * Performs the belongs to operation.
      *
     * @param viewer the viewer
     * @return the belongs to
     */
    private boolean belongsTo(ResolvedViewer viewer) {
      return owner.getViewerId().equals(viewer.getViewerId())
          && owner.getLoginSessionId().equals(viewer.getLoginSessionId())
          && owner.getDiscoverySessionId().equals(viewer.getDiscoverySessionId());
    }

    /**
     * Performs the evidence operation.
      *
     * @return the evidence
     */
    private Set<String> evidence() {
      Set<String> keys = new TreeSet<>(preview);
      keys.addAll(detail);
      return Collections.unmodifiableSet(keys);
    }

    /**
     * Performs the magnitude operation.
      *
     * @return the magnitude
     */
    private double magnitude() {
      if (reaction == null) {
        return 0.05;
      }
      return confirmation == null ? REACTION_BUDGET.get(reaction.type) : 0.70;
    }

    /**
     * Performs the mature operation.
      *
     * @param now the now
     * @return the mature
     */
    private boolean mature(Instant now) {
      return shownAt != null && !shownAt.plus(FOLLOW_UP).isAfter(now);
    }
  }
}
