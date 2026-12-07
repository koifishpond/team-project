package usecase.profile.login;

import entity.Profile;

/** Defines the LoginDataAccessInterface contract. */
public interface LoginDataAccessInterface {
  Profile getProfile(String username);
}
