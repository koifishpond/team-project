package interfaceadapter.profile.createprofile;

import usecase.profile.createprofile.ProfileInputBoundary;
import usecase.profile.createprofile.ProfileInputData;

/** Represents ProfileController. */
public class ProfileController {
  private final ProfileInputBoundary profileInputBoundary;

  public ProfileController(ProfileInputBoundary profileInputBoundary) {
    this.profileInputBoundary = profileInputBoundary;
  }

  public void createProfile(String username, String password, String email, String phoneNumber) {
    profileInputBoundary.execute(new ProfileInputData(username, password, email, phoneNumber));
  }
}
