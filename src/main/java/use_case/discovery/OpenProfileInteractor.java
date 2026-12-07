package usecase.discovery;

import java.util.Objects;

/** Represents OpenProfileInteractor. */
public final class OpenProfileInteractor implements OpenProfileInputBoundary {
  private final OpenProfileDataAccessInterface profiles;
  private final OpenProfileOutputBoundary output;

  /**
   * Creates a new OpenProfileInteractor.
    *
   * @param profiles the profiles
   * @param output the output
   */
  public OpenProfileInteractor(
      OpenProfileDataAccessInterface profiles, OpenProfileOutputBoundary output) {
    this.profiles = Objects.requireNonNull(profiles);
    this.output = Objects.requireNonNull(output);
  }

  /**
   * Performs the execute operation.
    *
   * @param input the input
   */
  @Override
  public void execute(OpenProfileInputData input) {
    OpenProfileResult result;
    try {
      result = profiles.authorizeDetail(input.getSessionToken(), input.getExposureId());
    } catch (DataAccessException failure) {
      result = OpenProfileResult.unavailable(OpenProfileResult.Status.RETRYABLE_FAILURE);
    }
    output.present(new OpenProfileOutputData(input, result));
  }
}
