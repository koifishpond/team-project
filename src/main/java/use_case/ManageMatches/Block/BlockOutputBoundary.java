package usecase.managematches.block;

/** Defines the BlockOutputBoundary contract. */
public interface BlockOutputBoundary {
  void prepareSuccessView(BlockOutputData outputData);

  void prepareFailView(String errorMessage);
}
