package interfaceadapter.profile.resetpassword;

import usecase.profile.resetpassword.ResetPasswordOutputBoundary;

/** Represents ResetPasswordPresenter. */
public class ResetPasswordPresenter implements ResetPasswordOutputBoundary {
  private final ResetPasswordViewModel viewModel;

  /**
   * Creates a new ResetPasswordPresenter.
    *
   * @param viewModel the view model
   */
  public ResetPasswordPresenter(ResetPasswordViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /**
   * Prepares the view for new password view.
   */
  @Override
  public void prepareNewPasswordView() {
    viewModel.showNewPasswordStep();
  }

  /**
   * Prepares the view for success view.
   */
  @Override
  public void prepareSuccessView() {
    viewModel.complete("Password reset successfully. Please log in.");
  }

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.showMessage(errorMessage);
  }
}
