package usecase.profile.login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import entity.Profile;
import org.junit.jupiter.api.Test;

class LoginInteractorUnitTest {
  /**
   * Verifies successful login returns the matching profile identity.
   */

  @Test
  void successfulLoginReturnsTheMatchingProfileIdentity() {
    Profile profile = new Profile("alice", "secret", "alice@example.com", "4165551234");
    FakeLoginDataAccess dataAccess = new FakeLoginDataAccess(profile);
    CapturingLoginOutput output = new CapturingLoginOutput();
    LoginInteractor interactor = new LoginInteractor(dataAccess, output);

    interactor.execute(new LoginInputData("alice", "secret"));

    assertEquals("alice", output.successData.getUsername());
    assertEquals(profile.getUserId(), output.successData.getUserId());
    assertNull(output.failureMessage);
  }
  /**
   * Verifies invalid credentials produce afailure without auser identity.
   */

  @Test
  void invalidCredentialsProduceAFailureWithoutAUserIdentity() {
    FakeLoginDataAccess dataAccess =
        new FakeLoginDataAccess(new Profile("alice", "secret", "alice@example.com", "4165551234"));
    CapturingLoginOutput output = new CapturingLoginOutput();
    LoginInteractor interactor = new LoginInteractor(dataAccess, output);

    interactor.execute(new LoginInputData("alice", "wrong"));

    assertNull(output.successData);
    assertEquals("Invalid username or password.", output.failureMessage);
  }

  private static final class FakeLoginDataAccess implements LoginDataAccessInterface {
    private final Profile profile;
  /**
   * Handles fake login data access behavior.
   *
   * @param profile the profile value
   */

    private FakeLoginDataAccess(Profile profile) {
      this.profile = profile;
    }
  /**
   * Handles get profile behavior.
   *
   * @param username the username value
   *
   * @return the get profile result
   */

    @Override
    public Profile getProfile(String username) {
      return profile.getUsername().equals(username) ? profile : null;
    }
  }

  private static final class CapturingLoginOutput implements LoginOutputBoundary {
    private LoginOutputData successData;
    private String failureMessage;
  /**
   * Verifies prepare success view.
   *
   * @param outputData the outputData value
   */

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
      successData = outputData;
      failureMessage = null;
    }
  /**
   * Verifies prepare fail view.
   *
   * @param errorMessage the errorMessage value
   */

    @Override
    public void prepareFailView(String errorMessage) {
      successData = null;
      failureMessage = errorMessage;
    }
  }
}
