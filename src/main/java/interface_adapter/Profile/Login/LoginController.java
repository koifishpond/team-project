package interfaceadapter.profile.login;

import usecase.profile.login.LoginInputBoundary;
import usecase.profile.login.LoginInputData;

/** Represents LoginController. */
public class LoginController {
  private final LoginInputBoundary loginInputBoundary;

  public LoginController(LoginInputBoundary loginInputBoundary) {
    this.loginInputBoundary = loginInputBoundary;
  }

  public void login(String username, String password) {
    loginInputBoundary.execute(new LoginInputData(username, password));
  }
}
