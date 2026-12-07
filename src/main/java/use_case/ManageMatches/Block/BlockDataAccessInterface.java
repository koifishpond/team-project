package usecase.managematches.block;

import entity.Match;
import usecase.managematches.ActiveMatchDataAccessInterface;
import usecase.managematches.MatchStorageException;

/** Defines the BlockDataAccessInterface contract. */
public interface BlockDataAccessInterface extends ActiveMatchDataAccessInterface {
  /** Returns true if blockerId has already blocked blockedId. */
  boolean hasBlocked(int blockerId, int blockedId);

  /**
   * Records the block and ends matchToEnd (if not null) in one save. If saving fails, nothing
   * changes.
   */
  void saveBlock(int blockerId, int blockedId, Match matchToEnd) throws MatchStorageException;
}
