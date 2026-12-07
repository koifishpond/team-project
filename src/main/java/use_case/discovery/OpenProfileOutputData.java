package usecase.discovery;

import java.util.Optional;
import java.util.UUID;

/** Represents OpenProfileOutputData. */
public final class OpenProfileOutputData {
  private final UUID requestId;
  private final UUID exposureId;
  private final OpenProfileResult result;

  /**
   * Creates a new OpenProfileOutputData.
    *
   * @param request the request
   * @param result the result
   */
  OpenProfileOutputData(OpenProfileInputData request, OpenProfileResult result) {
    requestId = request.getRequestId();
    exposureId = request.getExposureId();
    this.result = java.util.Objects.requireNonNull(result);
  }

  /**
   * Returns the request id.
    *
   * @return the request id
   */
  public UUID getRequestId() {
    return requestId;
  }

  /**
   * Returns the exposure id.
    *
   * @return the exposure id
   */
  public UUID getExposureId() {
    return exposureId;
  }

  public OpenProfileResult.Status getStatus() {
    return result.getStatus();
  }

  /**
   * Returns the detail.
    *
   * @return the detail
   */
  public Optional<PublicProfileDetailData> getDetail() {
    return result.getDetail();
  }
}
