package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dataaccess.discovery.InMemoryDiscoveryDataAccess;
import entity.matchmaking.GeoDistance.Coordinates;
import entity.matchmaking.LocationArea;
import entity.matchmaking.PairState;
import entity.matchmaking.ProfileFields;
import entity.matchmaking.ProfileId;
import interfaceadapter.discovery.DetailPresenter;
import interfaceadapter.discovery.DetailViewModel;
import interfaceadapter.discovery.DiscoveryPresenter;
import interfaceadapter.discovery.DiscoveryViewModel;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import usecase.discovery.BackendMatchConfirmation;
import usecase.discovery.ConfirmMatchInteractor;
import usecase.discovery.DiscoveryFeatures;
import usecase.discovery.EligibilityPolicy;
import usecase.discovery.FeedbackEvent;
import usecase.discovery.FeedbackResult;
import usecase.discovery.NextPreviewInputData;
import usecase.discovery.NextPreviewInteractor;
import usecase.discovery.NextPreviewOutputData;
import usecase.discovery.OpenProfileInputData;
import usecase.discovery.OpenProfileInteractor;
import usecase.discovery.OpenProfileResult;
import usecase.discovery.ProfileCommitResult;
import usecase.discovery.ResolvedViewer;
import usecase.discovery.ViewerScorer;

final class CourseDiscoveryFlowTest {
  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-11-29T19:00:00Z"), ZoneOffset.UTC);
  private static final ProfileId ALEX = new ProfileId(100000001);
  private static final ProfileId MORGAN = new ProfileId(100000002);
  private static final double EPSILON = 1e-12;
  /**
   * Verifies bound preview detail and delayed owner confirmation share the original receipt.
   */

  @Test
  void boundPreviewDetailAndDelayedOwnerConfirmationShareTheOriginalReceipt() {
    Fixture feed = new Fixture(new EligibilityPolicy(), null);
    DiscoveryViewModel.Card preview = feed.card(feed.alex);
    UUID exposure = preview.getPreviewToken().orElseThrow();
    assertEquals(exposure, feed.card(feed.alex).getPreviewToken().orElseThrow());
    assertEquals(0, feed.data.engagementMetrics(ALEX).impressions());

    assertEquals(FeedbackResult.APPLIED, feed.show(feed.alex, preview));
    assertEquals(exposure, feed.card(feed.alex).getPreviewToken().orElseThrow());
    assertEquals(
        OpenProfileResult.Status.PROFILE_UNAVAILABLE,
        feed.data.authorizeDetail(feed.morgan, exposure).getStatus());
    List<DetailViewModel> rendered = new ArrayList<>();
    new OpenProfileInteractor(
            feed.data,
            output -> {
              var detail = output.getDetail().orElseThrow();
              assertEquals(exposure, detail.getExposureId());
              assertEquals(MORGAN, detail.getProfileId());
              assertTrue(detail.getPhotoIds().isEmpty());
              new DetailPresenter(rendered::add).present(output);
            })
        .execute(new OpenProfileInputData(UUID.randomUUID(), feed.alex, exposure));
    DetailViewModel detail = rendered.get(0);
    assertEquals("Morgan, 28", detail.getHeading());
    assertTrue(
        detail
            .getLines()
            .containsAll(
                List.of(
                    "Public bio",
                    "Area: Mississauga",
                    "Gender: Woman",
                    "Relationship intent: Long-term",
                    "Smoking: Never",
                    "Drinking: Sometimes",
                    "Interests: Books")));
    assertEquals(
        FeedbackResult.APPLIED,
        feed.data.applyFeedback(
            feed.alex,
            FeedbackEvent.profileOpened(UUID.randomUUID(), exposure, 2, detail.getRenderedKeys())));
    assertEquals(0.05, feed.ageContribution(feed.alex), EPSILON);
    FeedbackEvent like =
        FeedbackEvent.reaction(UUID.randomUUID(), exposure, 3, FeedbackEvent.Type.LIKE);
    assertEquals(FeedbackResult.APPLIED, feed.data.applyFeedback(feed.alex, like));
    assertEquals(FeedbackResult.DUPLICATE, feed.data.applyFeedback(feed.alex, like));
    assertEquals(0.45, feed.ageContribution(feed.alex), EPSILON);

    DiscoveryViewModel.Card incoming = feed.card(feed.morgan);
    assertNotEquals(exposure, incoming.getPreviewToken().orElseThrow());
    assertEquals(FeedbackResult.APPLIED, feed.show(feed.morgan, incoming));
    FeedbackEvent reciprocal = action(incoming, FeedbackEvent.Type.LIKE);
    assertEquals(FeedbackResult.APPLIED, feed.data.applyFeedback(feed.morgan, reciprocal));
    feed.data.endSession(feed.alex);

    // The owner has one match and supplies its original like and exposure links for both
    // participants.
    UUID match = UUID.randomUUID();
    ConfirmMatchInteractor learning = new ConfirmMatchInteractor(feed.data);
    var forAlex =
        new BackendMatchConfirmation(match, ALEX, MORGAN, exposure, like.id(), CLOCK.instant());
    var forMorgan =
        new BackendMatchConfirmation(
            match, MORGAN, ALEX, reciprocal.exposureId(), reciprocal.id(), CLOCK.instant());
    for (BackendMatchConfirmation confirmation : List.of(forAlex, forMorgan)) {
      assertEquals(FeedbackResult.APPLIED, learning.execute(confirmation));
      assertEquals(FeedbackResult.DUPLICATE, learning.execute(confirmation));
      assertEquals(1, feed.data.engagementMetrics(confirmation.viewer()).confirmations());
      assertEquals(1, feed.data.engagementMetrics(confirmation.viewer()).likes());
    }
    UUID newAlex = feed.data.startSession(ALEX);
    assertEquals(0.70, feed.ageContribution(newAlex), EPSILON);
    assertEquals(0.70, feed.ageContribution(feed.morgan), EPSILON);
    assertEquals(NextPreviewOutputData.Status.EMPTY, feed.next(newAlex).getStatus());
    assertEquals(NextPreviewOutputData.Status.EMPTY, feed.next(feed.morgan).getStatus());
    assertEquals(FeedbackResult.SESSION_EXPIRED, feed.data.applyFeedback(feed.alex, like));
  }
  /**
   * Verifies retry keeps an offer and block invalidates before any new action.
   */

  @Test
  void retryKeepsAnOfferAndBlockInvalidatesBeforeAnyNewAction() {
    Fixture feed = new Fixture(new EligibilityPolicy(), null);
    DiscoveryViewModel.Card preview = feed.card(feed.alex);
    assertEquals(FeedbackResult.APPLIED, feed.show(feed.alex, preview));
    FeedbackEvent pass = action(preview, FeedbackEvent.Type.SWIPE);
    feed.data.setAvailable(false);
    assertEquals(FeedbackResult.RETRYABLE_FAILURE, feed.data.applyFeedback(feed.alex, pass));
    feed.data.setAvailable(true);
    assertEquals(preview.getPreviewToken(), feed.card(feed.alex).getPreviewToken());
    assertEquals(FeedbackResult.APPLIED, feed.data.applyFeedback(feed.alex, pass));
    assertEquals(FeedbackResult.DUPLICATE, feed.data.applyFeedback(feed.alex, pass));
    assertEquals(-0.20, feed.ageContribution(feed.alex), EPSILON);
    UUID newAlex = feed.data.startSession(ALEX);
    DiscoveryViewModel.Card toBeBlocked = feed.card(newAlex);
    assertEquals(FeedbackResult.APPLIED, feed.show(newAlex, toBeBlocked));
    feed.data.setPairState(
        feed.viewer(feed.morgan),
        ALEX,
        new PairState(true, false, false, false, false, false, false));
    assertEquals(
        OpenProfileResult.Status.PROFILE_UNAVAILABLE,
        feed.data
            .authorizeDetail(newAlex, toBeBlocked.getPreviewToken().orElseThrow())
            .getStatus());
    assertEquals(
        FeedbackResult.PREVIEW_UNAVAILABLE,
        feed.data.applyFeedback(newAlex, action(toBeBlocked, FeedbackEvent.Type.LIKE)));
    assertEquals(NextPreviewOutputData.Status.EMPTY, feed.next(newAlex).getStatus());
  }
  /**
   * Verifies verified coordinates drive the display bucket and mutual distance gate.
   */

  @Test
  void verifiedCoordinatesDriveTheDisplayBucketAndMutualDistanceGate() {
    EligibilityPolicy verified =
        new EligibilityPolicy(
            () ->
                Map.of(
                    LocationArea.TORONTO, new Coordinates(43.65, -79.38),
                    LocationArea.MISSISSAUGA, new Coordinates(43.65, -79.39)));
    Fixture near = new Fixture(verified, 2);
    DiscoveryViewModel.Card card = near.card(near.alex);
    assertEquals("Within 5 km", card.getDistanceLabel().orElseThrow());
    assertTrue(card.getRenderedKeys().contains("distance:5"));
    assertEquals(FeedbackResult.APPLIED, near.show(near.alex, card));
    Fixture offline = new Fixture(new EligibilityPolicy(), 2);
    assertEquals(NextPreviewOutputData.Status.EMPTY, offline.next(offline.alex).getStatus());
  }
  /**
   * Handles action behavior.
   *
   * @param card the card value
   * @param type the type value
   *
   * @return the action result
   */

  private static FeedbackEvent action(DiscoveryViewModel.Card card, FeedbackEvent.Type type) {
    return FeedbackEvent.reaction(UUID.randomUUID(), card.getPreviewToken().orElseThrow(), 2, type);
  }

  private static final class Fixture {
    final InMemoryDiscoveryDataAccess data;
    final EligibilityPolicy policy;
    final UUID alex;
    final UUID morgan;

    Fixture(EligibilityPolicy policy, Integer maxKm) {
      this.policy = policy;
      data = new InMemoryDiscoveryDataAccess(CLOCK, policy);
      alex = publish(ALEX, "Alex", "TORONTO", maxKm);
      morgan = publish(MORGAN, "Morgan", "MISSISSAUGA", null);
      data.setPairState(viewer(alex), MORGAN, PairState.clear());
    }
  /**
   * Handles publish behavior.
   *
   * @param user the user value
   * @param name the name value
   * @param area the area value
   * @param maxKm the maxKm value
   *
   * @return the publish result
   */

    UUID publish(ProfileId user, String name, String area, Integer maxKm) {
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
      fields.maxKm = maxKm;
      fields.distanceMode = maxKm == null ? null : "HARD";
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
   * Handles viewer behavior.
   *
   * @param token the token value
   *
   * @return the viewer result
   */

    ResolvedViewer viewer(UUID token) {
      return data.resolve(token).getViewer().orElseThrow();
    }
  /**
   * Handles age contribution behavior.
   *
   * @param token the token value
   *
   * @return the age contribution result
   */

    double ageContribution(UUID token) {
      var snapshot = data.load(viewer(token), LocalDate.now(CLOCK)).getSnapshot().orElseThrow();
      assertEquals(1, snapshot.getSchemaVersion());
      return 3 * snapshot.getViewerPreferences().affinityAt(DiscoveryFeatures.indexOf("age:28"));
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
              policy,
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
   * Handles show behavior.
   *
   * @param token the token value
   * @param card the card value
   *
   * @return the show result
   */

    FeedbackResult show(UUID token, DiscoveryViewModel.Card card) {
      return data.applyFeedback(
          token,
          FeedbackEvent.previewShown(
              UUID.randomUUID(), card.getPreviewToken().orElseThrow(), 1, card.getRenderedKeys()));
    }
  }
}
