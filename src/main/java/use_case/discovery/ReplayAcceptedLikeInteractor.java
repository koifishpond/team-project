package usecase.discovery;

import java.util.Objects;

/** Bound to the backend driver, never to the Explore Controller. */
public final class ReplayAcceptedLikeInteractor {
  private final AcceptedLikeDataAccessInterface acceptedLikes;

  /**
   * Creates a new ReplayAcceptedLikeInteractor.
    *
   * @param acceptedLikes the accepted likes
   */
  public ReplayAcceptedLikeInteractor(AcceptedLikeDataAccessInterface acceptedLikes) {
    this.acceptedLikes = Objects.requireNonNull(acceptedLikes);
  }

  /** Performs the execute operation. */
  public FeedbackResult execute(BackendAcceptedLike accepted) {
    try {
      return acceptedLikes.replayAcceptedLike(Objects.requireNonNull(accepted));
    } catch (DataAccessException failure) {
      return FeedbackResult.RETRYABLE_FAILURE;
    }
  }
}
