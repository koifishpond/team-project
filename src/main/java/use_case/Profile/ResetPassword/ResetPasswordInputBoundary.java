package usecase.profile.resetpassword;

/** Defines the ResetPasswordInputBoundary contract. */
public interface ResetPasswordInputBoundary {
  /**
   * Performs the verify account operation.
    *
   * @param inputData the input data
   */
  void verifyAccount(ResetPasswordVerificationInputData inputData);

  /**
   * Resets password.
    *
   * @param inputData the input data
   */
  void resetPassword(ResetPasswordInputData inputData);
}
