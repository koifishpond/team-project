package view.profile;

import interfaceadapter.profile.login.LoginController;
import java.util.function.Supplier;

/** Submits the current login credentials. */
public final class LoginCommand implements ProfileCommand {
  private final LoginController controller;
  private final Supplier<String> username;
  private final Supplier<String> password;

  /** Creates a login command using the current form values. */
  public LoginCommand(
      LoginController controller, Supplier<String> username, Supplier<String> password) {
    this.controller = controller;
    this.username = username;
    this.password = password;
  }
  /**
   * Verifies execute.
   */

  @Override
  public void execute() {
    controller.login(username.get(), password.get());
  }
}
