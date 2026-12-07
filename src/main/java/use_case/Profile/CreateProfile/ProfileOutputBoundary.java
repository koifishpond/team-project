package usecase.profile.createprofile;

/** Defines the ProfileOutputBoundary contract. */
public interface ProfileOutputBoundary {
  /**
   * Prepares the view for success view.
    *
   * @param profileOutputData the profile output data
   */
  void prepareSuccessView(ProfileOutputData profileOutputData);

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  void prepareFailView(String errorMessage);
}
