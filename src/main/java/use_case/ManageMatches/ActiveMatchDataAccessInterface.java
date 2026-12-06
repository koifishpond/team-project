package use_case.ManageMatches;

import entity.Match;

public interface ActiveMatchDataAccessInterface {
    /** Returns the active match between the two users, or null if there isn't one. */
    Match getActiveMatch(int userId, int otherUserId);
}
