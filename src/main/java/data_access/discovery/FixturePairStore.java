package dataaccess.discovery;

import entity.matchmaking.PairState;
import entity.matchmaking.ProfileId;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import usecase.discovery.FeedbackEvent;
import usecase.discovery.ResolvedViewer;

/** Accessed under the enclosing fixture transaction. Permanent facts never use session IDs. */
final class FixturePairStore {
  private final Map<List<ProfileId>, PairState> baseline = new HashMap<>();
  private final Set<List<ProfileId>> likes = new HashSet<>();
  private final Set<List<ProfileId>> dislikes = new HashSet<>();
  private final Set<List<ProfileId>> matches = new HashSet<>();
  private final Set<List<Object>> seededSuppression = new HashSet<>();
  private final Set<List<Object>> acceptedSuppression = new HashSet<>();

  /**
   * Performs seed.
   *
   * @param state the state value
   */
  void seed(ResolvedViewer viewer, ProfileId candidate, PairState state) {
    baseline.put(
        directed(viewer.getViewerId(), candidate),
        new PairState(
            state.viewerBlockedCandidate(),
            state.candidateBlockedViewer(),
            state.viewerLikedCandidate(),
            state.matched(),
            state.viewerDislikedCandidate(),
            state.viewerReportedCandidate(),
            false));
    List<Object> session = sessionPair(viewer, candidate);
    if (state.suppressedInCurrentSession()) {
      seededSuppression.add(session);
    } else {
      seededSuppression.remove(session);
    }
  }

  /**
   * Performs read.
   *
   * @param candidate the candidate value
   * @return the requested value
   */
  Optional<PairState> read(ResolvedViewer viewer, ProfileId candidate) {
    return read(viewer, candidate, false);
  }

  /**
   * Performs read.
   *
   * @param allowMissingBaseline the allow missing baseline value
   * @return the requested value
   */
  Optional<PairState> read(
      ResolvedViewer viewer, ProfileId candidate, boolean allowMissingBaseline) {
    List<ProfileId> key = directed(viewer.getViewerId(), candidate);
    List<ProfileId> reverse = directed(candidate, viewer.getViewerId());
    PairState local = baseline.get(key);
    PairState remote = baseline.get(reverse);
    if (local == null && remote == null && !allowMissingBaseline) {
      return Optional.empty();
    }
    if (local == null) {
      local = PairState.clear();
    }
    if (remote == null) {
      remote = PairState.clear();
    }
    List<Object> session = sessionPair(viewer, candidate);
    return Optional.of(
        new PairState(
            local.viewerBlockedCandidate() || remote.candidateBlockedViewer(),
            local.candidateBlockedViewer() || remote.viewerBlockedCandidate(),
            local.viewerLikedCandidate() || likes.contains(key),
            local.matched()
                || remote.matched()
                || matches.contains(unordered(viewer.getViewerId(), candidate)),
            local.viewerDislikedCandidate() || dislikes.contains(key),
            local.viewerReportedCandidate(),
            seededSuppression.contains(session) || acceptedSuppression.contains(session)));
  }

  /**
   * Performs apply.
   *
   * @param action the action value
   */
  void apply(ResolvedViewer viewer, ProfileId candidate, FeedbackEvent.Type action) {
    List<ProfileId> key = directed(viewer.getViewerId(), candidate);
    switch (action) {
      case LIKE:
        like(viewer.getViewerId(), candidate);
        break;
      case DISLIKE:
        dislikes.add(key);
        break;
      case SWIPE:
      case RECOMMEND_LESS:
      case CLOSE:
        acceptedSuppression.add(sessionPair(viewer, candidate));
        break;
      default:
        break;
    }
  }

  /**
   * Performs like.
   *
   * @param candidate the candidate value
   */
  void like(ProfileId viewer, ProfileId candidate) {
    likes.add(directed(viewer, candidate));
  }

  /**
   * Performs restore.
   *
   * @param savedLikes the saved likes value
   * @param savedDislikes the saved dislikes value
   */
  void restore(Set<List<Integer>> savedLikes, Set<List<Integer>> savedDislikes) {
    for (List<Integer> pair : savedLikes) {
      likes.add(toIds(pair));
    }
    for (List<Integer> pair : savedDislikes) {
      dislikes.add(toIds(pair));
    }
  }

  Set<List<Integer>> likeIds() {
    return toValues(likes);
  }

  Set<List<Integer>> dislikeIds() {
    return toValues(dislikes);
  }

  /**
   * Performs to ids.
   *
   * @param pair the pair value
   * @return the requested value
   */
  private static List<ProfileId> toIds(List<Integer> pair) {
    return List.of(new ProfileId(pair.get(0)), new ProfileId(pair.get(1)));
  }

  /**
   * Performs to values.
   *
   * @param pairs the pairs value
   * @return the requested value
   */
  private static Set<List<Integer>> toValues(Set<List<ProfileId>> pairs) {
    Set<List<Integer>> result = new LinkedHashSet<>();
    for (List<ProfileId> pair : pairs) {
      result.add(List.of(pair.get(0).getValue(), pair.get(1).getValue()));
    }
    return result;
  }

  /**
   * Returns the liked.
   *
   * @param candidate the candidate value
   * @return the requested value
   */
  boolean hasLiked(ProfileId viewer, ProfileId candidate) {
    return likes.contains(directed(viewer, candidate));
  }

  /**
   * Performs match.
   *
   * @param b the b value
   */
  void match(ProfileId a, ProfileId b) {
    matches.add(unordered(a, b));
  }

  static List<ProfileId> unordered(ProfileId a, ProfileId b) {
    return a.compareTo(b) < 0 ? List.of(a, b) : List.of(b, a);
  }

  /**
   * Performs directed.
   *
   * @param b the b value
   * @return the requested value
   */
  private static List<ProfileId> directed(ProfileId a, ProfileId b) {
    return List.of(a, b);
  }

  /**
   * Performs session pair.
   *
   * @param candidate the candidate value
   * @return the requested value
   */
  private static List<Object> sessionPair(ResolvedViewer viewer, ProfileId candidate) {
    return List.of(viewer.getViewerId(), candidate, viewer.getDiscoverySessionId());
  }
}
