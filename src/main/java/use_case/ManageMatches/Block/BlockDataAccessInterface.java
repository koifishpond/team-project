package use_case.ManageMatches.Block;

import entity.Match;

public interface BlockDataAccessInterface {
    /** Returns true if blockerId has already blocked blockedId. */
    boolean hasBlocked(int blockerId, int blockedId);

    /** Records that blockerId has blocked blockedId. */
    void addBlock(int blockerId, int blockedId);

    /** Returns the active match between the two users, or null if there isn't one. */
    Match getActiveMatch(int userId, int otherUserId);

    /** Saves changes to a match (for example, after it has been ended). */
    void updateMatch(Match match);
}
