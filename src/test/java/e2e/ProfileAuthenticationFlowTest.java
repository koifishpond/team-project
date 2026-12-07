package e2e;

import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import data_access.ManageMatches.MatchDataAccessObject;
import data_access.Profile.ProfileDataAccessObject;
import data_access.Profile.ProfileDatabase;
import entity.Profile;
import interface_adapter.ManageMatches.MatchesController;
import interface_adapter.ManageMatches.MatchesPresenter;
import interface_adapter.ManageMatches.MatchesViewModel;
import interface_adapter.Profile.CreateProfile.ProfileController;
import interface_adapter.Profile.CreateProfile.ProfilePresenter;
import interface_adapter.Profile.CreateProfile.ProfileViewModel;
import interface_adapter.Profile.Login.LoginController;
import interface_adapter.Profile.Login.LoginPresenter;
import interface_adapter.Profile.Login.LoginToken;
import interface_adapter.Profile.Login.LoginViewModel;
import use_case.ManageMatches.Block.BlockInteractor;
import use_case.ManageMatches.ListMatches.ListMatchesInteractor;
import use_case.ManageMatches.Unmatch.UnmatchInteractor;
import use_case.Profile.CreateProfile.ProfileInteractor;
import use_case.Profile.Login.LoginInteractor;
import view.ManageMatches.MatchesView;
import view.Profile.CreateProfile.ProfileView;
import view.Profile.Home.ProfileHomeView;
import view.Profile.Login.LoginView;

class ProfileAuthenticationFlowTest {

    @Test
    void userCanCreateAProfileAndLogInThroughSwingPanels()
            throws InterruptedException, InvocationTargetException {
        AtomicReference<Throwable> failure = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            try {
                runProfileAndLoginFlow();
            } catch (Throwable throwable) {
                failure.set(throwable);
            }
        });

        if (failure.get() != null) {
            throw new AssertionError("Swing profile flow failed", failure.get());
        }
    }

    private void runProfileAndLoginFlow() {
        ProfileDatabase database = new ProfileDatabase();
        ProfileDataAccessObject profileDataAccess = new ProfileDataAccessObject(database);

        ProfileViewModel profileViewModel = new ProfileViewModel();
        ProfilePresenter profilePresenter = new ProfilePresenter(profileViewModel);
        ProfileController profileController = new ProfileController(
                new ProfileInteractor(profileDataAccess, profilePresenter));

        LoginToken loginToken = new LoginToken();
        LoginViewModel loginViewModel = new LoginViewModel();
        LoginPresenter loginPresenter = new LoginPresenter(loginViewModel, loginToken);
        LoginController loginController = new LoginController(
                new LoginInteractor(profileDataAccess, loginPresenter));
        MatchDataAccessObject matchDataAccess = new MatchDataAccessObject(profileDataAccess);
        MatchesViewModel matchesViewModel = new MatchesViewModel();
        MatchesPresenter matchesPresenter = new MatchesPresenter(matchesViewModel);
        MatchesController matchesController = new MatchesController(
            new ListMatchesInteractor(matchDataAccess, matchesPresenter),
            new UnmatchInteractor(matchDataAccess, matchesPresenter),
            new BlockInteractor(matchDataAccess, matchesPresenter),
            loginToken);

        CardLayout cardLayout = new CardLayout();
        JPanel pages = new JPanel(cardLayout);
        ProfileHomeView profileHomeView = new ProfileHomeView(section -> {
            if (section == ProfileHomeView.Section.TEXTING) {
            matchesController.loadMatches();
            cardLayout.show(pages, "matches");
            }
        });
        ProfileView profileView = new ProfileView(
                profileController, profileViewModel, () -> cardLayout.show(pages, "login"));
        LoginView loginView = new LoginView(
                loginController,
                loginViewModel,
                () -> cardLayout.show(pages, "create-profile"),
                () -> { });
            MatchesView matchesView = new MatchesView(
                matchesController, matchesViewModel, userId -> { },
                () -> cardLayout.show(pages, "home"));
        pages.add(loginView, "login");
        pages.add(profileHomeView, "home");
        pages.add(profileView, "create-profile");
            pages.add(matchesView, "matches");
        loginViewModel.addPropertyChangeListener(event -> {
            if (loginViewModel.getState().isSuccess()) {
                cardLayout.show(pages, "home");
            }
        });
        cardLayout.show(pages, "login");

        clickButton(loginView, "Create profile");
        assertTrue(profileView.isVisible());
        List<JTextField> creationFields = findComponents(profileView, JTextField.class);
        creationFields.get(0).setText("alice");
        ((JPasswordField) creationFields.get(1)).setText("secret");
        creationFields.get(2).setText("alice@example.com");
        creationFields.get(3).setText("4165551234");
        clickButton(profileView, "Create profile");

        assertTrue(profileViewModel.getState().isSuccess());
        assertTrue(database.existsByUsername("alice"));
        Profile bob = new Profile("bob", "secret", "bob@example.com", "4165551235");
        profileDataAccess.saveProfile(bob);
        matchDataAccess.saveMatch(database.getProfile("alice").getUserId(), bob.getUserId(), Instant.now());

        clickButton(profileView, "Back to login");
        assertTrue(loginView.isVisible());
        List<JTextField> loginFields = findComponents(loginView, JTextField.class);
        loginFields.get(0).setText("alice");
        ((JPasswordField) loginFields.get(1)).setText("secret");
        clickButton(loginView, "Log in");

        assertTrue(loginViewModel.getState().isSuccess());
        assertEquals(database.getProfile("alice").getUserId(), loginToken.getUserId());
        assertTrue(profileHomeView.isVisible());
        List<JButton> homeButtons = findComponents(profileHomeView, JButton.class);
        assertEquals("Texting", homeButtons.get(0).getText());
        assertEquals("Matching", homeButtons.get(1).getText());
        assertEquals("Edit Preference", homeButtons.get(2).getText());

        clickButton(profileHomeView, "Matching");
        assertTrue(profileHomeView.isVisible());
        assertFalse(matchesView.isVisible());

        clickButton(profileHomeView, "Texting");
        assertTrue(matchesView.isVisible());
        assertEquals(1, matchesViewModel.getState().getRows().size());
        assertEquals("bob", matchesViewModel.getState().getRows().get(0).getDisplayName());

        clickButton(matchesView, "Back to Home");
        assertTrue(profileHomeView.isVisible());
    }

    private void clickButton(Container container, String text) {
        for (JButton button : findComponents(container, JButton.class)) {
            if (text.equals(button.getText())) {
                button.doClick();
                return;
            }
        }
        throw new AssertionError("Button not found: " + text);
    }

    private <T extends Component> List<T> findComponents(Container container, Class<T> componentType) {
        List<T> matches = new ArrayList<>();
        for (Component component : container.getComponents()) {
            if (componentType.isInstance(component)) {
                matches.add(componentType.cast(component));
            }
            if (component instanceof Container) {
                matches.addAll(findComponents((Container) component, componentType));
            }
        }
        return matches;
    }
}