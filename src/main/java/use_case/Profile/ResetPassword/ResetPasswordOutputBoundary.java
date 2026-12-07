package usecase.profile.resetpassword;

/** Defines the ResetPasswordOutputBoundary contract. */
public interface ResetPasswordOutputBoundary {
  void prepareNewPasswordView();

  void prepareSuccessView();

  void prepareFailView(String errorMessage);
}
