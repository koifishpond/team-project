package dataaccess.discovery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Saves who each user liked or disliked in Explore, so the choices survive restarts. Each decision
 * is a {viewerId, candidateId} pair.
 */
public class PairDecisionFile {
  private final Path saveFile;
  private final ObjectMapper objectMapper = new ObjectMapper();

  /**
   * Creates a new PairDecisionFile instance.
   *
   * @param saveFile the save file value
   */
  public PairDecisionFile(Path saveFile) {
    this.saveFile = saveFile;
  }

  /** The saved decisions. */
  public static final class Decisions {
    private final Set<List<Integer>> likes = new LinkedHashSet<>();
    private final Set<List<Integer>> dislikes = new LinkedHashSet<>();

    /**
     * Returns the likes.
     *
     * @return the requested value
     */
    public Set<List<Integer>> getLikes() {
      return likes;
    }

    /**
     * Returns the dislikes.
     *
     * @return the requested value
     */
    public Set<List<Integer>> getDislikes() {
      return dislikes;
    }
  }

  /** Reads the file. A missing or empty file means no decisions. */
  public Decisions load() throws IOException {
    Decisions decisions = new Decisions();
    if (Files.notExists(saveFile) || Files.size(saveFile) == 0) {
      return decisions;
    }
    JsonNode root = objectMapper.readTree(saveFile.toFile());
    if (root == null || !root.path("likes").isArray() || !root.path("dislikes").isArray()) {
      throw new IOException("Discovery save file must contain likes and dislikes arrays.");
    }
    read(root.get("likes"), decisions.likes);
    read(root.get("dislikes"), decisions.dislikes);
    return decisions;
  }

  /** Writes the whole file, replacing it only when the write succeeds. */
  public void save(Set<List<Integer>> likes, Set<List<Integer>> dislikes) throws IOException {
    ObjectNode root = objectMapper.createObjectNode();
    write(root.putArray("likes"), likes);
    write(root.putArray("dislikes"), dislikes);
    Path temp = saveFile.resolveSibling(saveFile.getFileName() + ".tmp");
    objectMapper.writerWithDefaultPrettyPrinter().writeValue(temp.toFile(), root);
    Files.move(temp, saveFile, StandardCopyOption.REPLACE_EXISTING);
  }

  /**
   * Performs read.
   *
   * @param array the array value
   * @param target the target value
   * @throws IOException if the operation cannot be completed
   */
  private static void read(JsonNode array, Set<List<Integer>> target) throws IOException {
    for (JsonNode node : array) {
      if (!node.path("viewerId").canConvertToInt() || !node.path("candidateId").canConvertToInt()) {
        throw new IOException("Saved decision is missing a field.");
      }
      target.add(List.of(node.get("viewerId").intValue(), node.get("candidateId").intValue()));
    }
  }

  /**
   * Performs write.
   *
   * @param array the array value
   * @param source the source value
   */
  private static void write(ArrayNode array, Set<List<Integer>> source) {
    for (List<Integer> pair : new ArrayList<>(source)) {
      ObjectNode node = array.addObject();
      node.put("viewerId", pair.get(0));
      node.put("candidateId", pair.get(1));
    }
  }
}
