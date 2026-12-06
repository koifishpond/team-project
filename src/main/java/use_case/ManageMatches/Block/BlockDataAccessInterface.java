package use_case.ManageMatches.Block;

import entity.Match;
import use_case.ManageMatches.ActiveMatchDataAccessInterface;

public interface BlockDataAccessInterface extends ActiveMatchDataAccessInterface {
    /** Returns true if blockerId has already blocked blockedId. */
    boolean hasBlocked(int blockerId, int blockedId);

    /** Records that blockerId has blocked blockedId. */
    void addBlock(int blockerId, int blockedId);

    /** Saves changes to a match (for example, after it has been ended). */
    void updateMatch(Match match);
}
