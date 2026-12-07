import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dataaccess.discovery.InMemoryDiscoveryDataAccess;
import dataaccess.managematches.MatchDataAccessObject;
import dataaccess.profile.ProfileDataAccessObject;
import dataaccess.profile.ProfileDatabase;
import entity.matchmaking.GeoDistance;
import entity.matchmaking.GeoDistance.Coordinates;
import entity.matchmaking.LocationArea;
import entity.matchmaking.ProfileFields;
import entity.matchmaking.ProfileId;
import interfaceadapter.discovery.DiscoveryViewModel;
import interfaceadapter.profile.login.LoginToken;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import usecase.discovery.EligibilityPolicy;
import usecase.discovery.NextPreviewOutputData.Status;
import usecase.discovery.ProfileCommitResult;
import view.explore.ExploreView;

class MainDiscoveryWiringTest {
  /**
   * Verifies signed in binding can start while city coordinates load.
   *
   * @throws Exception if signed in binding can start while city coordinates load fails
   */

  @Test
  void signedInBindingCanStartWhileCityCoordinatesLoad() throws Exception {
    Coordinates toronto = new Coordinates(43.65, -79.38);
    Coordinates mississauga = new Coordinates(43.65, -79.39);
    CompletableFuture<Map<LocationArea, Coordinates>> verifiedCoordinates =
        new CompletableFuture<>();
    EligibilityPolicy policy = EligibilityPolicy.withPendingCoordinates(verifiedCoordinates);
    Clock clock = Clock.fixed(Instant.parse("2026-12-06T16:00:00Z"), ZoneOffset.UTC);
    MatchDataAccessObject matches =
        new MatchDataAccessObject(new ProfileDataAccessObject(new ProfileDatabase()));
    Main.DiscoveryWiring wiring = new Main.DiscoveryWiring(clock, matches, policy);
    ProfileId alex = new ProfileId(100000001);
    ProfileId morgan = new ProfileId(100000002);

    // The 5 km hard limit admits the injected distance. Bundled centres exclude this pair.
    publish(wiring.dataAccess, alex, "Alex", "TORONTO", 5);
    publish(wiring.dataAccess, morgan, "Morgan", "MISSISSAUGA", null);
    LoginToken login = new LoginToken();
    login.setUserId(alex.getValue());
    SignedInDiscovery session = new SignedInDiscovery(login, wiring.dataAccess, () -> {});
    LinkedBlockingQueue<DiscoveryViewModel> models = new LinkedBlockingQueue<>();
    ExploreIntegration[] binding = new ExploreIntegration[1];
    CountDownLatch bound = new CountDownLatch(1);

    SwingUtilities.invokeLater(
        () -> {
          binding[0] =
              wiring.connectSignedIn(
                  new ExploreView() {
  /**
   * Handles is showing behavior.
   *
   * @return the is showing result
   */
                    @Override
                    public boolean isShowing() {
                      return true;
                    }
  /**
   * Verifies display discovery result.
   *
   * @param model the model value
   */

                    @Override
                    public void displayDiscoveryResult(DiscoveryViewModel model) {
                      models.add(model);
                    }
                  },
                  session,
                  () -> {});
          bound.countDown();
        });

    try {
      assertTrue(
          bound.await(5, TimeUnit.SECONDS), "Explore setup must not wait for coordinates on Swing");
      verifiedCoordinates.complete(
          Map.of(LocationArea.TORONTO, toronto, LocationArea.MISSISSAUGA, mississauga));
      DiscoveryViewModel issued = models.poll(5, TimeUnit.SECONDS);
      assertNotNull(issued, "The signed-in binding should issue a preview");
      assertEquals(Status.READY, issued.getStatus());
      var card = issued.getCard().orElseThrow();
      assertEquals(morgan, card.getProfileId());
      assertEquals("Within 5 km", card.getDistanceLabel().orElseThrow());

      // The binding renders the card again once the preview acknowledgement is accepted.
      DiscoveryViewModel acknowledged = models.poll(5, TimeUnit.SECONDS);
      assertNotNull(acknowledged, "The preview should pass the action recheck");
      assertEquals(card.getPreviewToken(), acknowledged.getCard().orElseThrow().getPreviewToken());
      var detail =
          wiring
              .dataAccess
              .authorizeDetail(session.token(), card.getPreviewToken().orElseThrow())
              .getDetail()
              .orElseThrow();
      assertEquals(
          OptionalInt.of(GeoDistance.between(toronto, mississauga)), detail.getDistanceMetres());
    } finally {
      verifiedCoordinates.complete(Map.of());
      SwingUtilities.invokeAndWait(
          () -> {
            if (binding[0] != null) {
              binding[0].close();
            }
          });
    }
  }
  /**
   * Handles publish behavior.
   */

  private static void publish(
      InMemoryDiscoveryDataAccess discovery,
      ProfileId owner,
      String name,
      String city,
      Integer maxKm) {
    UUID token = discovery.startSession(owner);
    ProfileFields.Input fields = new ProfileFields.Input();
    fields.displayName = name;
    fields.dateOfBirth = LocalDate.of(1998, 1, 1);
    fields.audience = "ANY";
    fields.locationArea = city;
    if (maxKm != null) {
      fields.maxKm = maxKm;
      fields.distanceMode = "HARD";
    }
    try {
      assertEquals(ProfileCommitResult.Status.SUCCESS, discovery.createDraft(token).getStatus());
      assertEquals(
          ProfileCommitResult.Status.SUCCESS,
          discovery
              .commit(token, owner, 1, InMemoryDiscoveryDataAccess.Operation.SAVE, fields)
              .getStatus());
      assertEquals(
          ProfileCommitResult.Status.SUCCESS,
          discovery
              .commit(token, owner, 2, InMemoryDiscoveryDataAccess.Operation.PUBLISH, null)
              .getStatus());
    } finally {
      discovery.endSession(token);
    }
  }
}
