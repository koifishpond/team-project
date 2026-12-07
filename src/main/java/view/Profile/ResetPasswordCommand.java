package view.profile;

import interfaceadapter.profile.resetpassword.ResetPasswordController;
import java.util.function.Supplier;

/** Submits a new password for a verified account. */
public final class ResetPasswordCommand implements ProfileCommand {
  private final ResetPasswordController controller;
  private final Supplier<String> username;
  private final Supplier<String> email;
  private final Supplier<String> newPassword;

  /** Creates a password reset command using the current form values. */
  public ResetPasswordCommand(
      ResetPasswordController controller,
      Supplier<String> username,
      Supplier<String> email,
      Supplier<String> newPassword) {
    this.controller = controller;
    this.username = username;
    this.email = email;
    this.newPassword = newPassword;
  }
  /**
   * Verifies execute.
   */

  @Override
  public void execute() {
    controller.resetPassword(username.get(), email.get(), newPassword.get());
  }
}
