package interface_adapter.Profile.EditPreference;

import entity.Preference;
import use_case.Profile.EditPreference.EditPreferenceInputBoundary;
import use_case.discovery.ProfileCommitResult;

public class EditPreferenceController {

    private final EditPreferenceInputBoundary interactor;

    public EditPreferenceController(
            final EditPreferenceInputBoundary interactor) {
        this.interactor = interactor;
    }

    public ProfileCommitResult execute(final Preference preference) {
        return interactor.execute(preference);
    }
}