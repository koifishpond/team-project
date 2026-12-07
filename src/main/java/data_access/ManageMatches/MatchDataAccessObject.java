package dataaccess.managematches;

import entity.Match;
import entity.Profile;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import usecase.managematches.MatchStorageException;
import usecase.managematches.block.BlockDataAccessInterface;
import usecase.managematches.listmatches.ListMatchesDataAccessInterface;
import usecase.managematches.unmatch.UnmatchDataAccessInterface;
import usecase.profile.ProfileDataAccessInterface;

/**
 * Stores every match and block in the app (in memory for now). Display names come from the profile
 * store.
 */
public class MatchDataAccessObject
    implements ListMatchesDataAccessInterface,
        UnmatchDataAccessInterface,
        BlockDataAccessInterface {
  private final ProfileDataAccessInterface profiles;
  private final List<Match> matches = new ArrayList<>();
  private final Set<String> blocks = new HashSet<>();

  /**
   * Creates a new MatchDataAccessObject instance.
   *
   * @param profiles the profiles value
   */
  public MatchDataAccessObject(ProfileDataAccessInterface profiles) {
    this.profiles = profiles;
  }

  /** Saves a new match, allowing persistent implementations to report storage failures. */
  public void saveMatchSafely(int firstUserId, int secondUserId, Instant matchedAt)
      throws MatchStorageException {
    saveMatch(firstUserId, secondUserId, matchedAt);
  }

  /** Records a new match. Does nothing if the two users already have an active match. */
  public void saveMatch(int firstUserId, int secondUserId, Instant matchedAt) {
    if (getActiveMatch(firstUserId, secondUserId) != null) {
      return;
    }
    matches.add(new Match(firstUserId, secondUserId, matchedAt));
  }

  /**
   * Adds block.
   *
   * @param blockedId the blocked id value
   */
  public void addBlock(int blockerId, int blockedId) {
    blocks.add(blockKey(blockerId, blockedId));
  }

  @Override
  public List<Match> getMatchesFor(int userId) {
    List<Match> result = new ArrayList<>();
    for (Match match : matches) {
      if (match.involves(userId)) {
        result.add(match);
      }
    }
    return result;
  }

  @Override
  public boolean hasBlocked(int blockerId, int blockedId) {
    return blocks.contains(blockKey(blockerId, blockedId));
  }

  @Override
  public String getDisplayName(int userId) {
    Profile profile = profiles.getProfileByUserId(userId);
    if (profile == null) {
      return null;
    }
    return profile.getUsername();
  }

  @Override
  public Match getActiveMatch(int userId, int otherUserId) {
    for (Match match : matches) {
      if (match.isActive() && match.involves(userId) && match.involves(otherUserId)) {
        return match;
      }
    }
    return null;
  }

  /**
   * Performs update match.
   *
   * @param match the match value
   */
  public void updateMatch(Match match) {
    // Matches are kept in memory, so the change is already stored.
    // When matches are saved to a file, this is where the file gets rewritten.
  }

  /**
   * Performs block key.
   *
   * @param blockedId the blocked id value
   * @return the requested value
   */
  private static String blockKey(int blockerId, int blockedId) {
    return blockerId + ">" + blockedId;
  }

  @Override
  public void endMatch(Match match) throws MatchStorageException {
    match.end();
  }

  @Override
  public void saveBlock(int blockerId, int blockedId, Match matchToEnd)
      throws MatchStorageException {
    addBlock(blockerId, blockedId);
    if (matchToEnd != null) {
      matchToEnd.end();
    }
  }
}
