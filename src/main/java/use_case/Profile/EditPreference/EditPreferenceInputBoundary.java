package usecase.profile.editpreference;

import entity.Preference;
import usecase.discovery.ProfileCommitResult;

/** Defines the input boundary for editing preferences. */
public interface EditPreferenceInputBoundary {

  /**
   * Updates the user's preferences.
   *
   * @param preference the updated preferences
   * @return the result of the update
   */
  ProfileCommitResult execute(Preference preference);
}
