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

  /**
   * Returns the first user id.
   *
   * @return the requested value
   */
  public int getFirstUserId() {
    return firstUserId;
  }

  /**
   * Returns the second user id.
   *
   * @return the requested value
   */
  public int getSecondUserId() {
    return secondUserId;
  }

  /**
   * Returns the history.
   *
   * @return the requested value
   */
  public TextHistoryList getHistory() {
    return history;
  }

  /**
   * Returns the user.
   *
   * @param userId the user id value
   * @return the requested value
   */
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
