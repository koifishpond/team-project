package dataaccess.profile;

import entity.Profile;
import java.util.List;
import usecase.profile.ProfileDataAccessInterface;
import usecase.profile.login.LoginDataAccessInterface;

/** Represents ProfileDataAccessObject. */
public class ProfileDataAccessObject
    implements ProfileDataAccessInterface, LoginDataAccessInterface {
  private final ProfileDatabase profileDatabase;

  /**
   * Creates a new ProfileDataAccessObject instance.
   *
   * @param profileDatabase the profile database value
   */
  public ProfileDataAccessObject(ProfileDatabase profileDatabase) {
    this.profileDatabase = profileDatabase;
  }

  @Override
  public Profile getProfile(String username) {
    return profileDatabase.getProfile(username);
  }

  @Override
  public Profile getProfileByUserId(int userId) {
    return profileDatabase.getProfileByUserId(userId);
  }

  @Override
  public List<Profile> getAllProfiles() {
    return profileDatabase.getAllProfiles();
  }

  @Override
  public void saveProfile(Profile profile) {
    profileDatabase.saveProfile(profile);
  }

  @Override
  public boolean existsByUsername(String username) {
    return profileDatabase.existsByUsername(username);
  }

  @Override
  public boolean existsByEmail(String email) {
    return profileDatabase.existsByEmail(email);
  }

  @Override
  public boolean existsByPhoneNumber(String phoneNumber) {
    return profileDatabase.existsByPhoneNumber(phoneNumber);
  }
}
