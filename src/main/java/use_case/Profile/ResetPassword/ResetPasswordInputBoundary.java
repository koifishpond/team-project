package usecase.profile.resetpassword;

/** Defines the ResetPasswordInputBoundary contract. */
public interface ResetPasswordInputBoundary {
  void verifyAccount(ResetPasswordVerificationInputData inputData);

  void resetPassword(ResetPasswordInputData inputData);
}
