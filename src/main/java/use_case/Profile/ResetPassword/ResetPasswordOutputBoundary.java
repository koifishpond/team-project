package usecase.profile.resetpassword;

/** Defines the ResetPasswordOutputBoundary contract. */
public interface ResetPasswordOutputBoundary {
  /**
   * Prepares the view for new password view.
   */
  void prepareNewPasswordView();

  /**
   * Prepares the view for success view.
   */
  void prepareSuccessView();

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  void prepareFailView(String errorMessage);
}
