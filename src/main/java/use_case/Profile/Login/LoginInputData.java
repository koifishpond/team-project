package usecase.profile.login;

/** Represents LoginInputData. */
public class LoginInputData {
  private final String username;
  private final String password;

  /**
   * Creates a new LoginInputData.
    *
   * @param username the username
   * @param password the password
   */
  public LoginInputData(String username, String password) {
    this.username = username;
    this.password = password;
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
   * Returns the password.
    *
   * @return the password
   */
  public String getPassword() {
    return password;
  }
}
