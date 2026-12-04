package use_case.ManageMatches.Unmatch;

public interface UnmatchOutputBoundary {
    void prepareSuccessView(UnmatchOutputData outputData);

    void prepareFailView(String errorMessage);
}
