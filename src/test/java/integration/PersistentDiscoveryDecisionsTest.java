package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dataaccess.discovery.InMemoryDiscoveryDataAccess;
import dataaccess.discovery.PairDecisionFile;
import dataaccess.managematches.PersistentMatchDataAccess;
import dataaccess.profile.ProfileDataAccessObject;
import dataaccess.profile.ProfileDatabase;
import entity.Profile;
import entity.matchmaking.ProfileFields;
import entity.matchmaking.ProfileId;
import interfaceadapter.discovery.DiscoveryPresenter;
import interfaceadapter.discovery.DiscoveryViewModel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.discovery.EligibilityPolicy;
import usecase.discovery.FeedbackEvent;
import usecase.discovery.FeedbackResult;
import usecase.discovery.NextPreviewInputData;
import usecase.discovery.NextPreviewInteractor;
import usecase.discovery.NextPreviewOutputData;
import usecase.discovery.ProfileCommitResult;
import usecase.discovery.ViewerScorer;

/**
 * Likes and dislikes saved in discovery.json must survive an app restart and still complete
 * matches.
 */
final class PersistentDiscoveryDecisionsTest {
  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-11-29T19:00:00Z"), ZoneOffset.UTC);
  private static final ProfileId ALEX = new ProfileId(100000001);
  private static final ProfileId MORGAN = new ProfileId(100000002);
  /**
   * Verifies like made before restart completes match after restart.
   *
   * @throws IOException if like made before restart completes match after restart fails
   */

  @TempDir Path temp;

  @Test
  void likeMadeBeforeRestartCompletesMatchAfterRestart() throws IOException {
    App first = start();
    DiscoveryViewModel.Card card = first.card(first.alex);
    first.act(first.alex, card, FeedbackEvent.Type.LIKE);
    assertTrue(first.matches.getMatchesFor(ALEX.getValue()).isEmpty());

    App second = start();
    // Alex already liked Morgan, so Morgan is no longer offered to Alex.
    assertEquals(NextPreviewOutputData.Status.EMPTY, second.next(second.alex).getStatus());

    second.act(second.morgan, second.card(second.morgan), FeedbackEvent.Type.LIKE);
    assertNotNull(second.matches.getActiveMatch(ALEX.getValue(), MORGAN.getValue()));

    // The match itself was saved too.
    App third = start();
    assertNotNull(third.matches.getActiveMatch(ALEX.getValue(), MORGAN.getValue()));
  }
  /**
   * Verifies restored mutual match save failure can be retried.
   *
   * @throws IOException if restored mutual match save failure can be retried fails
   */

  @Test
  void restoredMutualMatchSaveFailureCanBeRetried() throws IOException {
    App first = start();
    first.act(first.alex, first.card(first.alex), FeedbackEvent.Type.LIKE);

    Path blockedParent = temp.resolve("blocked-parent");
    Path matchFile = blockedParent.resolve("matches.json");

    App second = new App(matchFile, temp.resolve("discovery.json"));

    Files.createFile(blockedParent);

    DiscoveryViewModel.Card card = second.card(second.morgan);
    UUID exposure = card.getPreviewToken().orElseThrow();

    assertEquals(
        FeedbackResult.APPLIED,
        second.data.applyFeedback(
            second.morgan,
            FeedbackEvent.previewShown(UUID.randomUUID(), exposure, 1, card.getRenderedKeys())));

    FeedbackEvent like =
        FeedbackEvent.reaction(UUID.randomUUID(), exposure, 2, FeedbackEvent.Type.LIKE);

    assertEquals(FeedbackResult.RETRYABLE_FAILURE, second.data.applyFeedback(second.morgan, like));

    assertNull(second.matches.getActiveMatch(ALEX.getValue(), MORGAN.getValue()));

    Files.delete(blockedParent);
    Files.createDirectory(blockedParent);

    assertEquals(FeedbackResult.DUPLICATE, second.data.applyFeedback(second.morgan, like));

    assertNotNull(second.matches.getActiveMatch(ALEX.getValue(), MORGAN.getValue()));

    assertEquals(1, second.matches.getMatchesFor(ALEX.getValue()).size());

    App third = new App(matchFile, temp.resolve("discovery.json"));

    assertNotNull(third.matches.getActiveMatch(ALEX.getValue(), MORGAN.getValue()));
  }
  /**
   * Verifies dislike stays hidden after restart.
   *
   * @throws IOException if dislike stays hidden after restart fails
   */

  @Test
  void dislikeStaysHiddenAfterRestart() throws IOException {
    App first = start();
    first.act(first.alex, first.card(first.alex), FeedbackEvent.Type.DISLIKE);

    App second = start();
    assertEquals(NextPreviewOutputData.Status.EMPTY, second.next(second.alex).getStatus());
    assertTrue(second.matches.getMatchesFor(ALEX.getValue()).isEmpty());
  }
  /**
   * Handles start behavior.
   *
   * @return the start result
   *
   * @throws IOException if start fails
   */

  private App start() throws IOException {
    return new App(temp.resolve("matches.json"), temp.resolve("discovery.json"));
  }

  private static final class App {
    final PersistentMatchDataAccess matches;
    final InMemoryDiscoveryDataAccess data;
    final UUID alex;
    final UUID morgan;

    App(Path matchFile, Path decisionFile) throws IOException {
      ProfileDataAccessObject profiles = new ProfileDataAccessObject(new ProfileDatabase());
      profiles.saveProfile(
          Profile.restore("Alex", "password", "alex@example.com", "4165550001", ALEX.getValue()));
      profiles.saveProfile(
          Profile.restore(
              "Morgan", "password", "morgan@example.com", "4165550002", MORGAN.getValue()));
      matches = new PersistentMatchDataAccess(profiles, matchFile);
      matches.load();
      data = new InMemoryDiscoveryDataAccess(CLOCK, matches);
      alex = publish(ALEX, "Alex", "TORONTO");
      morgan = publish(MORGAN, "Morgan", "MISSISSAUGA");
      data.usePersistentDecisions(new PairDecisionFile(decisionFile));
    }
  /**
   * Handles publish behavior.
   *
   * @param user the user value
   * @param name the name value
   * @param area the area value
   *
   * @return the publish result
   */

    private UUID publish(ProfileId user, String name, String area) {
      UUID token = data.startSession(user);
      ProfileFields.Input fields = new ProfileFields.Input();
      fields.displayName = name;
      fields.dateOfBirth = LocalDate.now(CLOCK).minusYears(28);
      fields.audience = "ANY";
      fields.locationArea = area;
      fields.bio = "Public bio";
      fields.interestTags = List.of("BOOKS");
      fields.gender = "WOMAN";
      fields.showGender = true;
      fields.relationshipIntent = "LONG_TERM";
      fields.smoking = "NEVER";
      fields.drinking = "SOMETIMES";
      assertEquals(ProfileCommitResult.Status.SUCCESS, data.createDraft(token).getStatus());
      assertEquals(
          ProfileCommitResult.Status.SUCCESS,
          data.commit(token, user, 1, InMemoryDiscoveryDataAccess.Operation.SAVE, fields)
              .getStatus());
      assertEquals(
          ProfileCommitResult.Status.SUCCESS,
          data.commit(token, user, 2, InMemoryDiscoveryDataAccess.Operation.PUBLISH, null)
              .getStatus());
      return token;
    }
  /**
   * Handles next behavior.
   *
   * @param token the token value
   *
   * @return the next result
   */

    DiscoveryViewModel next(UUID token) {
      List<DiscoveryViewModel> results = new ArrayList<>();
      new NextPreviewInteractor(
              data,
              data,
              new DiscoveryPresenter(results::add),
              new EligibilityPolicy(),
              new ViewerScorer(),
              CLOCK,
              data)
          .execute(new NextPreviewInputData(UUID.randomUUID(), token));
      return results.get(0);
    }

    DiscoveryViewModel.Card card(UUID token) {
      DiscoveryViewModel result = next(token);
      assertEquals(NextPreviewOutputData.Status.READY, result.getStatus());
      return result.getCard().orElseThrow();
    }
  /**
   * Verifies act.
   *
   * @param token the token value
   * @param card the card value
   * @param type the type value
   */

    void act(UUID token, DiscoveryViewModel.Card card, FeedbackEvent.Type type) {
      UUID exposure = card.getPreviewToken().orElseThrow();
      assertEquals(
          FeedbackResult.APPLIED,
          data.applyFeedback(
              token,
              FeedbackEvent.previewShown(UUID.randomUUID(), exposure, 1, card.getRenderedKeys())));
      assertEquals(
          FeedbackResult.APPLIED,
          data.applyFeedback(token, FeedbackEvent.reaction(UUID.randomUUID(), exposure, 2, type)));
    }
  }
}
