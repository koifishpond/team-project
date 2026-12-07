package usecase.profile.editpreference;

import entity.Preference;
import usecase.discovery.ProfileCommitResult;

/** Handles requests to update and publish user preferences. */
public final class EditPreferenceInteractor implements EditPreferenceInputBoundary {

  /** Gateway for saving and publishing preferences. */
  private final EditPreferenceDataAccessInterface dataAccess;

  /**
   * Creates the preference editing interactor.
   *
   * @param gateway the preference data access gateway
   */
  public EditPreferenceInteractor(final EditPreferenceDataAccessInterface gateway) {
    this.dataAccess = gateway;
  }

  /**
   * Performs the execute operation.
    *
   * @param preference the preference
   * @return the execute
   */
  @Override
  public ProfileCommitResult execute(final Preference preference) {
    return dataAccess.saveAndPublish(preference);
  }
}
