import static org.junit.jupiter.api.Assertions.*;

import dataaccess.discovery.InMemoryDiscoveryDataAccess;
import entity.matchmaking.PairState;
import entity.matchmaking.ProfileFields;
import entity.matchmaking.ProfileId;
import interfaceadapter.profile.login.LoginToken;
import java.awt.Component;
import java.awt.Container;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import usecase.discovery.EligibilityPolicy;
import usecase.discovery.FeedbackDataAccessInterface;
import usecase.discovery.FeedbackEvent;
import usecase.discovery.FeedbackResult;
import usecase.discovery.ProfileCommitResult;
import view.explore.ExploreView;

class ExploreFeedbackIntegrationTest {
  /**
   * Verifies reaction buttons send correct actions.
   *
   * @throws Exception if reaction buttons send correct actions fails
   */

  @Test
  void reactionButtonsSendCorrectActions() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          ExploreView view = new ExploreView();
          AtomicReference<String> action = new AtomicReference<>();

          view.setInteractionListener(action::set);
          view.showCandidate("Taylor", 28, "Example bio", "Music", "Within 10 km");

          assertAction(view, action, "Like", "LIKE");
          assertAction(view, action, "Pass", "PASS");
          assertAction(view, action, "Recommend Less", "RECOMMEND_LESS");
          assertAction(view, action, "Dislike", "DISLIKE");
          assertAction(view, action, "Skip", "REFRESH");
          assertAction(view, action, "Open Profile", "OPEN_PROFILE");
        });
  }
  /**
   * Handles assert action behavior.
   */

  private static void assertAction(
      ExploreView view, AtomicReference<String> action, String buttonText, String expectedAction) {

    JButton button = findButton(view, buttonText);
    assertNotNull(button, "Missing button: " + buttonText);
    assertTrue(button.isEnabled());

    action.set(null);
    button.doClick(0);

    assertEquals(expectedAction, action.get());
  }
  /**
   * Handles find button behavior.
   *
   * @param parent the parent value
   * @param text the text value
   *
   * @return the find button result
   */

  private static JButton findButton(Container parent, String text) {
    for (Component component : parent.getComponents()) {
      if (component instanceof JButton) {
        JButton button = (JButton) component;
        if (text.equals(button.getText())) {
          return button;
        }
      }

      if (component instanceof Container) {
        JButton result = findButton((Container) component, text);
        if (result != null) {
          return result;
        }
      }
    }
    return null;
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
  /**
   * Verifies like retry reuses original event.
   *
   * @throws Exception if like retry reuses original event fails
   */

  @Test
  void likeRetryReusesOriginalEvent() throws Exception {
    Clock clock = Clock.systemUTC();
    InMemoryDiscoveryDataAccess data = new InMemoryDiscoveryDataAccess(clock);

    ProfileId viewer = new ProfileId(100000001);
    ProfileId candidate = new ProfileId(100000002);

    UUID viewerSetup = publish(data, viewer, "Viewer");
    publish(data, candidate, "Taylor");

    data.setPairState(
        data.resolve(viewerSetup).getViewer().orElseThrow(), candidate, PairState.clear());

    LoginToken login = new LoginToken();
    login.setUserId(viewer.getValue());

    SignedInDiscovery session = new SignedInDiscovery(login, data, () -> {});

    LinkedBlockingQueue<FeedbackEvent> events = new LinkedBlockingQueue<>();

    AtomicBoolean firstLike = new AtomicBoolean(true);

    FeedbackDataAccessInterface feedback =
        (token, event) -> {
          FeedbackResult result = data.applyFeedback(token, event);

          if (event.type() == FeedbackEvent.Type.LIKE) {
            assertEquals(
                firstLike.get() ? FeedbackResult.APPLIED : FeedbackResult.DUPLICATE, result);
          }

          events.add(event);

          if (event.type() == FeedbackEvent.Type.LIKE && firstLike.getAndSet(false)) {
            return FeedbackResult.RETRYABLE_FAILURE;
          }

          return result;
        };

    ExploreView[] view = new ExploreView[1];
    ExploreIntegration[] binding = new ExploreIntegration[1];

    SwingUtilities.invokeAndWait(
        () -> {
          view[0] =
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
              };

          binding[0] =
              ExploreIntegration.connectSignedIn(
                  view[0],
                  session,
                  data,
                  data,
                  data,
                  feedback,
                  new EligibilityPolicy(),
                  clock,
                  () -> {});
        });

    try {
      FeedbackEvent shown = events.poll(5, TimeUnit.SECONDS);
      assertNotNull(shown);
      assertEquals(FeedbackEvent.Type.PREVIEW_SHOWN, shown.type());

      clickWhenReady(view[0], "Like");

      FeedbackEvent original = events.poll(5, TimeUnit.SECONDS);
      assertNotNull(original);
      assertEquals(FeedbackEvent.Type.LIKE, original.type());
      assertEquals(shown.exposureId(), original.exposureId());

      clickWhenReady(view[0], "Retry");

      FeedbackEvent retried = events.poll(5, TimeUnit.SECONDS);
      assertNotNull(retried);
      assertEquals(original.id(), retried.id());
      assertEquals(original.exposureId(), retried.exposureId());
      assertEquals(original.type(), retried.type());

    } finally {
      SwingUtilities.invokeAndWait(binding[0]::close);
    }
  }
  /**
   * Handles click when ready behavior.
   *
   * @param view the view value
   * @param text the text value
   *
   * @throws Exception if click when ready fails
   */

  private static void clickWhenReady(ExploreView view, String text) throws Exception {

    AtomicBoolean clicked = new AtomicBoolean(false);
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);

    while (!clicked.get() && System.nanoTime() < deadline) {
      SwingUtilities.invokeAndWait(
          () -> {
            JButton button = findButton(view, text);

            if (button != null && button.isVisible() && button.isEnabled()) {
              button.doClick(0);
              clicked.set(true);
            }
          });

      if (!clicked.get()) {
        Thread.sleep(20);
      }
    }

    assertTrue(clicked.get(), "Button not ready: " + text);
  }
}
