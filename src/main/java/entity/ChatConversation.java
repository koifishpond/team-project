package entity;

import java.time.LocalDateTime;

/** Represents ChatConversation. */
public class ChatConversation {
  private final int firstUserId;
  private final int secondUserId;
  private final TextHistoryList history = new TextHistoryList();

  /** Creates a new ChatConversation. */
  public ChatConversation(int firstUserId, int secondUserId) {
    if (firstUserId == secondUserId) {
      throw new IllegalArgumentException("A conversation requires two different users.");
    }
    this.firstUserId = Math.min(firstUserId, secondUserId);
    this.secondUserId = Math.max(firstUserId, secondUserId);
  }

  public int getFirstUserId() {
    return firstUserId;
  }

  public int getSecondUserId() {
    return secondUserId;
  }

  public TextHistoryList getHistory() {
    return history;
  }

  public boolean containsUser(int userId) {
    return firstUserId == userId || secondUserId == userId;
  }

  /** Adds the message. */
  public void addMessage(int senderUserId, String content, LocalDateTime sentTime) {
    if (!containsUser(senderUserId)) {
      throw new IllegalArgumentException("The sender is not part of this conversation.");
    }
    history.addNewTextToHistory(new Text(senderUserId == firstUserId, content, sentTime));
  }
}
