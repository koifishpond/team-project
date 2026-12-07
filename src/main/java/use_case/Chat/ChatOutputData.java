package usecase.chat;

import java.util.List;

/** Represents ChatOutputData. */
public class ChatOutputData {
  private final int currentUserId;
  private final int partnerUserId;
  private final String currentUsername;
  private final String partnerUsername;
  private final List<ChatMessageData> messages;

  /** Creates a new ChatOutputData. */
  public ChatOutputData(
      int currentUserId,
      int partnerUserId,
      String currentUsername,
      String partnerUsername,
      List<ChatMessageData> messages) {
    this.currentUserId = currentUserId;
    this.partnerUserId = partnerUserId;
    this.currentUsername = currentUsername;
    this.partnerUsername = partnerUsername;
    this.messages = messages;
  }

  /**
   * Returns the current user id.
    *
   * @return the current user id
   */
  public int getCurrentUserId() {
    return currentUserId;
  }

  /**
   * Returns the partner user id.
    *
   * @return the partner user id
   */
  public int getPartnerUserId() {
    return partnerUserId;
  }

  /**
   * Returns the current username.
    *
   * @return the current username
   */
  public String getCurrentUsername() {
    return currentUsername;
  }

  /**
   * Returns the partner username.
    *
   * @return the partner username
   */
  public String getPartnerUsername() {
    return partnerUsername;
  }

  /**
   * Returns the messages.
    *
   * @return the messages
   */
  public List<ChatMessageData> getMessages() {
    return messages;
  }
}
