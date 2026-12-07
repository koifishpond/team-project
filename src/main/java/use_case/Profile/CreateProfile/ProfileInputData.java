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

  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }

  public String getEmail() {
    return email;
  }

  public String getPhoneNumber() {
    return phoneNumber;
  }
}
