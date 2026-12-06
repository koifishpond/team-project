package use_case.Profile.EditPreference;

import entity.Preference;
import use_case.discovery.ProfileCommitResult;

public interface EditPreferenceInputBoundary {

    ProfileCommitResult execute(Preference preference);
}