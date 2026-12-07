package app;

import dataaccess.chat.ChatDataAccessObject;
import dataaccess.chat.ChatDatabase;
import dataaccess.chat.ChatLastMessageDataAccess;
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
import java.awt.CardLayout;
import java.time.Instant;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import usecase.chat.ChatInteractor;
import usecase.managematches.block.BlockInteractor;
import usecase.managematches.listmatches.ListMatchesInteractor;
import usecase.managematches.unmatch.UnmatchInteractor;
import view.chat.ChatView;
import view.managematches.MatchesView;

/**
 * Runs the Matches screen on its own with sample users, logged in as "alice". Until match creation
 * is connected, this is how to demo Review and Manage Matches.
 */
public final class ManageMatchesDemo {
  private ManageMatchesDemo() {}

  /** Runs the application entry point. */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          ProfileDataAccessObject profiles = new ProfileDataAccessObject(new ProfileDatabase());
          Profile alice = addProfile(profiles, "alice", "4165550001");
          Profile bob = addProfile(profiles, "bob", "4165550002");
          Profile cara = addProfile(profiles, "cara", "4165550003");
          Profile dan = addProfile(profiles, "dan", "4165550004");

          MatchDataAccessObject matchStore = new MatchDataAccessObject(profiles);
          matchStore.saveMatch(
              alice.getUserId(), bob.getUserId(), Instant.parse("2026-11-20T18:00:00Z"));
          matchStore.saveMatch(
              cara.getUserId(), alice.getUserId(), Instant.parse("2026-11-25T18:00:00Z"));
          matchStore.saveMatch(
              alice.getUserId(), dan.getUserId(), Instant.parse("2026-12-01T18:00:00Z"));

          LoginToken loginToken = new LoginToken();
          loginToken.setUserId(alice.getUserId());

          ChatDataAccessObject chatData = new ChatDataAccessObject(new ChatDatabase());
          MatchesViewModel viewModel = new MatchesViewModel();
          MatchesPresenter presenter = new MatchesPresenter(viewModel);
          MatchesController controller =
              new MatchesController(
                  new ListMatchesInteractor(
                      matchStore, new ChatLastMessageDataAccess(chatData), presenter),
                  new UnmatchInteractor(matchStore, presenter),
                  new BlockInteractor(matchStore, presenter),
                  loginToken);

          final JFrame window = new JFrame("Matches");
          ChatViewModel chatViewModel = new ChatViewModel();
          ChatController chatController =
              new ChatController(
                  new ChatInteractor(
                      profiles, chatData, matchStore, matchStore, new ChatPresenter(chatViewModel)),
                  loginToken);
          CardLayout layout = new CardLayout();
          JPanel pages = new JPanel(layout);
          MatchesView view =
              new MatchesView(
                  controller,
                  viewModel,
                  otherUserId -> {
                    chatController.openConversation(otherUserId);
                    layout.show(pages, "chat");
                  });
          ChatView chatView =
              new ChatView(
                  chatController,
                  chatViewModel,
                  () -> {
                    controller.loadMatches();
                    layout.show(pages, "matches");
                  });
          pages.add(view, "matches");
          pages.add(chatView, "chat");

          controller.loadMatches();

          window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          window.setContentPane(pages);
          window.setSize(520, 360);
          window.setLocationRelativeTo(null);
          window.setVisible(true);
        });
  }

  /**
   * Adds profile.
   *
   * @param phone the phone value
   * @return the requested value
   */
  private static Profile addProfile(
      ProfileDataAccessObject profiles, String username, String phone) {
    Profile profile = new Profile(username, "password", username + "@example.com", phone);
    profiles.saveProfile(profile);
    return profile;
  }
}
