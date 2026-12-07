package dataaccess;

import entity.Preference;

/** Defines the PreferenceDataAccessInterface contract. */
public interface PreferenceDataAccessInterface {
  Preference getPreference(int userId);

  /**
   * Performs save preference.
   *
   * @param preference the preference value
   */
  void savePreference(Preference preference);

  /**
   * Performs exists by user id.
   *
   * @param userId the user id value
   * @return the requested value
   */
  boolean existsByUserId(int userId);

  /**
   * Performs delete preference.
   *
   * @param userId the user id value
   */
  void deletePreference(int userId);
}
