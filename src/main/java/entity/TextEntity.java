package entity;

import java.time.LocalDateTime;

/** Represents TextEntity. */
public abstract class TextEntity {
  public boolean sendByUser; // Indicates whether the user sent or received the text.
  public LocalDateTime sentTime;
  public String content;

  TextEntity(boolean sendByUser, LocalDateTime sentTime) {
    this.sendByUser = sendByUser;
    this.sentTime = sentTime;
  }

  /**
   * Performs return content.
   *
   * @return the requested value
   */
  public abstract String returnContent();

  /**
   * Performs time stamp input.
   *
   * @param sentTime the sent time value
   */
  public void timeStampInput(LocalDateTime sentTime) {
    this.sentTime = sentTime;
  }
}
