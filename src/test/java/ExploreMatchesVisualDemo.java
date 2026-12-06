import data_access.ManageMatches.MatchDataAccessObject;
import data_access.Profile.ProfileDataAccessObject;
import data_access.Profile.ProfileDatabase;
import data_access.discovery.InMemoryDiscoveryDataAccess;
import entity.Profile;
import entity.matchmaking.ProfileFields;
import entity.matchmaking.ProfileId;
import interface_adapter.ManageMatches.MatchesController;
import interface_adapter.ManageMatches.MatchesPresenter;
import interface_adapter.ManageMatches.MatchesViewModel;
import interface_adapter.Profile.Login.LoginToken;
import use_case.ManageMatches.Block.BlockInteractor;
import use_case.ManageMatches.ListMatches.ListMatchesInteractor;
import use_case.ManageMatches.Unmatch.UnmatchInteractor;
import use_case.discovery.EligibilityPolicy;
import use_case.discovery.ProfileCommitResult;
import view.Explore.ExploreView;
import view.ManageMatches.MatchesView;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Demonstrates reciprocal likes, matches, unmatching and blocking.
 * Uses isolated sample accounts for manual integration testing.
 */
public final class ExploreMatchesVisualDemo {

    private ExploreMatchesVisualDemo() {
    }

    public static void main(final String[] args) {
        SwingUtilities.invokeLater(ExploreMatchesVisualDemo::launch);
    }

    private static void launch() {
        Clock clock = Clock.systemUTC();

        ProfileDataAccessObject profiles =
                new ProfileDataAccessObject(new ProfileDatabase());

        Profile alex = addProfile(profiles, "Alex", "4165550001");
        Profile morgan = addProfile(profiles, "Morgan", "4165550002");

        MatchDataAccessObject matchStore =
                new MatchDataAccessObject(profiles);

        InMemoryDiscoveryDataAccess discovery =
                new InMemoryDiscoveryDataAccess(clock, matchStore);

        publish(discovery, alex);
        publish(discovery, morgan);

        LoginToken loginToken = new LoginToken();
        loginToken.setUserId(alex.getUserId());

        JFrame window = new JFrame("Explore and Matches Visual Test");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        CardLayout layout = new CardLayout();
        JPanel pages = new JPanel(layout);

        ExploreView exploreView = new ExploreView();

        MatchesViewModel matchesViewModel = new MatchesViewModel();
        MatchesPresenter presenter =
                new MatchesPresenter(matchesViewModel);

        MatchesController matchesController = new MatchesController(
                new ListMatchesInteractor(matchStore, presenter),
                new UnmatchInteractor(matchStore, presenter),
                new BlockInteractor(matchStore, presenter),
                loginToken
        );

        MatchesView matchesView = new MatchesView(
                matchesController,
                matchesViewModel,
                otherUserId -> JOptionPane.showMessageDialog(
                        window, "Chat is outside this test."),
                () -> layout.show(pages, "home")
        );

        ExploreIntegration[] binding = new ExploreIntegration[1];

        Runnable connectExplore = () -> {
            if (binding[0] == null) {
                SignedInDiscovery session = new SignedInDiscovery(
                        loginToken,
                        discovery,
                        () -> JOptionPane.showMessageDialog(
                                window, "Profile setup required.")
                );

                binding[0] = ExploreIntegration.connectSignedIn(
                        exploreView,
                        session,
                        discovery,
                        discovery,
                        discovery,
                        discovery,
                        new EligibilityPolicy(),
                        clock,
                        () -> layout.show(pages, "home")
                );
            }

            layout.show(pages, "explore");
        };

        JLabel accountLabel = new JLabel("Current account: Alex");

        JButton switchAccount = new JButton("Switch account");
        switchAccount.addActionListener(event -> {
            if (binding[0] != null) {
                binding[0].close();
                binding[0] = null;
            }

            boolean isAlex =
                    loginToken.getUserId() == alex.getUserId();

            Profile next = isAlex ? morgan : alex;

            loginToken.setUserId(next.getUserId());
            accountLabel.setText(
                    "Current account: " + next.getUsername());
        });

        JButton exploreButton = new JButton("Explore");
        exploreButton.addActionListener(event -> connectExplore.run());

        JButton matchesButton = new JButton("Manage Matches");
        matchesButton.addActionListener(event -> {
            matchesController.loadMatches();
            layout.show(pages, "matches");
        });

        JPanel home = new JPanel(new GridLayout(4, 1, 8, 8));
        home.add(accountLabel);
        home.add(switchAccount);
        home.add(exploreButton);
        home.add(matchesButton);

        JPanel explorePage = new JPanel(new BorderLayout());

        JButton back = new JButton("Back to Home");
        back.addActionListener(event -> layout.show(pages, "home"));

        explorePage.add(back, BorderLayout.NORTH);
        explorePage.add(exploreView, BorderLayout.CENTER);

        pages.add(home, "home");
        pages.add(explorePage, "explore");
        pages.add(matchesView, "matches");

        window.setContentPane(pages);
        window.setSize(900, 600);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private static Profile addProfile(
            final ProfileDataAccessObject profiles,
            final String username,
            final String phone) {

        Profile profile = new Profile(
                username,
                "password",
                username.toLowerCase() + "@example.com",
                phone
        );

        profiles.saveProfile(profile);
        return profile;
    }

    private static void publish(
            final InMemoryDiscoveryDataAccess discovery,
            final Profile profile) {

        ProfileId id = new ProfileId(profile.getUserId());
        UUID token = discovery.startSession(id);

        try {
            requireSuccess(discovery.createDraft(token));

            ProfileFields.Input input = new ProfileFields.Input();
            input.displayName = profile.getUsername();
            input.dateOfBirth = LocalDate.of(2000, 4, 12);
            input.audience = "ANY";
            input.locationArea = "TORONTO";
            input.bio = "Test profile for " + profile.getUsername();

            requireSuccess(discovery.commit(
                    token, id, 1,
                    InMemoryDiscoveryDataAccess.Operation.SAVE,
                    input
            ));

            requireSuccess(discovery.commit(
                    token, id, 2,
                    InMemoryDiscoveryDataAccess.Operation.PUBLISH,
                    null
            ));
        } finally {
            discovery.endSession(token);
        }
    }

    private static void requireSuccess(final ProfileCommitResult result) {
        if (result.getStatus() != ProfileCommitResult.Status.SUCCESS) {
            throw new IllegalStateException(
                    "Fixture setup failed: " + result.getStatus());
        }
    }
}
