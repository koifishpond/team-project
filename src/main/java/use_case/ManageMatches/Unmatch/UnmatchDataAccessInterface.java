package usecase.managematches.unmatch;

import entity.Match;
import usecase.managematches.ActiveMatchDataAccessInterface;
import usecase.managematches.MatchStorageException;

/** Defines the UnmatchDataAccessInterface contract. */
public interface UnmatchDataAccessInterface extends ActiveMatchDataAccessInterface {
  /** Saves changes to a match (for example, after it has been ended). */
  void endMatch(Match match) throws MatchStorageException;
}
