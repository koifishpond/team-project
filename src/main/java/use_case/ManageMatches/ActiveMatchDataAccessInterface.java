package usecase.managematches;

import entity.Match;

/** Defines the ActiveMatchDataAccessInterface contract. */
public interface ActiveMatchDataAccessInterface {
  /** Returns the active match between the two users, or null if there isn't one. */
  Match getActiveMatch(int userId, int otherUserId);
}
