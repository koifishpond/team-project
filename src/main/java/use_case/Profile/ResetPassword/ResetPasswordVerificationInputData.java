package usecase.profile.resetpassword;

/** Represents ResetPasswordVerificationInputData. */
public class ResetPasswordVerificationInputData {
  private final String username;
  private final String email;

  /**
   * Creates a new ResetPasswordVerificationInputData.
    *
   * @param username the username
   * @param email the email
   */
  public ResetPasswordVerificationInputData(String username, String email) {
    this.username = username;
    this.email = email;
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
}
