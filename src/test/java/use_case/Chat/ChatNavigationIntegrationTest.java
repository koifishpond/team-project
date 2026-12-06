package use_case.Chat;

import data_access.Chat.ChatDataAccessObject;
import data_access.Chat.ChatDatabase;
import data_access.ManageMatches.MatchDataAccessObject;
import data_access.Profile.ProfileDataAccessObject;
import data_access.Profile.ProfileDatabase;
import entity.Profile;
import interface_adapter.Chat.ChatController;
import interface_adapter.Chat.ChatPresenter;
import interface_adapter.Chat.ChatViewModel;
import interface_adapter.ManageMatches.MatchesController;
import interface_adapter.ManageMatches.MatchesPresenter;
import interface_adapter.ManageMatches.MatchesViewModel;
import interface_adapter.Profile.Login.LoginToken;
import org.junit.jupiter.api.Test;
import use_case.ManageMatches.Block.BlockInteractor;
import use_case.ManageMatches.ListMatches.ListMatchesInteractor;
import use_case.ManageMatches.Unmatch.UnmatchInteractor;
import view.Chat.ChatView;
import view.ManageMatches.MatchesView;

import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ChatNavigationIntegrationTest {
    @Test
    void matchesOpenChatCallbackShowsHistoryAndSendsText() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ProfileDataAccessObject profiles = new ProfileDataAccessObject(new ProfileDatabase());
            Profile alice = Profile.restore("alice", "secret", "alice@example.com", "5550001", 520000001);
            Profile bob = Profile.restore("bob", "secret", "bob@example.com", "5550002", 520000002);
            profiles.saveProfile(alice);
            profiles.saveProfile(bob);
            MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
            matches.saveMatch(alice.getUserId(), bob.getUserId(), Instant.now());
            LoginToken token = new LoginToken();
            token.setUserId(alice.getUserId());

            MatchesViewModel matchesModel = new MatchesViewModel();
            MatchesPresenter matchesPresenter = new MatchesPresenter(matchesModel);
            MatchesController matchesController = new MatchesController(
                    new ListMatchesInteractor(matches, matchesPresenter),
                    new UnmatchInteractor(matches, matchesPresenter),
                    new BlockInteractor(matches, matchesPresenter), token);
            ChatViewModel chatModel = new ChatViewModel();
            ChatController chatController = new ChatController(new ChatInteractor(
                    profiles, new ChatDataAccessObject(new ChatDatabase()),
                    matches, matches, new ChatPresenter(chatModel)), token);
            ChatView chatView = new ChatView(chatController, chatModel, () -> { });
            MatchesView matchesView = new MatchesView(matchesController, matchesModel,
                    chatController::openConversation);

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
