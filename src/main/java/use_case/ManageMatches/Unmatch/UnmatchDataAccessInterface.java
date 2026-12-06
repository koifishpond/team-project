package use_case.ManageMatches.Unmatch;

import entity.Match;
import use_case.ManageMatches.ActiveMatchDataAccessInterface;
import use_case.ManageMatches.MatchStorageException;

public interface UnmatchDataAccessInterface extends ActiveMatchDataAccessInterface {
    /** Saves changes to a match (for example, after it has been ended). */
    void endMatch(Match match) throws MatchStorageException;
}
