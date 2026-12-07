package interface_adapter.Profile.EditPreference;

import entity.Preference;
import use_case.Profile.EditPreference.EditPreferenceInputBoundary;
import use_case.discovery.ProfileCommitResult;

/**
 * Connects preference editing requests to the use case.
 */
public final class EditPreferenceController {

    /** Input boundary for preference editing. */
    private final EditPreferenceInputBoundary interactor;

    /**
     * Creates the preference controller.
     *
     * @param inputBoundary the preference editing use case
     */
    public EditPreferenceController(
            final EditPreferenceInputBoundary inputBoundary) {
        this.interactor = inputBoundary;
    }

    /**
     * Submits the user's updated preferences.
     *
     * @param preference the updated preferences
     * @return the result of the update
     */
    public ProfileCommitResult execute(final Preference preference) {
        return interactor.execute(preference);
    }
}
