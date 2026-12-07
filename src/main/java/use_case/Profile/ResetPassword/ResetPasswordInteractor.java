package usecase.profile.resetpassword;

import entity.Profile;
import usecase.profile.ProfileDataAccessInterface;

/** Represents ResetPasswordInteractor. */
public class ResetPasswordInteractor implements ResetPasswordInputBoundary {
  private static final String INVALID_ACCOUNT_MESSAGE = "Could not verify username and email.";

  private final ProfileDataAccessInterface profileDataAccess;
  private final ResetPasswordOutputBoundary outputBoundary;

  /**
   * Creates a new ResetPasswordInteractor.
    *
   * @param profileDataAccess the profile data access
   * @param outputBoundary the output boundary
   */
  public ResetPasswordInteractor(
      ProfileDataAccessInterface profileDataAccess, ResetPasswordOutputBoundary outputBoundary) {
    this.profileDataAccess = profileDataAccess;
    this.outputBoundary = outputBoundary;
  }

  /**
   * Performs the verify account operation.
    *
   * @param inputData the input data
   */
  @Override
  public void verifyAccount(ResetPasswordVerificationInputData inputData) {
    if (findVerifiedProfile(inputData.getUsername(), inputData.getEmail()) == null) {
      outputBoundary.prepareFailView(INVALID_ACCOUNT_MESSAGE);
      return;
    }
    outputBoundary.prepareNewPasswordView();
  }

  /**
   * Resets password.
    *
   * @param inputData the input data
   */
  @Override
  public void resetPassword(ResetPasswordInputData inputData) {
    String newPassword = inputData.getNewPassword();
    if (newPassword == null || newPassword.trim().isEmpty()) {
      outputBoundary.prepareFailView("Password cannot be empty.");
      return;
    }

    Profile profile = findVerifiedProfile(inputData.getUsername(), inputData.getEmail());
    if (profile == null) {
      outputBoundary.prepareFailView(INVALID_ACCOUNT_MESSAGE);
      return;
    }

    profile.setNewPassword(newPassword);
    profileDataAccess.saveProfile(profile);
    outputBoundary.prepareSuccessView();
  }

  /**
   * Performs the find verified profile operation.
    *
   * @param username the username
   * @param email the email
   * @return the find verified profile
   */
  private Profile findVerifiedProfile(String username, String email) {
    if (username == null || username.trim().isEmpty() || email == null || email.trim().isEmpty()) {
      return null;
    }

    Profile profile = profileDataAccess.getProfile(username);
    if (profile == null || profile.getEmail() == null) {
      return null;
    }
    return profile.getEmail().trim().equalsIgnoreCase(email.trim()) ? profile : null;
  }
}
