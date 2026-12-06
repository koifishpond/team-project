package use_case.Profile.EditPreference;

import entity.Preference;
import use_case.discovery.ProfileCommitResult;

public interface EditPreferenceDataAccessInterface {

    ProfileCommitResult saveAndPublish(Preference preference);
}