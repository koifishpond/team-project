package usecase.managematches.block;

/** Defines the BlockInputBoundary contract. */
public interface BlockInputBoundary {
  /**
   * Performs the execute operation.
    *
   * @param inputData the input data
   */
  void execute(BlockInputData inputData);
}
