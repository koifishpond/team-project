package usecase.discovery;

import java.util.UUID;

/** Defines the FeedbackDataAccessInterface contract. */
public interface FeedbackDataAccessInterface {
  /** Atomically check the session/exposure, deduplicate and update learned state. */
  FeedbackResult applyFeedback(UUID sessionToken, FeedbackEvent event);
}
