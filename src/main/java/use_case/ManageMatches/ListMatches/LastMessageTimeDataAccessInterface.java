package use_case.ManageMatches.ListMatches;

import java.time.Instant;

public interface LastMessageTimeDataAccessInterface {
  /**
   * Returns when the latest message between the two users was sent, or null if they have not
   * messaged.
   */
  Instant getLastMessageTime(int userId, int otherUserId);
}
