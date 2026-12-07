package usecase.managematches.block;

/** Defines the BlockOutputBoundary contract. */
public interface BlockOutputBoundary {
  /**
   * Prepares the view for success view.
    *
   * @param outputData the output data
   */
  void prepareSuccessView(BlockOutputData outputData);

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  void prepareFailView(String errorMessage);
}
