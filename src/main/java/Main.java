import dataaccess.PersistentPreferenceDataAccess;
import dataaccess.chat.ChatDatabase;
import dataaccess.chat.ChatLastMessageDataAccess;
import dataaccess.chat.PersistentChatDataAccess;
import dataaccess.discovery.EditPreferenceDataAccess;
import dataaccess.discovery.InMemoryDiscoveryDataAccess;
import dataaccess.discovery.OpenMeteoGeocodingDataAccess;
import dataaccess.discovery.PairDecisionFile;
import dataaccess.discovery.StoredPreferencePublisher;
import dataaccess.managematches.MatchDataAccessObject;
import dataaccess.managematches.PersistentMatchDataAccess;
import dataaccess.profile.ProfileDataAccessObject;
import dataaccess.profile.ProfileDatabase;
import dataaccess.profile.ProfileJsonFileStorage;
import interfaceadapter.chat.ChatController;
import interfaceadapter.chat.ChatPresenter;
import interfaceadapter.chat.ChatViewModel;
import interfaceadapter.managematches.MatchesController;
import interfaceadapter.managematches.MatchesPresenter;
import interfaceadapter.managematches.MatchesViewModel;
import interfaceadapter.profile.createprofile.ProfileController;
import interfaceadapter.profile.createprofile.ProfilePresenter;
import interfaceadapter.profile.createprofile.ProfileViewModel;
import interfaceadapter.profile.editpreference.EditPreferenceController;
import interfaceadapter.profile.login.LoginController;
import interfaceadapter.profile.login.LoginPresenter;
import interfaceadapter.profile.login.LoginToken;
import interfaceadapter.profile.login.LoginViewModel;
import interfaceadapter.profile.resetpassword.ResetPasswordController;
import interfaceadapter.profile.resetpassword.ResetPasswordPresenter;
import interfaceadapter.profile.resetpassword.ResetPasswordViewModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import usecase.chat.ChatInteractor;
import usecase.discovery.EligibilityPolicy;
import usecase.managematches.block.BlockInteractor;
import usecase.managematches.listmatches.ListMatchesInteractor;
import usecase.managematches.unmatch.UnmatchInteractor;
import usecase.profile.createprofile.ProfileInteractor;
import usecase.profile.editpreference.EditPreferenceInteractor;
import usecase.profile.login.LoginInteractor;
import usecase.profile.resetpassword.ResetPasswordInteractor;
import view.chat.ChatView;
import view.explore.ExploreView;
import view.managematches.MatchesView;
import view.profile.createprofile.ProfileView;
import view.profile.editpreference.EditPreferenceView;
import view.profile.home.ProfileHomeView;
import view.profile.login.LoginView;
import view.profile.resetpassword.ResetPasswordView;

/** Represents Main. */
public class Main {
  private static final Path PROFILE_SAVE_FILE = Path.of("profiles.json");
  private static final Path CHAT_SAVE_FILE = Path.of("chats.json");
  private static final Path MATCH_SAVE_FILE = Path.of("matches.json");
  private static final Path PREFERENCE_SAVE_FILE = Path.of("preferences.json");
  private static final Path DISCOVERY_SAVE_FILE = Path.of("discovery.json");
  private static final Path GEOCODING_CACHE_FILE =
      Path.of("build", "explore-demo", "geocoding-cache.properties");
  private static final String LOGIN_CARD = "login";
  private static final String HOME_CARD = "home";
  private static final String PROFILE_CARD = "profile";
  private static final String RESET_PASSWORD_CARD = "reset-password";
  private static final String MATCHES_CARD = "matches";
  private static final String CHAT_CARD = "chat";
  private static final String EXPLORE_CARD = "explore";
  private static final String PREFERENCE_CARD = "preferences";

  /** Creates a new main. */
  public static void main(String[] args) {
    EligibilityPolicy eligibility =
        EligibilityPolicy.withPendingCoordinates(
            CompletableFuture.supplyAsync(
                () ->
                    new OpenMeteoGeocodingDataAccess(
                            GEOCODING_CACHE_FILE, Boolean.getBoolean("team.project.offline"))
                        .loadCoordinates()));
    SwingUtilities.invokeLater(
        () -> {
          ProfileDatabase profileDatabase = new ProfileDatabase();
          ProfileDataAccessObject profileDataAccess = new ProfileDataAccessObject(profileDatabase);
          ProfileJsonFileStorage profileJsonFileStorage =
              new ProfileJsonFileStorage(profileDataAccess);
          PersistentChatDataAccess chatDataAccess =
              new PersistentChatDataAccess(new ChatDatabase(), profileDataAccess, CHAT_SAVE_FILE);
          PersistentMatchDataAccess matchStore =
              new PersistentMatchDataAccess(profileDataAccess, MATCH_SAVE_FILE);
          PersistentPreferenceDataAccess preferenceDataAccess =
              new PersistentPreferenceDataAccess(PREFERENCE_SAVE_FILE);
          Clock discoveryClock = Clock.systemUTC();
          DiscoveryWiring discovery = new DiscoveryWiring(discoveryClock, matchStore, eligibility);
          InMemoryDiscoveryDataAccess discoveryDataAccess = discovery.dataAccess;
          try {
            profileJsonFileStorage.loadProfilesFromJson(PROFILE_SAVE_FILE);
            chatDataAccess.load();
            matchStore.load();
            preferenceDataAccess.load();
            StoredPreferencePublisher.publishAll(discoveryDataAccess, preferenceDataAccess.all());
            discoveryDataAccess.usePersistentDecisions(new PairDecisionFile(DISCOVERY_SAVE_FILE));
          } catch (IOException exception) {
            JOptionPane.showMessageDialog(
                null,
                "Could not load application data: " + exception.getMessage(),
                "Data load error",
                JOptionPane.ERROR_MESSAGE);
            return;
          }

          ProfileViewModel profileViewModel = new ProfileViewModel();
          ProfilePresenter profilePresenter = new ProfilePresenter(profileViewModel);
          ProfileInteractor profileInteractor =
              new ProfileInteractor(profileDataAccess, profilePresenter);
          final ProfileController profileController = new ProfileController(profileInteractor);

          LoginViewModel loginViewModel = new LoginViewModel();
          LoginToken loginToken = new LoginToken();

          final EditPreferenceController editPreferenceController =
              new EditPreferenceController(
                  new EditPreferenceInteractor(
                      new EditPreferenceDataAccess(
                          preferenceDataAccess, discoveryDataAccess, loginToken::getUserId)));
          LoginPresenter loginPresenter = new LoginPresenter(loginViewModel, loginToken);
          LoginInteractor loginInteractor = new LoginInteractor(profileDataAccess, loginPresenter);
          final LoginController loginController = new LoginController(loginInteractor);

          ResetPasswordViewModel resetPasswordViewModel = new ResetPasswordViewModel();
          ResetPasswordPresenter resetPasswordPresenter =
              new ResetPasswordPresenter(resetPasswordViewModel);
          ResetPasswordInteractor resetPasswordInteractor =
              new ResetPasswordInteractor(profileDataAccess, resetPasswordPresenter);
          final ResetPasswordController resetPasswordController =
              new ResetPasswordController(resetPasswordInteractor);

          MatchesViewModel matchesViewModel = new MatchesViewModel();
          MatchesPresenter matchesPresenter = new MatchesPresenter(matchesViewModel);
          final MatchesController matchesController =
              new MatchesController(
                  new ListMatchesInteractor(
                      matchStore, new ChatLastMessageDataAccess(chatDataAccess), matchesPresenter),
                  new UnmatchInteractor(matchStore, matchesPresenter),
                  new BlockInteractor(matchStore, matchesPresenter),
                  loginToken);
          ChatViewModel chatViewModel = new ChatViewModel();
          final ChatController chatController =
              new ChatController(
                  new ChatInteractor(
                      profileDataAccess,
                      chatDataAccess,
                      matchStore,
                      matchStore,
                      new ChatPresenter(chatViewModel)),
                  loginToken);

          CardLayout cardLayout = new CardLayout();
          JPanel pages = new JPanel(cardLayout);
          JFrame window = new JFrame();
          ExploreView exploreView = new ExploreView();

          final AtomicReference<ExploreIntegration> exploreBinding = new AtomicReference<>();

          final AtomicReference<Integer> exploreUserId = new AtomicReference<>();

          JPanel explorePage = new JPanel(new BorderLayout());
          JButton backToHomeButton = new JButton("Back to Home");

          backToHomeButton.addActionListener(
              event -> showCard(window, cardLayout, pages, HOME_CARD, "Home"));

          explorePage.add(backToHomeButton, BorderLayout.NORTH);
          explorePage.add(exploreView, BorderLayout.CENTER);
          Runnable showMatches =
              () -> {
                matchesController.loadMatches();
                showCard(window, cardLayout, pages, MATCHES_CARD, "Matches");
              };
          final LoginView loginView =
              new LoginView(
                  loginController,
                  loginViewModel,
                  () -> showCard(window, cardLayout, pages, PROFILE_CARD, "Create Profile"),
                  () -> showCard(window, cardLayout, pages, RESET_PASSWORD_CARD, "Reset Password"));
          EditPreferenceView editPreferenceView =
              new EditPreferenceView(
                  preference -> {
                    var result = editPreferenceController.execute(preference);

                    if (result.getStatus()
                        == usecase.discovery.ProfileCommitResult.Status.SUCCESS) {

                      JOptionPane.showMessageDialog(window, "Preferences saved successfully.");
                      showCard(window, cardLayout, pages, HOME_CARD, "Home");

                    } else {
                      JOptionPane.showMessageDialog(
                          window,
                          "Unable to save preferences: "
                              + result.getStatus()
                              + "\n"
                              + result.getFieldErrors(),
                          "Preference Error",
                          JOptionPane.ERROR_MESSAGE);
                    }
                  },
                  () -> showCard(window, cardLayout, pages, HOME_CARD, "Home"));
          final ProfileHomeView profileHomeView =
              new ProfileHomeView(
                  section -> {
                    if (section == ProfileHomeView.Section.LOGOUT) {
                      ExploreIntegration previous = exploreBinding.getAndSet(null);

                      if (previous != null) {
                        previous.close();
                      }

                      exploreUserId.set(null);
                      loginToken.clear();
                      showCard(window, cardLayout, pages, LOGIN_CARD, "Log in");

                    } else {
                      if (section == ProfileHomeView.Section.TEXTING) {
                        showMatches.run();

                      } else {
                        if (section == ProfileHomeView.Section.EDIT_PREFERENCE) {
                          Integer userId = loginToken.getUserId();

                          if (userId == null) {
                            showCard(window, cardLayout, pages, LOGIN_CARD, "Log in");
                            return;
                          }

                          editPreferenceView.loadPreference(
                              userId, preferenceDataAccess.getPreference(userId));
                          showCard(window, cardLayout, pages, PREFERENCE_CARD, "Edit Preferences");

                        } else {
                          if (section == ProfileHomeView.Section.MATCHING) {
                            Integer userId = loginToken.getUserId();

                            if (userId == null) {
                              showCard(window, cardLayout, pages, LOGIN_CARD, "Log in");
                              return;
                            }

                            if (exploreBinding.get() == null
                                || !Objects.equals(exploreUserId.get(), userId)) {

                              if (exploreBinding.get() != null) {
                                exploreBinding.get().close();
                              }

                              SignedInDiscovery signedInDiscovery =
                                  new SignedInDiscovery(
                                      loginToken,
                                      discoveryDataAccess,
                                      () ->
                                          JOptionPane.showMessageDialog(
                                              window,
                                              "Complete your preferences before exploring."));

                              exploreBinding.set(
                                  discovery.connectSignedIn(
                                      exploreView,
                                      signedInDiscovery,
                                      () -> {
                                        ExploreIntegration previous =
                                            exploreBinding.getAndSet(null);

                                        if (previous != null) {
                                          previous.close();
                                        }

                                        exploreUserId.set(null);
                                        loginToken.clear();
                                        showCard(window, cardLayout, pages, LOGIN_CARD, "Log in");
                                      }));

                              exploreUserId.set(userId);
                            }
                            showCard(window, cardLayout, pages, EXPLORE_CARD, "Explore");
                          }
                        }
                      }
                    }
                  });
          final ProfileView profileView =
              new ProfileView(
                  profileController,
                  profileViewModel,
                  () -> showCard(window, cardLayout, pages, LOGIN_CARD, "Log in"));
          final ResetPasswordView resetPasswordView =
              new ResetPasswordView(
                  resetPasswordController,
                  resetPasswordViewModel,
                  () -> showCard(window, cardLayout, pages, LOGIN_CARD, "Log in"));
          MatchesView matchesView =
              new MatchesView(
                  matchesController,
                  matchesViewModel,
                  otherUserId -> {
                    chatController.openConversation(otherUserId);
                    showCard(window, cardLayout, pages, CHAT_CARD, "Chat");
                  });
          final ChatView chatView = new ChatView(chatController, chatViewModel, showMatches);
          JPanel matchesPage = new JPanel(new BorderLayout());
          JButton homeButton = new JButton("Back to home");
          homeButton.addActionListener(
              event -> showCard(window, cardLayout, pages, HOME_CARD, "Home"));
          matchesPage.add(homeButton, BorderLayout.NORTH);
          matchesPage.add(matchesView, BorderLayout.CENTER);
          pages.add(loginView, LOGIN_CARD);
          pages.add(profileHomeView, HOME_CARD);
          pages.add(profileView, PROFILE_CARD);
          pages.add(resetPasswordView, RESET_PASSWORD_CARD);
          pages.add(matchesPage, MATCHES_CARD);
          pages.add(chatView, CHAT_CARD);
          pages.add(explorePage, EXPLORE_CARD);
          pages.add(editPreferenceView, PREFERENCE_CARD);
          loginViewModel.addPropertyChangeListener(
              event -> {
                if (loginViewModel.getState().isSuccess()) {
                  showCard(window, cardLayout, pages, HOME_CARD, "Home");
                }
              });
          showCard(window, cardLayout, pages, LOGIN_CARD, "Log in");

          window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
          window.setContentPane(pages);
          window.addWindowListener(
              new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent event) {
                  try {
                    profileJsonFileStorage.saveAllProfilesToJson(PROFILE_SAVE_FILE);

                    ExploreIntegration previous = exploreBinding.getAndSet(null);

                    if (previous != null) {
                      previous.close();
                    }

                    window.dispose();
                  } catch (IOException exception) {
                    JOptionPane.showMessageDialog(
                        window,
                        "Could not save profiles: " + exception.getMessage(),
                        "Profile save error",
                        JOptionPane.ERROR_MESSAGE);
                  }
                }
              });
          window.pack();
          window.setLocationRelativeTo(null);
          window.setVisible(true);
        });
  }

  /** Keeps one distance policy for authenticated selection and card validation. */
  static final class DiscoveryWiring {
    final InMemoryDiscoveryDataAccess dataAccess;
    private final Clock clock;
    private final EligibilityPolicy eligibility;

    DiscoveryWiring(Clock clock, MatchDataAccessObject matchStore, EligibilityPolicy eligibility) {
      this.clock = clock;
      this.eligibility = eligibility;
      this.dataAccess = new InMemoryDiscoveryDataAccess(clock, matchStore, eligibility);
    }

    /**
     * Performs connect signed in.
     *
     * @param requestLogin the request login value
     * @return the requested value
     */
    ExploreIntegration connectSignedIn(
        ExploreView view, SignedInDiscovery session, Runnable requestLogin) {
      return ExploreIntegration.connectSignedIn(
          view,
          session,
          dataAccess,
          dataAccess,
          dataAccess,
          dataAccess,
          eligibility,
          clock,
          requestLogin);
    }
  }

  /**
   * Performs show card.
   *
   * @param windowTitle the window title value
   */
  private static void showCard(
      JFrame window, CardLayout cardLayout, JPanel pages, String cardName, String windowTitle) {
    cardLayout.show(pages, cardName);
    window.setTitle(windowTitle);
  }
}
