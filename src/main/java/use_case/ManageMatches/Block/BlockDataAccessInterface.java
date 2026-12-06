package use_case.ManageMatches.Block;

import entity.Match;
import use_case.ManageMatches.ActiveMatchDataAccessInterface;
import use_case.ManageMatches.MatchStorageException;

public interface BlockDataAccessInterface extends ActiveMatchDataAccessInterface {
    /**
     * Returns true if blockerId has already blocked blockedId.
     */
    boolean hasBlocked(int blockerId, int blockedId);

    /**
     * Records the block and ends matchToEnd (if not null) in one save.
     * If saving fails, nothing changes.
     */
    void saveBlock(int blockerId, int blockedId, Match matchToEnd) throws MatchStorageException;
}