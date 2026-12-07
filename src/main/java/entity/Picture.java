package entity;

import java.time.LocalDateTime;

/** Represents Picture. */
public class Picture extends TextEntity {

  /**
   * Creates a new Picture instance.
   *
   * @param sentTime the sent time value
   */
  public Picture(boolean sendByUser, String pictureReferenceAddress, LocalDateTime sentTime) {
    super(sendByUser, sentTime);
    this.content = pictureReferenceAddress;
  }

  @Override
  public String returnContent() {
    return content;
  }
}
