package usecase.profile.login;

/** Represents LoginOutputData. */
public class LoginOutputData {
  private final String username;
  private final int userId;

  /**
   * Creates a new LoginOutputData.
    *
   * @param username the username
   * @param userId the user id
   */
  public LoginOutputData(String username, int userId) {
    this.username = username;
    this.userId = userId;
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
   * Returns the user id.
    *
   * @return the user id
   */
  public int getUserId() {
    return userId;
  }
}
