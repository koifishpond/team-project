package usecase.profile.login;

/** Defines the LoginOutputBoundary contract. */
public interface LoginOutputBoundary {
  /**
   * Prepares the view for success view.
    *
   * @param outputData the output data
   */
  void prepareSuccessView(LoginOutputData outputData);

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  void prepareFailView(String errorMessage);
}
