package usecase.discovery;

/** Backend-only transaction for replay of an already-authenticated acceptance. */
public interface AcceptedLikeDataAccessInterface {
  /**
   * Performs the replay accepted like operation.
    *
   * @param accepted the accepted
   * @return the replay accepted like
   */
  FeedbackResult replayAcceptedLike(BackendAcceptedLike accepted);
}
