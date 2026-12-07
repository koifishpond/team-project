package usecase.profile.createprofile;

/** Defines the ProfileOutputBoundary contract. */
public interface ProfileOutputBoundary {
  void prepareSuccessView(ProfileOutputData profileOutputData);

  void prepareFailView(String errorMessage);
}
