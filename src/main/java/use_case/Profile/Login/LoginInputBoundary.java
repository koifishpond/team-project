package usecase.profile.login;

/** Defines the LoginInputBoundary contract. */
public interface LoginInputBoundary {
  /**
   * Performs the execute operation.
    *
   * @param inputData the input data
   */
  void execute(LoginInputData inputData);
}
