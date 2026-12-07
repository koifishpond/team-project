package interfaceadapter.profile.resetpassword;

import usecase.profile.resetpassword.ResetPasswordInputBoundary;
import usecase.profile.resetpassword.ResetPasswordInputData;
import usecase.profile.resetpassword.ResetPasswordVerificationInputData;

/** Represents ResetPasswordController. */
public class ResetPasswordController {
  private final ResetPasswordInputBoundary inputBoundary;

  public ResetPasswordController(ResetPasswordInputBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  public void verifyAccount(String username, String email) {
    inputBoundary.verifyAccount(new ResetPasswordVerificationInputData(username, email));
  }

  public void resetPassword(String username, String email, String newPassword) {
    inputBoundary.resetPassword(new ResetPasswordInputData(username, email, newPassword));
  }
}
