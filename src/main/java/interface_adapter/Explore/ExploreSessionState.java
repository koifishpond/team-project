package interface_adapter.Explore;

import use_case.discovery.FeedbackEvent;
import use_case.discovery.SelectedCandidateData;

import java.util.UUID;

public final class ExploreSessionState {

    private SelectedCandidateData currentCandidate;
    private UUID currentExposure;
    private long feedbackSequence;
    private long activeViewMillis;
    private FeedbackEvent pendingFeedback;

    public void setCandidate(SelectedCandidateData candidate,
                             UUID exposureId) {
        currentCandidate = candidate;
        currentExposure = exposureId;
        feedbackSequence = 0;
        pendingFeedback = null;
        activeViewMillis = 0;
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

    public FeedbackEvent getPendingFeedback() {
        return pendingFeedback;
    }

    public void setPendingFeedback(FeedbackEvent event) {
        pendingFeedback = event;
    }

    public boolean hasActiveCandidate() {
        return currentCandidate != null
                && currentExposure != null;
    }

    public void clearCandidate() {
        currentCandidate = null;
        currentExposure = null;
        feedbackSequence = 0;
        pendingFeedback = null;
        activeViewMillis = 0;
    }

    public long getActiveViewMillis() {
        return activeViewMillis;
    }

    public void setActiveViewMillis(long millis) {
        activeViewMillis = millis;
    }
}