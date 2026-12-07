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

  public int getCurrentUserId() {
    return currentUserId;
  }

  public int getPartnerUserId() {
    return partnerUserId;
  }

  public String getCurrentUsername() {
    return currentUsername;
  }

  public String getPartnerUsername() {
    return partnerUsername;
  }

  public List<ChatMessageData> getMessages() {
    return messages;
  }
}
