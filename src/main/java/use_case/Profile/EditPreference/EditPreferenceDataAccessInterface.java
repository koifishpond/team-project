package usecase.profile.editpreference;

import entity.Preference;
import usecase.discovery.ProfileCommitResult;

/** Defines the gateway for saving and publishing preferences. */
public interface EditPreferenceDataAccessInterface {

  /**
   * Saves preferences and updates the discovery profile.
   *
   * @param preference the preferences to save
   * @return the result of the operation
   */
  ProfileCommitResult saveAndPublish(Preference preference);
}
