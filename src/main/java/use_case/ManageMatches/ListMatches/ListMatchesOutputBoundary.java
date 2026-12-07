package usecase.managematches.listmatches;

/** Defines the ListMatchesOutputBoundary contract. */
public interface ListMatchesOutputBoundary {
  void prepareSuccessView(ListMatchesOutputData outputData);

  void prepareFailView(String errorMessage);
}
