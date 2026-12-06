import java.awt.CardLayout;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;

import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import data_access.Chat.ChatDatabase;
import data_access.Chat.ChatLastMessageDataAccess;
import data_access.Chat.PersistentChatDataAccess;
import data_access.ManageMatches.PersistentMatchDataAccess;
import data_access.Profile.ProfileDataAccessObject;
import data_access.Profile.ProfileDatabase;
import data_access.Profile.ProfileJsonFileStorage;
import interface_adapter.Chat.ChatController;
import interface_adapter.Chat.ChatPresenter;
import interface_adapter.Chat.ChatViewModel;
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
import interface_adapter.Profile.ResetPassword.ResetPasswordController;
import interface_adapter.Profile.ResetPassword.ResetPasswordPresenter;
import interface_adapter.Profile.ResetPassword.ResetPasswordViewModel;
import use_case.Chat.ChatInteractor;
import use_case.ManageMatches.Block.BlockInteractor;
import use_case.ManageMatches.ListMatches.ListMatchesInteractor;
import use_case.ManageMatches.Unmatch.UnmatchInteractor;
import use_case.Profile.CreateProfile.ProfileInteractor;
import use_case.Profile.Login.LoginInteractor;
import use_case.Profile.ResetPassword.ResetPasswordInteractor;
import view.Chat.ChatView;
import view.ManageMatches.MatchesView;
import view.Profile.CreateProfile.ProfileView;
import view.Profile.Home.ProfileHomeView;
import view.Profile.Login.LoginView;
import view.Profile.ResetPassword.ResetPasswordView;

public class Main {
    private static final Path PROFILE_SAVE_FILE = Path.of("profiles.json");
    private static final Path CHAT_SAVE_FILE = Path.of("chats.json");
    private static final Path MATCH_SAVE_FILE = Path.of("matches.json");
    private static final String LOGIN_CARD = "login";
    private static final String HOME_CARD = "home";
    private static final String PROFILE_CARD = "profile";
    private static final String RESET_PASSWORD_CARD = "reset-password";
    private static final String MATCHES_CARD = "matches";
    private static final String CHAT_CARD = "chat";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProfileDatabase profileDatabase = new ProfileDatabase();
            ProfileDataAccessObject profileDataAccess = new ProfileDataAccessObject(profileDatabase);
            ProfileJsonFileStorage profileJsonFileStorage = new ProfileJsonFileStorage(profileDataAccess);
            PersistentChatDataAccess chatDataAccess =
                    new PersistentChatDataAccess(new ChatDatabase(), profileDataAccess, CHAT_SAVE_FILE);
            PersistentMatchDataAccess matchStore =
                    new PersistentMatchDataAccess(profileDataAccess, MATCH_SAVE_FILE);
            try {
                profileJsonFileStorage.loadProfilesFromJson(PROFILE_SAVE_FILE);
                chatDataAccess.load();
                matchStore.load();
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(null,
                        "Could not load application data: " + exception.getMessage(),
                        "Data load error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ProfileViewModel profileViewModel = new ProfileViewModel();
            ProfilePresenter profilePresenter = new ProfilePresenter(profileViewModel);
            ProfileInteractor profileInteractor = new ProfileInteractor(profileDataAccess, profilePresenter);
            ProfileController profileController = new ProfileController(profileInteractor);

            LoginViewModel loginViewModel = new LoginViewModel();
            LoginToken loginToken = new LoginToken();
            LoginPresenter loginPresenter = new LoginPresenter(loginViewModel, loginToken);
            LoginInteractor loginInteractor = new LoginInteractor(profileDataAccess, loginPresenter);
            LoginController loginController = new LoginController(loginInteractor);

            ResetPasswordViewModel resetPasswordViewModel = new ResetPasswordViewModel();
            ResetPasswordPresenter resetPasswordPresenter = new ResetPasswordPresenter(resetPasswordViewModel);
            ResetPasswordInteractor resetPasswordInteractor = new ResetPasswordInteractor(
                    profileDataAccess, resetPasswordPresenter);
            ResetPasswordController resetPasswordController = new ResetPasswordController(resetPasswordInteractor);

            MatchesViewModel matchesViewModel = new MatchesViewModel();
            MatchesPresenter matchesPresenter = new MatchesPresenter(matchesViewModel);
            MatchesController matchesController = new MatchesController(
                    new ListMatchesInteractor(matchStore,
                            new ChatLastMessageDataAccess(chatDataAccess), matchesPresenter),
                    new UnmatchInteractor(matchStore, matchesPresenter),
                    new BlockInteractor(matchStore, matchesPresenter), loginToken);
            ChatViewModel chatViewModel = new ChatViewModel();
            ChatController chatController = new ChatController(
                    new ChatInteractor(profileDataAccess, chatDataAccess,
                            matchStore, matchStore, new ChatPresenter(chatViewModel)),
                    loginToken);

            CardLayout cardLayout = new CardLayout();
            JPanel pages = new JPanel(cardLayout);
            JFrame window = new JFrame();
            Runnable showMatches = () -> {
                matchesController.loadMatches();
                showCard(window, cardLayout, pages, MATCHES_CARD, "Matches");
            };
            LoginView loginView = new LoginView(loginController, loginViewModel,
                    () -> showCard(window, cardLayout, pages, PROFILE_CARD, "Create Profile"),
                    () -> showCard(window, cardLayout, pages, RESET_PASSWORD_CARD, "Reset Password"));
            ProfileHomeView profileHomeView = new ProfileHomeView(section -> {
                if (section == ProfileHomeView.Section.TEXTING) {
                    showMatches.run();
                }
            });
            ProfileView profileView = new ProfileView(profileController, profileViewModel,
                    () -> showCard(window, cardLayout, pages, LOGIN_CARD, "Log in"));
            ResetPasswordView resetPasswordView = new ResetPasswordView(
                    resetPasswordController, resetPasswordViewModel,
                    () -> showCard(window, cardLayout, pages, LOGIN_CARD, "Log in"));
            MatchesView matchesView = new MatchesView(matchesController, matchesViewModel, otherUserId -> {
                chatController.openConversation(otherUserId);
                showCard(window, cardLayout, pages, CHAT_CARD, "Chat");
            });
            ChatView chatView = new ChatView(chatController, chatViewModel, showMatches);
            JPanel matchesPage = new JPanel(new BorderLayout());
            JButton homeButton = new JButton("Back to home");
            homeButton.addActionListener(event -> showCard(window, cardLayout, pages, HOME_CARD, "Home"));
            matchesPage.add(homeButton, BorderLayout.NORTH);
            matchesPage.add(matchesView, BorderLayout.CENTER);
            pages.add(loginView, LOGIN_CARD);
            pages.add(profileHomeView, HOME_CARD);
            pages.add(profileView, PROFILE_CARD);
            pages.add(resetPasswordView, RESET_PASSWORD_CARD);
            pages.add(matchesPage, MATCHES_CARD);
            pages.add(chatView, CHAT_CARD);
            loginViewModel.addPropertyChangeListener(event -> {
                if (loginViewModel.getState().isSuccess()) {
                    showCard(window, cardLayout, pages, HOME_CARD, "Home");
                }
            });
            showCard(window, cardLayout, pages, LOGIN_CARD, "Log in");

            window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            window.setContentPane(pages);
            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent event) {
                    try {
                        profileJsonFileStorage.saveAllProfilesToJson(PROFILE_SAVE_FILE);
                        window.dispose();
                    } catch (IOException exception) {
                        JOptionPane.showMessageDialog(window,
                                "Could not save profiles: " + exception.getMessage(),
                                "Profile save error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }

    private static void showCard(JFrame window, CardLayout cardLayout, JPanel pages,
                                 String cardName, String windowTitle) {
        cardLayout.show(pages, cardName);
        window.setTitle(windowTitle);
    }
}
