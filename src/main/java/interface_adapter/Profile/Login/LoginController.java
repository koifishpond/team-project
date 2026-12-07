package interfaceadapter.profile.login;

import usecase.profile.login.LoginInputBoundary;
import usecase.profile.login.LoginInputData;

/** Represents LoginController. */
public class LoginController {
  private final LoginInputBoundary loginInputBoundary;

  /**
   * Creates a new LoginController.
    *
   * @param loginInputBoundary the login input boundary
   */
  public LoginController(LoginInputBoundary loginInputBoundary) {
    this.loginInputBoundary = loginInputBoundary;
  }

  /**
   * Performs the login operation.
    *
   * @param username the username
   * @param password the password
   */
  public void login(String username, String password) {
    loginInputBoundary.execute(new LoginInputData(username, password));
  }
}
