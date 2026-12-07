package dataaccess;

import entity.Preference;
import java.util.HashMap;
import java.util.Map;

/** Represents PreferenceDatabase. */
public class PreferenceDatabase {
  private final Map<Integer, Preference> preferencesByUserId = new HashMap<>();

  public Preference getPreference(int userId) {
    return preferencesByUserId.get(userId);
  }

  /** Saves the preference. */
  public void savePreference(Preference preference) {
    if (preference != null) {
      preferencesByUserId.put(preference.getUserId(), preference);
    }
  }

  public boolean existsByUserId(int userId) {
    return preferencesByUserId.containsKey(userId);
  }

  public void deletePreference(int userId) {
    preferencesByUserId.remove(userId);
  }
}
