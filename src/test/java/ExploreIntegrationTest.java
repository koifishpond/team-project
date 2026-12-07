import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import dataaccess.discovery.InMemoryDiscoveryDataAccess;
import entity.matchmaking.PairState;
import entity.matchmaking.ProfileFields;
import entity.matchmaking.ProfileId;
import interfaceadapter.discovery.DiscoveryViewModel;
import interfaceadapter.profile.login.LoginToken;
import java.awt.event.HierarchyEvent;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import usecase.discovery.DiscoveryDataAccessInterface;
import usecase.discovery.EligibilityPolicy;
import usecase.discovery.NextPreviewOutputData.Status;
import usecase.discovery.ProfileCommitResult;
import view.explore.ExploreView;

class ExploreIntegrationTest {
  /**
   * Verifies empty feed refreshes on reentry in the same discovery session.
   *
   * @throws Exception if empty feed refreshes on reentry in the same discovery session fails
   */
  @Test
  void emptyFeedRefreshesOnReentryInTheSameDiscoverySession() throws Exception {
    Clock clock = Clock.systemUTC();
    InMemoryDiscoveryDataAccess data = new InMemoryDiscoveryDataAccess(clock);
    ProfileId viewer = new ProfileId(100000001);
    ProfileId candidate = new ProfileId(100000002);
    UUID viewerSetup = publish(data, viewer, "Viewer");
    LoginToken login = new LoginToken();
    login.setUserId(viewer.getValue());
    SignedInDiscovery session = new SignedInDiscovery(login, data, () -> {});
    List<UUID> reads = new CopyOnWriteArrayList<>();
    DiscoveryDataAccessInterface feed =
        (resolved, date) -> {
          reads.add(resolved.getDiscoverySessionId());
          return data.load(resolved, date);
        };
    ExploreIntegration[] binding = new ExploreIntegration[1];
    RecordingView[] view = new RecordingView[1];
    SwingUtilities.invokeAndWait(
        () -> {
          view[0] = new RecordingView();
          binding[0] =
              ExploreIntegration.connectSignedIn(
                  view[0],
                  session,
                  feed,
                  data,
                  data,
                  data,
                  new EligibilityPolicy(),
                  clock,
                  () -> {});
        });
    try {
      assertEquals(Status.EMPTY, view[0].awaitResult().getStatus());
      SwingUtilities.invokeAndWait(() -> view[0].navigate(false));
      publish(data, candidate, "Morgan");
      data.setPairState(
          data.resolve(viewerSetup).getViewer().orElseThrow(), candidate, PairState.clear());
      assertEquals(1, reads.size(), "An exhausted feed stays idle while hidden");
      SwingUtilities.invokeAndWait(() -> view[0].navigate(true));
      DiscoveryViewModel result = view[0].awaitResult();
      assertEquals(Status.READY, result.getStatus());
      assertEquals(candidate, result.getCard().orElseThrow().getProfileId());
      assertEquals(List.of(reads.get(0), reads.get(0)), reads);
    } finally {
      SwingUtilities.invokeAndWait(binding[0]::close);
    }
  }
  /**
   * Handles publish behavior.
   *
   * @param data the data value
   * @param owner the owner value
   * @param name the name value
   *
   * @return the publish result
   */

  private static UUID publish(InMemoryDiscoveryDataAccess data, ProfileId owner, String name) {
    UUID token = data.startSession(owner);
    ProfileFields.Input fields = new ProfileFields.Input();
    fields.displayName = name;
    fields.dateOfBirth = LocalDate.of(1998, 1, 1);
    fields.audience = "ANY";
    assertEquals(ProfileCommitResult.Status.SUCCESS, data.createDraft(token).getStatus());
    assertEquals(
        ProfileCommitResult.Status.SUCCESS,
        data.commit(token, owner, 1, InMemoryDiscoveryDataAccess.Operation.SAVE, fields)
            .getStatus());
    assertEquals(
        ProfileCommitResult.Status.SUCCESS,
        data.commit(token, owner, 2, InMemoryDiscoveryDataAccess.Operation.PUBLISH, null)
            .getStatus());
    return token;
  }

  private static final class RecordingView extends ExploreView {
    private final LinkedBlockingQueue<DiscoveryViewModel> results = new LinkedBlockingQueue<>();
    private boolean visible = true;
  /**
   * Handles is showing behavior.
   *
   * @return the is showing result
   */

    @Override
    public boolean isShowing() {
      return visible;
    }
  /**
   * Verifies display discovery result.
   *
   * @param model the model value
   */

    @Override
    public void displayDiscoveryResult(DiscoveryViewModel model) {
      super.displayDiscoveryResult(model);
      results.add(model);
    }
  /**
   * Verifies navigate.
   *
   * @param showing the showing value
   */

    void navigate(boolean showing) {
      visible = showing;
      dispatchEvent(
          new HierarchyEvent(
              this, HierarchyEvent.HIERARCHY_CHANGED, this, null, HierarchyEvent.SHOWING_CHANGED));
    }
  /**
   * Handles await result behavior.
   *
   * @return the await result result
   *
   * @throws InterruptedException if await result fails
   */

    DiscoveryViewModel awaitResult() throws InterruptedException {
      DiscoveryViewModel result = results.poll(5, TimeUnit.SECONDS);
      assertNotNull(result, "Explore should render a result");
      return result;
    }
  }
}
