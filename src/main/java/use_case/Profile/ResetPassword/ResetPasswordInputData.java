package usecase.profile.resetpassword;

/** Represents ResetPasswordInputData. */
public class ResetPasswordInputData {
  private final String username;
  private final String email;
  private final String newPassword;

  /** Creates a new ResetPasswordInputData. */
  public ResetPasswordInputData(String username, String email, String newPassword) {
    this.username = username;
    this.email = email;
    this.newPassword = newPassword;
  }

  /**
   * Returns the username.
    *
   * @return the username
   */
  public String getUsername() {
    return username;
  }

  /**
   * Returns the email.
    *
   * @return the email
   */
  public String getEmail() {
    return email;
  }

  /**
   * Returns the new password.
    *
   * @return the new password
   */
  public String getNewPassword() {
    return newPassword;
  }
}
