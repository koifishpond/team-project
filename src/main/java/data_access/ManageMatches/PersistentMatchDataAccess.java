package data_access.ManageMatches;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import entity.Match;
import use_case.Profile.ProfileDataAccessInterface;
import use_case.ManageMatches.MatchStorageException;

/**
 * The match store, saved to a JSON file so matches and blocks survive restarts.
 * It reuses {@link MatchDataAccessObject} for all lookups and only adds saving and loading.
 */
public class PersistentMatchDataAccess extends MatchDataAccessObject {
    private final Path saveFile;
    private final ObjectMapper objectMapper = new ObjectMapper();
    // Everything ever saved, including ended matches, in the order it happened.
    private final List<Match> history = new ArrayList<>();
    private final Set<String> blockKeys = new LinkedHashSet<>();
    private boolean loading;

    public PersistentMatchDataAccess(ProfileDataAccessInterface profiles, Path saveFile) {
        super(profiles);
        this.saveFile = saveFile;
    }

    /** Reads the save file, if there is one. Call once at startup. */
    public void load() throws IOException {
        if (Files.notExists(saveFile) || Files.size(saveFile) == 0) {
            return;
        }
        JsonNode root = objectMapper.readTree(saveFile.toFile());
        if (root == null || !root.isObject() || !root.path("matches").isArray()
                || !root.path("blocks").isArray()) {
            throw new IOException("Match save file must contain matches and blocks arrays.");
        }
        loading = true;
        try {
            for (JsonNode node : root.get("matches")) {
                if (!node.path("firstUserId").canConvertToInt() || !node.path("secondUserId").canConvertToInt()
                        || !node.path("matchedAt").isTextual() || !node.path("active").isBoolean()) {
                    throw new IOException("Saved match is missing a field.");
                }
                saveMatch(node.get("firstUserId").intValue(), node.get("secondUserId").intValue(),
                        Instant.parse(node.get("matchedAt").asText()));
                if (!node.get("active").booleanValue()) {
                    Match match = getActiveMatch(node.get("firstUserId").intValue(),
                            node.get("secondUserId").intValue());
                    match.end();
                }
            }
            for (JsonNode node : root.get("blocks")) {
                addBlock(node.path("blockerId").intValue(), node.path("blockedId").intValue());
            }
        } catch (RuntimeException exception) {
            throw new IOException("Match save file is invalid.", exception);
        } finally {
            loading = false;
        }
    }

    @Override
    public void saveMatchSafely(int firstUserId, int secondUserId,
                                Instant matchedAt) throws MatchStorageException {
        if (getActiveMatch(firstUserId, secondUserId) != null) {
            return;
        }

        Match newMatch = new Match(firstUserId, secondUserId, matchedAt);
        history.add(newMatch);

        try {
            writeOrThrow(blockKeys, null);
        } catch (MatchStorageException exception) {
            history.remove(newMatch);
            throw exception;
        }

        super.saveMatch(firstUserId, secondUserId, matchedAt);

        history.set(history.size() - 1,
                getActiveMatch(firstUserId, secondUserId));
    }

    @Override
    public void saveMatch(int firstUserId, int secondUserId, Instant matchedAt) {
        super.saveMatch(firstUserId, secondUserId, matchedAt);
        Match saved = getActiveMatch(firstUserId, secondUserId);
        if (saved != null && history.stream().noneMatch(known -> known == saved)) {
            history.add(saved);
            save();
        }
    }

    @Override
    public void addBlock(int blockerId, int blockedId) {
        super.addBlock(blockerId, blockedId);
        if (blockKeys.add(blockerId + ">" + blockedId)) {
            save();
        }
    }

    @Override
    public void updateMatch(Match match) {
        super.updateMatch(match);
        save();
    }
    @Override
    public void endMatch(Match match) throws MatchStorageException {
        writeOrThrow(blockKeys, match);
        super.endMatch(match);
    }

    @Override
    public void saveBlock(int blockerId, int blockedId, Match matchToEnd) throws MatchStorageException {
        String key = blockerId + ">" + blockedId;
        Set<String> blocksAfter = new LinkedHashSet<>(blockKeys);
        blocksAfter.add(key);
        writeOrThrow(blocksAfter, matchToEnd);
        blockKeys.add(key);
        super.saveBlock(blockerId, blockedId, matchToEnd);
    }

    /** Writes the given state to the file, or throws if that fails. */
    private void writeOrThrow(Set<String> blocks, Match endedMatch) throws MatchStorageException {
        try {
            write(blocks, endedMatch);
        } catch (IOException exception) {
            throw new MatchStorageException("Could not save matches to " + saveFile, exception);
        }
    }

    private void save() {
        if (loading) {
            return;
        }
        try {
            write(blockKeys, null);
        } catch (IOException exception) {
            System.err.println("Could not save matches to " + saveFile + ": " + exception.getMessage());
        }
    }

    private void write(Set<String> blocks, Match endedMatch) throws IOException {
        ObjectNode root = objectMapper.createObjectNode();
        ArrayNode matches = root.putArray("matches");
        for (Match match : history) {
            ObjectNode node = matches.addObject();
            node.put("firstUserId", match.getFirstUserId());
            node.put("secondUserId", match.getSecondUserId());
            node.put("matchedAt", match.getMatchedAt().toString());
            node.put("active", match.isActive() && match != endedMatch);
        }
        ArrayNode blockArray = root.putArray("blocks");
        for (String key : blocks) {
            String[] ids = key.split(">");
            ObjectNode node = blockArray.addObject();
            node.put("blockerId", Integer.parseInt(ids[0]));
            node.put("blockedId", Integer.parseInt(ids[1]));
        }
        Path absolute = saveFile.toAbsolutePath();
        Files.createDirectories(absolute.getParent());
        Path temporary = Files.createTempFile(absolute.getParent(), "matches-", ".json.tmp");
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(temporary.toFile(), root);
            Files.move(temporary, absolute, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
