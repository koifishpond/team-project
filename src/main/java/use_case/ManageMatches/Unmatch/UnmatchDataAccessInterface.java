package use_case.ManageMatches.Unmatch;

import entity.Match;

public interface UnmatchDataAccessInterface {
    /** Returns the active match between the two users, or null if there isn't one. */
    Match getActiveMatch(int userId, int otherUserId);

    /** Saves changes to a match (for example, after it has been ended). */
    void updateMatch(Match match);
}
