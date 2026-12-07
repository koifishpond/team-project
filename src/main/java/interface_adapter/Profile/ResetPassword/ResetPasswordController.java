package interfaceadapter.profile.resetpassword;

import usecase.profile.resetpassword.ResetPasswordInputBoundary;
import usecase.profile.resetpassword.ResetPasswordInputData;
import usecase.profile.resetpassword.ResetPasswordVerificationInputData;

/** Represents ResetPasswordController. */
public class ResetPasswordController {
  private final ResetPasswordInputBoundary inputBoundary;

  /**
   * Creates a new ResetPasswordController.
    *
   * @param inputBoundary the input boundary
   */
  public ResetPasswordController(ResetPasswordInputBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  /**
   * Performs the verify account operation.
    *
   * @param username the username
   * @param email the email
   */
  public void verifyAccount(String username, String email) {
    inputBoundary.verifyAccount(new ResetPasswordVerificationInputData(username, email));
  }

  /**
   * Resets password.
    *
   * @param username the username
   * @param email the email
   * @param newPassword the new password
   */
  public void resetPassword(String username, String email, String newPassword) {
    inputBoundary.resetPassword(new ResetPasswordInputData(username, email, newPassword));
  }
}
