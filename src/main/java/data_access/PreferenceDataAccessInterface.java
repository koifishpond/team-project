package dataaccess;

import entity.Preference;

/** Defines the PreferenceDataAccessInterface contract. */
public interface PreferenceDataAccessInterface {
  Preference getPreference(int userId);

  void savePreference(Preference preference);

  boolean existsByUserId(int userId);

  void deletePreference(int userId);
}
