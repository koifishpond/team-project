package usecase.managematches.unmatch;

/** Defines the UnmatchOutputBoundary contract. */
public interface UnmatchOutputBoundary {
  void prepareSuccessView(UnmatchOutputData outputData);

  void prepareFailView(String errorMessage);
}
