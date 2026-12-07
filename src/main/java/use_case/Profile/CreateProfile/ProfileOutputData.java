package usecase.profile.createprofile;

/** Represents ProfileOutputData. */
public class ProfileOutputData {
  private final boolean success;
  private final String message;
  private final String username;

  /** Creates a new ProfileOutputData. */
  public ProfileOutputData(boolean success, String message, String username) {
    this.success = success;
    this.message = message;
    this.username = username;
  }

  /**
   * Checks whether success.
    *
   * @return the is success
   */
  public boolean isSuccess() {
    return success;
  }

  /**
   * Returns the message.
    *
   * @return the message
   */
  public String getMessage() {
    return message;
  }

  /**
   * Returns the username.
    *
   * @return the username
   */
  public String getUsername() {
    return username;
  }
}
