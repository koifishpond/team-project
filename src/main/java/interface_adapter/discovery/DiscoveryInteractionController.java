package interfaceadapter.discovery;

import java.util.Objects;
import java.util.UUID;
import usecase.discovery.FeedbackEvent;
import usecase.discovery.InteractionInputData;
import usecase.discovery.OpenProfileInputBoundary;
import usecase.discovery.OpenProfileInputData;
import usecase.discovery.RecordInteractionInputBoundary;

/** Represents DiscoveryInteractionController. */
public final class DiscoveryInteractionController {
  private final RecordInteractionInputBoundary feedback;
  private final OpenProfileInputBoundary profiles;

  /**
   * Creates a new DiscoveryInteractionController.
    *
   * @param feedback the feedback
   * @param profiles the profiles
   */
  public DiscoveryInteractionController(
      RecordInteractionInputBoundary feedback, OpenProfileInputBoundary profiles) {
    this.feedback = Objects.requireNonNull(feedback);
    this.profiles = Objects.requireNonNull(profiles);
  }

  /**
   * Performs the interact operation.
    *
   * @param token the token
   * @param event the event
   */
  public void interact(UUID token, FeedbackEvent event) {
    feedback.execute(new InteractionInputData(token, event));
  }

  /**
   * Performs the open operation.
    *
   * @param requestId the request id
   * @param token the token
   * @param exposureId the exposure id
   */
  public void open(UUID requestId, UUID token, UUID exposureId) {
    profiles.execute(new OpenProfileInputData(requestId, token, exposureId));
  }
}
