package usecase.discovery;

/** Defines the InteractionOutputBoundary contract. */
public interface InteractionOutputBoundary {
  /**
   * Performs the present operation.
    *
   * @param output the output
   */
  void present(InteractionOutputData output);
}
