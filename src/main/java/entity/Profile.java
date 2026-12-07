package entity;

/** Represents Profile. */
public class Profile {
  private final String username;
  private String password;
  private String email;
  private String phoneNumber;
  private static int nextUserId = 100000000;
  private final int userId;

  /**
   * Creates a new Profile instance.
   *
   * @param phoneNumber the phone number value
   */
  public Profile(String username, String password, String email, String phoneNumber) {
    this(username, password, email, phoneNumber, nextGeneratedUserId(), true);
  }

  /**
   * Creates a new Profile instance.
   *
   * @param userId the user id value
   */
  public Profile(String username, String password, String email, String phoneNumber, int userId) {
    this(username, password, email, phoneNumber, userId, false);
  }

  /**
   * Creates a new Profile instance.
   *
   * @param generatedId the generated id value
   */
  private Profile(
      String username,
      String password,
      String email,
      String phoneNumber,
      int userId,
      boolean generatedId) {
    if (userId < 100000000 || userId > 999999999) {
      throw new InvalidUserIdentifierException();
    }
    if (!generatedId) {
      reserveUserId(userId);
    }

    this.username = username;
    this.password = password;
    this.email = email;
    this.phoneNumber = phoneNumber;
    this.userId = userId;
  }

  /**
   * Performs next generated user id.
   *
   * @return the requested value
   */
  private static int nextGeneratedUserId() {
    if (nextUserId > 999999999) {
      throw new InvalidUserIdentifierException();
    }
    return nextUserId++;
  }

  /**
   * Performs reserve user id.
   *
   * @param userId the user id value
   */
  private static void reserveUserId(int userId) {
    if (userId < nextUserId) {
      throw new InvalidUserIdentifierException();
    }
    nextUserId = userId + 1;
  }

  // Bypasses the NextUserID detection as profile was exported from a unorder hasmap and there was
  // no effiecient way to get the next user id. This method is used for restoring profiles from a
  // database.
  /** Performs the restore operation. */
  public static Profile restore(
      String username, String password, String email, String phoneNumber, int userId) {
    Profile profile = new Profile(username, password, email, phoneNumber, userId, true);
    nextUserId = Math.max(nextUserId, userId + 1);
    return profile;
  }

  /**
   * Returns the username.
   *
   * @return the requested value
   */
  public String getUsername() {
    return username;
  }

  /**
   * Returns the password.
   *
   * @return the requested value
   */
  public String getPassword() {
    return password;
  }

  /**
   * Returns the email.
   *
   * @return the requested value
   */
  public String getEmail() {
    return email;
  }

  /**
   * Returns the phone number.
   *
   * @return the requested value
   */
  public String getPhoneNumber() {
    return phoneNumber;
  }

  /**
   * Returns the user id.
   *
   * @return the requested value
   */
  public int getUserId() {
    return userId;
  }

  /**
   * Sets the new email.
   *
   * @param newEmail the new email value
   */
  public void setNewEmail(String newEmail) {
    this.email = newEmail;
  }

  /**
   * Sets the new password.
   *
   * @param newPassword the new password value
   */
  public void setNewPassword(String newPassword) {
    this.password = newPassword;
  }

  /**
   * Sets the new phone number.
   *
   * @param newPhoneNumber the new phone number value
   */
  public void setNewPhoneNumber(String newPhoneNumber) {
    this.phoneNumber = newPhoneNumber;
  }
}
