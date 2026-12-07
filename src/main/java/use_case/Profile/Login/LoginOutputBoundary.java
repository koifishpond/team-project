package usecase.profile.login;

/** Defines the LoginOutputBoundary contract. */
public interface LoginOutputBoundary {
  void prepareSuccessView(LoginOutputData outputData);

  void prepareFailView(String errorMessage);
}
