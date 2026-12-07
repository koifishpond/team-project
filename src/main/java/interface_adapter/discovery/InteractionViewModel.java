package interfaceadapter.discovery;

import java.util.Optional;
import java.util.UUID;
import usecase.discovery.InteractionOutputData;

/** Public receipt and a message suitable for the headless view. */
public final class InteractionViewModel {
  private final UUID eventId;
  private final UUID exposureId;
  private final InteractionOutputData.Status status;
  private final Optional<InteractionOutputData.Rejection> rejection;
  private final String message;

  /**
   * Creates a new InteractionViewModel.
    *
   * @param output the output
   * @param message the message
   */
  InteractionViewModel(InteractionOutputData output, String message) {
    eventId = output.getEventId();
    exposureId = output.getExposureId();
    status = output.getStatus();
    rejection = output.getRejection();
    this.message = message;
  }

  /**
   * Returns the event id.
    *
   * @return the event id
   */
  public UUID getEventId() {
    return eventId;
  }

  /**
   * Returns the exposure id.
    *
   * @return the exposure id
   */
  public UUID getExposureId() {
    return exposureId;
  }

  public InteractionOutputData.Status getStatus() {
    return status;
  }

  public Optional<InteractionOutputData.Rejection> getRejection() {
    return rejection;
  }

  /**
   * Returns the message.
    *
   * @return the message
   */
  public String getMessage() {
    return message;
  }
}
