import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import entity.matchmaking.GeoDistance.Coordinates;
import entity.matchmaking.LocationArea;
import interfaceadapter.discovery.DiscoveryViewModel;
import interfaceadapter.discovery.DiscoveryViewModel.Card;
import java.time.Clock;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import usecase.discovery.EligibilityPolicy;
import view.explore.ExploreView;

class ExploreDemoTest {
  /**
   * Verifies configured launch uses the same distance for ranking and the issued preview.
   *
   * @throws Exception if configured launch uses the same distance for ranking and the issued preview fails
   */
  @Test
  void configuredLaunchUsesTheSameDistanceForRankingAndTheIssuedPreview() throws Exception {
    // Put the two demo city centres at the same point. Morgan ties Casey on distance
    // after Taylor is passed and wins by profile ID. Bundled coordinates rank Casey first.
    Coordinates centre = new Coordinates(43.70, -79.40);
    EligibilityPolicy eligibility =
        new EligibilityPolicy(
            () -> Map.of(LocationArea.TORONTO, centre, LocationArea.MISSISSAUGA, centre));
    var cards = new LinkedBlockingQueue<Card>();
    RecordingView[] view = new RecordingView[1];
    SwingUtilities.invokeAndWait(
        () -> {
          view[0] = new RecordingView(cards);
          ExploreDemo.connectDemo(view[0], Clock.systemUTC(), eligibility);
        });

    assertEquals("Taylor", nextCard(cards).getDisplayName());
    SwingUtilities.invokeAndWait(() -> view[0].interaction.accept("PASS"));
    Card next = nextCard(cards);
    assertEquals("Morgan", next.getDisplayName());
    assertEquals("Same area", next.getDistanceLabel().orElseThrow());
  }
  /**
   * Handles next card behavior.
   *
   * @param cards the cards value
   *
   * @return the next card result
   *
   * @throws InterruptedException if next card fails
   */

  private static Card nextCard(LinkedBlockingQueue<Card> cards) throws InterruptedException {
    Card card = cards.poll(5, TimeUnit.SECONDS);
    assertNotNull(card, "Explore should issue and acknowledge a demo card");
    return card;
  }

  private static final class RecordingView extends ExploreView {
    private final LinkedBlockingQueue<Card> cards;
    private final Set<UUID> rendered = new HashSet<>();
    private Consumer<String> interaction;

    RecordingView(LinkedBlockingQueue<Card> cards) {
      this.cards = cards;
    }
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
   * Verifies set interaction listener.
   *
   * @param listener the listener value
   */

    @Override
    public void setInteractionListener(Consumer<String> listener) {
      interaction = listener;
    }
  /**
   * Verifies display discovery result.
   *
   * @param model the model value
   */

    @Override
    public void displayDiscoveryResult(DiscoveryViewModel model) {
      model
          .getCard()
          .ifPresent(
              card -> {
                if (!rendered.add(card.getPreviewToken().orElseThrow())) {
                  cards.add(card); // The binding displays the card again after its render receipt.
                }
              });
    }
  }
}
