package usecase.managematches.unmatch;

/** Defines the UnmatchOutputBoundary contract. */
public interface UnmatchOutputBoundary {
  /**
   * Prepares the view for success view.
    *
   * @param outputData the output data
   */
  void prepareSuccessView(UnmatchOutputData outputData);

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  void prepareFailView(String errorMessage);
}
