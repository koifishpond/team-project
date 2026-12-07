package usecase.chat;

/** Represents ChatParticipantData. */
public class ChatParticipantData {
  private final int userId;
  private final String username;

  /**
   * Creates a new ChatParticipantData.
    *
   * @param userId the user id
   * @param username the username
   */
  public ChatParticipantData(int userId, String username) {
    this.userId = userId;
    this.username = username;
  }

  /**
   * Returns the user id.
    *
   * @return the user id
   */
  public int getUserId() {
    return userId;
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
   * Returns a string representation of this object.
    *
   * @return the to string
   */
  @Override
  public String toString() {
    return username;
  }
}
