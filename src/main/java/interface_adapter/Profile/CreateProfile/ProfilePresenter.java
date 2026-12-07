package interfaceadapter.profile.createprofile;

import usecase.profile.createprofile.ProfileOutputBoundary;
import usecase.profile.createprofile.ProfileOutputData;

/** Represents ProfilePresenter. */
public class ProfilePresenter implements ProfileOutputBoundary {
  private final ProfileViewModel profileViewModel;

  public ProfilePresenter(ProfileViewModel profileViewModel) {
    this.profileViewModel = profileViewModel;
  }

  @Override
  public void prepareSuccessView(ProfileOutputData profileOutputData) {
    profileViewModel.setState(
        true, profileOutputData.getMessage(), profileOutputData.getUsername());
  }

  @Override
  public void prepareFailView(String errorMessage) {
    profileViewModel.setState(false, errorMessage, null);
  }
}
