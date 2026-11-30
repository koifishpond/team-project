package data_access.ManageMatches;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import entity.Match;
import entity.Profile;
import use_case.ManageMatches.ListMatches.ListMatchesDataAccessInterface;
import use_case.Profile.ProfileDataAccessInterface;

/**
 * Stores every match and block in the app (in memory for now).
 * Display names come from the profile store.
 */
public class MatchDataAccessObject implements ListMatchesDataAccessInterface {
    private final ProfileDataAccessInterface profiles;
    private final List<Match> matches = new ArrayList<>();
    private final Set<String> blocks = new HashSet<>();

    public MatchDataAccessObject(ProfileDataAccessInterface profiles) {
        this.profiles = profiles;
    }

    /** Records a new match. Does nothing if the two users already have an active match. */
    public void saveMatch(int firstUserId, int secondUserId, Instant matchedAt) {
        if (findActiveMatch(firstUserId, secondUserId) != null) {
            return;
        }
        matches.add(new Match(firstUserId, secondUserId, matchedAt));
    }

    /** Records that blockerId has blocked blockedId. */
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

    private Match findActiveMatch(int firstUserId, int secondUserId) {
        for (Match match : matches) {
            if (match.isActive() && match.involves(firstUserId) && match.involves(secondUserId)) {
                return match;
            }
        }
        return null;
    }

    private static String blockKey(int blockerId, int blockedId) {
        return blockerId + ">" + blockedId;
    }
}