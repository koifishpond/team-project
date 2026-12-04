package use_case.ManageMatches.Block;

public interface BlockOutputBoundary {
    void prepareSuccessView(BlockOutputData outputData);

    void prepareFailView(String errorMessage);
}
