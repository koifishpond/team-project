package usecase.chat;

import java.time.LocalDateTime;

/** Represents ChatMessageData. */
public class ChatMessageData {
  private final boolean sentByCurrentUser;
  private final String content;
  private final LocalDateTime sentTime;

  /** Creates a new ChatMessageData. */
  public ChatMessageData(boolean sentByCurrentUser, String content, LocalDateTime sentTime) {
    this.sentByCurrentUser = sentByCurrentUser;
    this.content = content;
    this.sentTime = sentTime;
  }

  /**
   * Checks whether sent by current user.
    *
   * @return the is sent by current user
   */
  public boolean isSentByCurrentUser() {
    return sentByCurrentUser;
  }

  /**
   * Returns the content.
    *
   * @return the content
   */
  public String getContent() {
    return content;
  }

  /**
   * Returns the sent time.
    *
   * @return the sent time
   */
  public LocalDateTime getSentTime() {
    return sentTime;
  }
}
