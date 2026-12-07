package dataaccess;

import entity.Preference;
import java.util.HashMap;
import java.util.Map;

/** Represents PreferenceDatabase. */
public class PreferenceDatabase {
  private final Map<Integer, Preference> preferencesByUserId = new HashMap<>();

  /**
   * Returns the preference.
   *
   * @param userId the user id value
   * @return the requested value
   */
  public Preference getPreference(int userId) {
    return preferencesByUserId.get(userId);
  }

  /** Saves the preference. */
  public void savePreference(Preference preference) {
    if (preference != null) {
      preferencesByUserId.put(preference.getUserId(), preference);
    }
  }

  /**
   * Performs exists by user id.
   *
   * @param userId the user id value
   * @return the requested value
   */
  public boolean existsByUserId(int userId) {
    return preferencesByUserId.containsKey(userId);
  }

  /**
   * Performs delete preference.
   *
   * @param userId the user id value
   */
  public void deletePreference(int userId) {
    preferencesByUserId.remove(userId);
  }
}
