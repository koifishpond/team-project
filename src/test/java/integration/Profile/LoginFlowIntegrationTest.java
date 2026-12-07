package integration.profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dataaccess.profile.ProfileDataAccessObject;
import dataaccess.profile.ProfileDatabase;
import dataaccess.profile.ProfileJsonFileStorage;
import entity.Profile;
import interfaceadapter.profile.login.LoginController;
import interfaceadapter.profile.login.LoginPresenter;
import interfaceadapter.profile.login.LoginToken;
import interfaceadapter.profile.login.LoginViewModel;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.profile.login.LoginInteractor;

class LoginFlowIntegrationTest {
  /**
   * Verifies loads saved profile and logs in through real data access.
   *
   * @throws IOException if loads saved profile and logs in through real data access fails
   */

  @TempDir Path temporaryDirectory;

  @Test
  void loadsSavedProfileAndLogsInThroughRealDataAccess() throws IOException {
    ProfileDatabase savedDatabase = new ProfileDatabase();
    Profile savedProfile = new Profile("alice", "secret", "alice@example.com", "4165551234");
    savedDatabase.saveProfile(savedProfile);
    Path saveFile = temporaryDirectory.resolve("profiles.json");
    new ProfileJsonFileStorage(new ProfileDataAccessObject(savedDatabase))
        .saveAllProfilesToJson(saveFile);

    ProfileDatabase loadedDatabase = new ProfileDatabase();
    ProfileDataAccessObject profileDataAccess = new ProfileDataAccessObject(loadedDatabase);
    new ProfileJsonFileStorage(profileDataAccess).loadProfilesFromJson(saveFile);

    LoginToken loginToken = new LoginToken();
    LoginViewModel viewModel = new LoginViewModel();
    LoginPresenter presenter = new LoginPresenter(viewModel, loginToken);
    LoginInteractor interactor = new LoginInteractor(profileDataAccess, presenter);
    LoginController controller = new LoginController(interactor);

    controller.login("alice", "secret");

    assertTrue(viewModel.getState().isSuccess());
    assertEquals(savedProfile.getUserId(), loginToken.getUserId());
  }
}
