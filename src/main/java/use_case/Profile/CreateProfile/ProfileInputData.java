package usecase.profile.createprofile;

/** Represents ProfileInputData. */
public class ProfileInputData {
  private final String username;
  private final String password;
  private final String email;
  private final String phoneNumber;

  /** Creates a new ProfileInputData. */
  public ProfileInputData(String username, String password, String email, String phoneNumber) {
    this.username = username;
    this.password = password;
    this.email = email;
    this.phoneNumber = phoneNumber;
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

  /**
   * Returns the email.
    *
   * @return the email
   */
  public String getEmail() {
    return email;
  }

  /**
   * Returns the phone number.
    *
   * @return the phone number
   */
  public String getPhoneNumber() {
    return phoneNumber;
  }
}
