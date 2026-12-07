package use_case.Profile.EditPreference;

import entity.Preference;
import use_case.discovery.ProfileCommitResult;

/**
 * Defines the gateway for saving and publishing preferences.
 */
public interface EditPreferenceDataAccessInterface {

    /**
     * Saves preferences and updates the discovery profile.
     *
     * @param preference the preferences to save
     * @return the result of the operation
     */
    ProfileCommitResult saveAndPublish(Preference preference);
}
