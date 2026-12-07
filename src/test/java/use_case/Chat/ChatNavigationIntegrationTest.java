package usecase.chat;

import static org.junit.jupiter.api.Assertions.*;

import dataaccess.chat.ChatDataAccessObject;
import dataaccess.chat.ChatDatabase;
import dataaccess.managematches.MatchDataAccessObject;
import dataaccess.profile.ProfileDataAccessObject;
import dataaccess.profile.ProfileDatabase;
import entity.Profile;
import interfaceadapter.chat.ChatController;
import interfaceadapter.chat.ChatPresenter;
import interfaceadapter.chat.ChatViewModel;
import interfaceadapter.managematches.MatchesController;
import interfaceadapter.managematches.MatchesPresenter;
import interfaceadapter.managematches.MatchesViewModel;
import interfaceadapter.profile.login.LoginToken;
import java.awt.Component;
import java.awt.Container;
import java.time.Instant;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import usecase.managematches.block.BlockInteractor;
import usecase.managematches.listmatches.ListMatchesInteractor;
import usecase.managematches.unmatch.UnmatchInteractor;
import view.chat.ChatView;
import view.managematches.MatchesView;

class ChatNavigationIntegrationTest {
  /**
   * Verifies matches open chat callback shows history and sends text.
   *
   * @throws Exception if matches open chat callback shows history and sends text fails
   */
  @Test
  void matchesOpenChatCallbackShowsHistoryAndSendsText() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          ProfileDataAccessObject profiles = new ProfileDataAccessObject(new ProfileDatabase());
          Profile alice =
              Profile.restore("alice", "secret", "alice@example.com", "5550001", 520000001);
          Profile bob = Profile.restore("bob", "secret", "bob@example.com", "5550002", 520000002);
          profiles.saveProfile(alice);
          profiles.saveProfile(bob);
          MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
          matches.saveMatch(alice.getUserId(), bob.getUserId(), Instant.now());
          LoginToken token = new LoginToken();
          token.setUserId(alice.getUserId());

          MatchesViewModel matchesModel = new MatchesViewModel();
          MatchesPresenter matchesPresenter = new MatchesPresenter(matchesModel);
          MatchesController matchesController =
              new MatchesController(
                  new ListMatchesInteractor(matches, matchesPresenter),
                  new UnmatchInteractor(matches, matchesPresenter),
                  new BlockInteractor(matches, matchesPresenter),
                  token);
          ChatViewModel chatModel = new ChatViewModel();
          ChatController chatController =
              new ChatController(
                  new ChatInteractor(
                      profiles,
                      new ChatDataAccessObject(new ChatDatabase()),
                      matches,
                      matches,
                      new ChatPresenter(chatModel)),
                  token);
          ChatView chatView = new ChatView(chatController, chatModel, () -> {});
          MatchesView matchesView =
              new MatchesView(matchesController, matchesModel, chatController::openConversation);

          matchesController.loadMatches();
          component(matchesView, JList.class).setSelectedIndex(0);
          button(matchesView, "Open chat").doClick();
          assertEquals(bob.getUserId(), chatModel.getConversation().getPartnerUserId());
          JTextField input = component(chatView, JTextField.class);
          input.setText("Hello");
          button(chatView, "Send").doClick();
          assertEquals("You: Hello", component(chatView, JList.class).getModel().getElementAt(0));
          assertEquals("", input.getText());

          matchesController.unmatch(bob.getUserId());
          input.setText("Not sent");
          button(chatView, "Send").doClick();
          assertNull(chatModel.getConversation());
          assertEquals(0, component(chatView, JList.class).getModel().getSize());
          assertFalse(input.isEnabled());
        });
  }
  /**
   * Handles button behavior.
   *
   * @param parent the parent value
   * @param text the text value
   *
   * @return the button result
   */

  private static JButton button(Container parent, String text) {
    for (Component component : parent.getComponents()) {
      if (component instanceof JButton && text.equals(((JButton) component).getText())) {
        return (JButton) component;
      }
      if (component instanceof Container) {
        JButton result = button((Container) component, text);
        if (result != null) {
          return result;
        }
      }
    }
    return null;
  }
  /**
   * Handles component behavior.
   *
   * @param parent the parent value
   * @param type the type value
   */

  private static <T extends Component> T component(Container parent, Class<T> type) {
    for (Component child : parent.getComponents()) {
      if (type.isInstance(child)) {
        return type.cast(child);
      }
      if (child instanceof Container) {
        T result = component((Container) child, type);
        if (result != null) {
          return result;
        }
      }
    }
    return null;
  }
}
