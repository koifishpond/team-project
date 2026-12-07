package interfaceadapter.profile.login;

import usecase.profile.login.LoginOutputBoundary;
import usecase.profile.login.LoginOutputData;

/** Represents LoginPresenter. */
public class LoginPresenter implements LoginOutputBoundary {
  private final LoginViewModel loginViewModel;
  private final LoginToken loginToken;

  /**
   * Creates a new LoginPresenter.
    *
   * @param loginViewModel the login view model
   * @param loginToken the login token
   */
  public LoginPresenter(LoginViewModel loginViewModel, LoginToken loginToken) {
    this.loginViewModel = loginViewModel;
    this.loginToken = loginToken;
  }

  /**
   * Prepares the view for success view.
    *
   * @param outputData the output data
   */
  @Override
  public void prepareSuccessView(LoginOutputData outputData) {
    loginToken.setUserId(outputData.getUserId());
    loginViewModel.setState(true, "Login successful.", outputData.getUsername());
  }

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  @Override
  public void prepareFailView(String errorMessage) {
    loginToken.clear();
    loginViewModel.setState(false, errorMessage, null);
  }
}
