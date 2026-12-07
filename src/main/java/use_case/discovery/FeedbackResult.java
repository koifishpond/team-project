package usecase.discovery;

/** Defines the available FeedbackResult values. */
public enum FeedbackResult {
  APPLIED,
  DUPLICATE,
  PENDING,
  REJECTED,
  PREVIEW_UNAVAILABLE,
  SESSION_EXPIRED,
  RETRYABLE_FAILURE
}
