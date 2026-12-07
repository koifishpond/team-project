package usecase.managematches.listmatches;

/** Defines the ListMatchesOutputBoundary contract. */
public interface ListMatchesOutputBoundary {
  /**
   * Prepares the view for success view.
    *
   * @param outputData the output data
   */
  void prepareSuccessView(ListMatchesOutputData outputData);

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  void prepareFailView(String errorMessage);
}
