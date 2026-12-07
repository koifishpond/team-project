package interfaceadapter.profile.createprofile;

import usecase.profile.createprofile.ProfileInputBoundary;
import usecase.profile.createprofile.ProfileInputData;

/** Represents ProfileController. */
public class ProfileController {
  private final ProfileInputBoundary profileInputBoundary;

  /**
   * Creates a new ProfileController.
    *
   * @param profileInputBoundary the profile input boundary
   */
  public ProfileController(ProfileInputBoundary profileInputBoundary) {
    this.profileInputBoundary = profileInputBoundary;
  }

  /**
   * Creates profile.
    *
   * @param username the username
   * @param password the password
   * @param email the email
   * @param phoneNumber the phone number
   */
  public void createProfile(String username, String password, String email, String phoneNumber) {
    profileInputBoundary.execute(new ProfileInputData(username, password, email, phoneNumber));
  }
}
