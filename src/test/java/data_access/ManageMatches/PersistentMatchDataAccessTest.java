package dataaccess.managematches;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dataaccess.profile.ProfileDataAccessObject;
import dataaccess.profile.ProfileDatabase;
import entity.Match;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.managematches.MatchStorageException;

class PersistentMatchDataAccessTest {
  /**
   * Handles open behavior.
   *
   * @param file the file value
   *
   * @return the open result
   *
   * @throws IOException if open fails
   */
  private static PersistentMatchDataAccess open(Path file) throws IOException {
    PersistentMatchDataAccess store =
        new PersistentMatchDataAccess(new ProfileDataAccessObject(new ProfileDatabase()), file);
    store.load();
    return store;
  }
  /**
   * Verifies matches ended matches and blocks survive restart.
   *
   * @param temp the temp value
   *
   * @throws IOException if matches ended matches and blocks survive restart fails
   */

  @Test
  void matchesEndedMatchesAndBlocksSurviveRestart(@TempDir Path temp) throws IOException {
    Path file = temp.resolve("matches.json");
    PersistentMatchDataAccess before = open(file);
    Instant t1 = Instant.parse("2026-12-01T10:00:00Z");
    before.saveMatch(1, 2, t1);
    before.saveMatch(1, 3, Instant.parse("2026-12-02T10:00:00Z"));
    Match ended = before.getActiveMatch(1, 3);
    ended.end();
    before.updateMatch(ended);
    before.addBlock(1, 3);

    PersistentMatchDataAccess after = open(file);
    Match kept = after.getActiveMatch(2, 1);
    assertNotNull(kept);
    assertEquals(t1, kept.getMatchedAt());
    assertNull(after.getActiveMatch(1, 3));
    assertEquals(2, after.getMatchesFor(1).size());
    assertTrue(after.hasBlocked(1, 3));
    assertFalse(after.hasBlocked(3, 1));
  }
  /**
   * Verifies rematch after unmatch is kept and nothing is duplicated.
   *
   * @param temp the temp value
   *
   * @throws IOException if rematch after unmatch is kept and nothing is duplicated fails
   */

  @Test
  void rematchAfterUnmatchIsKeptAndNothingIsDuplicated(@TempDir Path temp) throws IOException {
    Path file = temp.resolve("matches.json");
    PersistentMatchDataAccess before = open(file);
    before.saveMatch(1, 2, Instant.parse("2026-12-01T10:00:00Z"));
    before.saveMatch(1, 2, Instant.parse("2026-12-01T11:00:00Z"));
    Match first = before.getActiveMatch(1, 2);
    first.end();
    before.updateMatch(first);
    before.saveMatch(1, 2, Instant.parse("2026-12-03T10:00:00Z"));

    PersistentMatchDataAccess after = open(file);
    assertEquals(2, after.getMatchesFor(1).size());
    assertEquals(Instant.parse("2026-12-03T10:00:00Z"), after.getActiveMatch(1, 2).getMatchedAt());
    assertEquals(1, open(file).getMatchesFor(2).stream().filter(Match::isActive).count());
  }
  /**
   * Verifies missing file starts empty and corrupt file is reported.
   *
   * @param temp the temp value
   *
   * @throws IOException if missing file starts empty and corrupt file is reported fails
   */

  @Test
  void missingFileStartsEmptyAndCorruptFileIsReported(@TempDir Path temp) throws IOException {
    assertTrue(open(temp.resolve("none.json")).getMatchesFor(1).isEmpty());
    Path empty = temp.resolve("empty.json");
    Files.writeString(empty, "");
    assertTrue(open(empty).getMatchesFor(1).isEmpty());
    Path bad = temp.resolve("bad.json");
    Files.writeString(bad, "[1]");
    assertThrows(IOException.class, () -> open(bad));
  }
  /**
   * Verifies failed save throws and changes nothing.
   *
   * @param temp the temp value
   *
   * @throws IOException if failed save throws and changes nothing fails
   */

  @Test
  void failedSaveThrowsAndChangesNothing(@TempDir Path temp) throws IOException {
    Path notAFolder = temp.resolve("not-a-folder");
    Files.writeString(notAFolder, "this is a file, so nothing can be saved inside it");
    PersistentMatchDataAccess store =
        new PersistentMatchDataAccess(
            new ProfileDataAccessObject(new ProfileDatabase()), notAFolder.resolve("matches.json"));
    store.saveMatch(1, 2, Instant.parse("2026-12-01T10:00:00Z"));
    Match match = store.getActiveMatch(1, 2);

    assertThrows(MatchStorageException.class, () -> store.saveBlock(1, 2, match));
    assertThrows(MatchStorageException.class, () -> store.endMatch(match));

    assertFalse(store.hasBlocked(1, 2));
    assertTrue(match.isActive());
  }
  /**
   * Verifies failed match save can be retried.
   *
   * @param temp the temp value
   *
   * @throws IOException if failed match save can be retried fails
   *
   * @throws MatchStorageException if failed match save can be retried fails
   */

  @Test
  void failedMatchSaveCanBeRetried(@TempDir Path temp) throws IOException, MatchStorageException {

    Path folder = temp.resolve("storage");
    Files.writeString(folder, "Prevent saving");

    Path file = folder.resolve("matches.json");

    PersistentMatchDataAccess store =
        new PersistentMatchDataAccess(new ProfileDataAccessObject(new ProfileDatabase()), file);

    Instant matchedAt = Instant.parse("2026-12-01T10:00:00Z");

    // Saving should fail without creating an in-memory match.
    assertThrows(MatchStorageException.class, () -> store.saveMatchSafely(1, 2, matchedAt));

    assertNull(store.getActiveMatch(1, 2));
    assertTrue(store.getMatchesFor(1).isEmpty());

    // Restore access to storage.
    Files.delete(folder);
    Files.createDirectory(folder);

    // Retry the save.
    store.saveMatchSafely(1, 2, matchedAt);

    assertNotNull(store.getActiveMatch(1, 2));
    assertEquals(1, store.getMatchesFor(1).size());

    // Another retry must not create a duplicate.
    store.saveMatchSafely(1, 2, matchedAt);
    assertEquals(1, store.getMatchesFor(1).size());

    // Confirm the match survives a restart.
    PersistentMatchDataAccess reloaded = open(file);

    assertNotNull(reloaded.getActiveMatch(1, 2));
    assertEquals(1, reloaded.getMatchesFor(1).size());
    assertEquals(matchedAt, reloaded.getActiveMatch(1, 2).getMatchedAt());
  }
}
