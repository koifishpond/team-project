package dataaccess.profile;

import entity.Profile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Represents ProfileDatabase. */
public class ProfileDatabase {
  private final Map<String, Profile> profilesByUsername = new HashMap<>();
  private final Map<Integer, Profile> profilesByUserId = new HashMap<>();

  /**
   * Returns the profile.
   *
   * @param username the username value
   * @return the requested value
   */
  public Profile getProfile(String username) {
    return profilesByUsername.get(username);
  }

  /**
   * Returns the profile by user id.
   *
   * @param userId the user id value
   * @return the requested value
   */
  public Profile getProfileByUserId(int userId) {
    return profilesByUserId.get(userId);
  }

  /**
   * Returns the all profiles.
   *
   * @return the requested value
   */
  public List<Profile> getAllProfiles() {
    return new ArrayList<>(profilesByUsername.values());
  }

  /** Saves the profile. */
  public void saveProfile(Profile profile) {
    if (profile == null) {
      throw new IllegalArgumentException("profile cannot be null");
    }

    Profile usernameMatch = profilesByUsername.get(profile.getUsername());
    if (usernameMatch != null && usernameMatch != profile) {
      throw new IllegalArgumentException("Username already exists.");
    }

    Profile userIdMatch = profilesByUserId.get(profile.getUserId());
    if (userIdMatch != null && userIdMatch != profile) {
      throw new IllegalArgumentException("User ID already exists.");
    }
    if (hasProfileWithEmail(profile.getEmail(), profile)) {
      throw new IllegalArgumentException("Email already exists.");
    }
    if (hasProfileWithPhoneNumber(profile.getPhoneNumber(), profile)) {
      throw new IllegalArgumentException("Phone number already exists.");
    }

    profilesByUsername.put(profile.getUsername(), profile);
    profilesByUserId.put(profile.getUserId(), profile);
  }

  /**
   * Performs exists by username.
   *
   * @param username the username value
   * @return the requested value
   */
  public boolean existsByUsername(String username) {
    return profilesByUsername.containsKey(username);
  }

  /**
   * Performs exists by email.
   *
   * @param email the email value
   * @return the requested value
   */
  public boolean existsByEmail(String email) {
    String normalizedEmail = normalizeEmail(email);
    return normalizedEmail != null && hasProfileWithEmail(email, null);
  }

  /**
   * Performs exists by phone number.
   *
   * @param phoneNumber the phone number value
   * @return the requested value
   */
  public boolean existsByPhoneNumber(String phoneNumber) {
    String normalizedPhoneNumber = normalizePhoneNumber(phoneNumber);
    return normalizedPhoneNumber != null && hasProfileWithPhoneNumber(phoneNumber, null);
  }

  /**
   * Returns the profile with email.
   *
   * @param excludedProfile the excluded profile value
   * @return the requested value
   */
  private boolean hasProfileWithEmail(String email, Profile excludedProfile) {
    String normalizedEmail = normalizeEmail(email);
    if (normalizedEmail == null) {
      return false;
    }
    return profilesByUsername.values().stream()
        .anyMatch(
            profile ->
                profile != excludedProfile
                    && normalizedEmail.equals(normalizeEmail(profile.getEmail())));
  }

  /**
   * Returns the profile with phone number.
   *
   * @param excludedProfile the excluded profile value
   * @return the requested value
   */
  private boolean hasProfileWithPhoneNumber(String phoneNumber, Profile excludedProfile) {
    String normalizedPhoneNumber = normalizePhoneNumber(phoneNumber);
    if (normalizedPhoneNumber == null) {
      return false;
    }
    return profilesByUsername.values().stream()
        .anyMatch(
            profile ->
                profile != excludedProfile
                    && normalizedPhoneNumber.equals(
                        normalizePhoneNumber(profile.getPhoneNumber())));
  }

  /**
   * Performs normalize email.
   *
   * @param email the email value
   * @return the requested value
   */
  private String normalizeEmail(String email) {
    if (email == null || email.trim().isEmpty()) {
      return null;
    }
    return email.trim().toLowerCase(Locale.ROOT);
  }

  /**
   * Performs normalize phone number.
   *
   * @param phoneNumber the phone number value
   * @return the requested value
   */
  private String normalizePhoneNumber(String phoneNumber) {
    if (phoneNumber == null) {
      return null;
    }
    String digits = phoneNumber.replaceAll("\\D", "");
    return digits.isEmpty() ? null : digits;
  }
}
