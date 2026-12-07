package usecase.managematches.listmatches;

import java.time.Instant;

/** Defines the LastMessageTimeDataAccessInterface contract. */
public interface LastMessageTimeDataAccessInterface {
  /**
   * Returns when the latest message between the two users was sent, or null if they have not
   * messaged.
   */
  Instant getLastMessageTime(int userId, int otherUserId);
}
