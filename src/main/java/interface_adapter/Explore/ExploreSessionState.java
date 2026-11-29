package interface_adapter.Explore;

import use_case.discovery.FeedbackEvent;
import use_case.discovery.SelectedCandidateData;

import java.util.UUID;

public final class ExploreSessionState {

    private SelectedCandidateData currentCandidate;
    private UUID currentExposure;
    private long feedbackSequence;
    private FeedbackEvent pendingReaction;

    public void setCandidate(SelectedCandidateData candidate,
                             UUID exposureId) {
        currentCandidate = candidate;
        currentExposure = exposureId;
        feedbackSequence = 0;
        pendingReaction = null;
    }

    public SelectedCandidateData getCurrentCandidate() {
        return currentCandidate;
    }

    public UUID getCurrentExposure() {
        return currentExposure;
    }

    public long nextSequence() {
        return ++feedbackSequence;
    }

    public FeedbackEvent getPendingReaction() {
        return pendingReaction;
    }

    public void setPendingReaction(FeedbackEvent event) {
        pendingReaction = event;
    }

    public boolean hasActiveCandidate() {
        return currentCandidate != null
                && currentExposure != null;
    }

    public void clearCandidate() {
        currentCandidate = null;
        currentExposure = null;
        feedbackSequence = 0;
        pendingReaction = null;
    }
}