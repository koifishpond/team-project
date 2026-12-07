package dataaccess;

import entity.Preference;

/** Represents PreferenceDataAccessObject. */
public class PreferenceDataAccessObject implements PreferenceDataAccessInterface {
  private final PreferenceDatabase preferenceDatabase;

  /**
   * Creates a new PreferenceDataAccessObject instance.
   *
   * @param preferenceDatabase the preference database value
   */
  public PreferenceDataAccessObject(PreferenceDatabase preferenceDatabase) {
    this.preferenceDatabase = preferenceDatabase;
  }

  @Override
  public Preference getPreference(int userId) {
    return preferenceDatabase.getPreference(userId);
  }

  @Override
  public void savePreference(Preference preference) {
    preferenceDatabase.savePreference(preference);
  }

  @Override
  public boolean existsByUserId(int userId) {
    return preferenceDatabase.existsByUserId(userId);
  }

  @Override
  public void deletePreference(int userId) {
    preferenceDatabase.deletePreference(userId);
  }
}
