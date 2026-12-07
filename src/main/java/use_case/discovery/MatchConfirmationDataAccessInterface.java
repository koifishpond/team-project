package usecase.discovery;

/** Atomic fixture ingestion of an already-authenticated backend message. */
public interface MatchConfirmationDataAccessInterface {
  /**
   * Performs the record match operation.
    *
   * @param confirmation the confirmation
   * @return the record match
   */
  FeedbackResult recordMatch(BackendMatchConfirmation confirmation);
}
