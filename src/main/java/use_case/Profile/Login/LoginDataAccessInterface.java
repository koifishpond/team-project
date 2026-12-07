package usecase.profile.login;

import entity.Profile;

/** Defines the LoginDataAccessInterface contract. */
public interface LoginDataAccessInterface {
  /**
   * Returns the profile.
    *
   * @param username the username
   * @return the profile
   */
  Profile getProfile(String username);
}
