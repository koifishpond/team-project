package interfaceadapter.profile.createprofile;

import usecase.profile.createprofile.ProfileOutputBoundary;
import usecase.profile.createprofile.ProfileOutputData;

/** Represents ProfilePresenter. */
public class ProfilePresenter implements ProfileOutputBoundary {
  private final ProfileViewModel profileViewModel;

  /**
   * Creates a new ProfilePresenter.
    *
   * @param profileViewModel the profile view model
   */
  public ProfilePresenter(ProfileViewModel profileViewModel) {
    this.profileViewModel = profileViewModel;
  }

  /**
   * Prepares the view for success view.
    *
   * @param profileOutputData the profile output data
   */
  @Override
  public void prepareSuccessView(ProfileOutputData profileOutputData) {
    profileViewModel.setState(
        true, profileOutputData.getMessage(), profileOutputData.getUsername());
  }

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  @Override
  public void prepareFailView(String errorMessage) {
    profileViewModel.setState(false, errorMessage, null);
  }
}
