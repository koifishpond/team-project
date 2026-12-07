package usecase.discovery;

/** Defines the NextPreviewOutputBoundary contract. */
public interface NextPreviewOutputBoundary {
  /**
   * Performs the present operation.
    *
   * @param outputData the output data
   */
  void present(NextPreviewOutputData outputData);
}
