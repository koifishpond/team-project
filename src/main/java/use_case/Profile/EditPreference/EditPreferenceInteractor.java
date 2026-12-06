package use_case.Profile.EditPreference;

import entity.Preference;
import use_case.discovery.ProfileCommitResult;

public class EditPreferenceInteractor
        implements EditPreferenceInputBoundary {

    private final EditPreferenceDataAccessInterface dataAccess;

    public EditPreferenceInteractor(
            final EditPreferenceDataAccessInterface dataAccess) {
        this.dataAccess = dataAccess;
    }

    @Override
    public ProfileCommitResult execute(final Preference preference) {
        return dataAccess.saveAndPublish(preference);
    }
}