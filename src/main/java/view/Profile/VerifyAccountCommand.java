package view.profile;

import interfaceadapter.profile.resetpassword.ResetPasswordController;
import java.util.function.Supplier;

/** Verifies the account details before password reset. */
public final class VerifyAccountCommand implements ProfileCommand {
  private final ResetPasswordController controller;
  private final Supplier<String> username;
  private final Supplier<String> email;

  /** Creates an account verification command using the current form values. */
  public VerifyAccountCommand(
      ResetPasswordController controller, Supplier<String> username, Supplier<String> email) {
    this.controller = controller;
    this.username = username;
    this.email = email;
  }
  /**
   * Verifies execute.
   */

  @Override
  public void execute() {
    controller.verifyAccount(username.get(), email.get());
  }
}
