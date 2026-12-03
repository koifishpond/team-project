package app;

import java.time.Instant;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import data_access.ManageMatches.MatchDataAccessObject;
import data_access.Profile.ProfileDataAccessObject;
import data_access.Profile.ProfileDatabase;
import entity.Profile;
import interface_adapter.ManageMatches.MatchesController;
import interface_adapter.ManageMatches.MatchesPresenter;
import interface_adapter.ManageMatches.MatchesViewModel;
import interface_adapter.Profile.Login.LoginToken;
import use_case.ManageMatches.Block.BlockInteractor;
import use_case.ManageMatches.ListMatches.ListMatchesInteractor;
import use_case.ManageMatches.Unmatch.UnmatchInteractor;
import view.ManageMatches.MatchesView;

/**
 * Runs the Matches screen on its own with sample users, logged in as "alice".
 * Until match creation is connected, this is how to demo Review and Manage Matches.
 */
public final class ManageMatchesDemo {
    private ManageMatchesDemo() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProfileDataAccessObject profiles = new ProfileDataAccessObject(new ProfileDatabase());
            Profile alice = addProfile(profiles, "alice", "4165550001");
            Profile bob = addProfile(profiles, "bob", "4165550002");
            Profile cara = addProfile(profiles, "cara", "4165550003");
            Profile dan = addProfile(profiles, "dan", "4165550004");

            MatchDataAccessObject matchStore = new MatchDataAccessObject(profiles);
            matchStore.saveMatch(alice.getUserId(), bob.getUserId(), Instant.parse("2026-11-20T18:00:00Z"));
            matchStore.saveMatch(cara.getUserId(), alice.getUserId(), Instant.parse("2026-11-25T18:00:00Z"));
            matchStore.saveMatch(alice.getUserId(), dan.getUserId(), Instant.parse("2026-12-01T18:00:00Z"));

            LoginToken loginToken = new LoginToken();
            loginToken.setUserId(alice.getUserId());

            MatchesViewModel viewModel = new MatchesViewModel();
            MatchesPresenter presenter = new MatchesPresenter(viewModel);
            MatchesController controller = new MatchesController(
                    new ListMatchesInteractor(matchStore, presenter),
                    new UnmatchInteractor(matchStore, presenter),
                    new BlockInteractor(matchStore, presenter),
                    loginToken);

            JFrame window = new JFrame("Matches");
            MatchesView view = new MatchesView(controller, viewModel, otherUserId ->
                    JOptionPane.showMessageDialog(window,
                            "This will open the chat with " + matchStore.getDisplayName(otherUserId) + ".",
                        "Open chat", JOptionPane.INFORMATION_MESSAGE),
                    window::dispose);

            controller.loadMatches();

            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(view);
            window.setSize(520, 360);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }

    private static Profile addProfile(ProfileDataAccessObject profiles, String username, String phone) {
        Profile profile = new Profile(username, "password", username + "@example.com", phone);
        profiles.saveProfile(profile);
        return profile;
    }
}