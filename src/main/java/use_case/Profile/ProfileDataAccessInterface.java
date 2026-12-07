package usecase.profile;

import entity.Profile;
import java.util.List;

/** Defines the ProfileDataAccessInterface contract. */
public interface ProfileDataAccessInterface {
  /**
   * Returns the profile.
    *
   * @param username the username
   * @return the profile
   */
  Profile getProfile(String username);

  /**
   * Returns the profile by user id.
    *
   * @param userId the user id
   * @return the profile by user id
   */
  Profile getProfileByUserId(int userId);

  /**
   * Returns the all profiles.
    *
   * @return the all profiles
   */
  List<Profile> getAllProfiles();

  /**
   * Saves profile.
    *
   * @param profile the profile
   */
  void saveProfile(Profile profile);

  /**
   * Performs the exists by username operation.
    *
   * @param username the username
   * @return the exists by username
   */
  boolean existsByUsername(String username);

  /**
   * Performs the exists by email operation.
    *
   * @param email the email
   * @return the exists by email
   */
  boolean existsByEmail(String email);

  /**
   * Performs the exists by phone number operation.
    *
   * @param phoneNumber the phone number
   * @return the exists by phone number
   */
  boolean existsByPhoneNumber(String phoneNumber);
}
