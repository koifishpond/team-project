package interface_adapter.Explore;

import use_case.discovery.OpenProfileOutputData;
import use_case.discovery.OpenProfileResult;

import use_case.discovery.NextPreviewOutputData;

import java.util.function.Consumer;

import use_case.discovery.FeedbackEvent;
import use_case.discovery.InteractionOutputData;

import interface_adapter.discovery.DiscoveryController;
import interface_adapter.discovery.DiscoveryInteractionController;
import interface_adapter.discovery.InteractionViewModel;

import java.util.UUID;
import java.util.Objects;

public final class ExploreCoordinator {

    private final UUID viewerToken;
    private final ExploreSessionState state;

    private final DiscoveryController discoveryController;
    private final DiscoveryInteractionController interactionController;

    private InteractionViewModel feedbackResult;

    private UUID pendingNextRequestId;
    private UUID pendingOpenRequestId;

    private Consumer<String> errorHandler = message -> {};
    private Consumer<String> retryHandler = message -> {};
    private Runnable restoreHandler = () -> {};

    public ExploreCoordinator(
            UUID viewerToken,
            ExploreSessionState state,
            DiscoveryController discoveryController,
            DiscoveryInteractionController interactionController) {

        this.viewerToken = Objects.requireNonNull(viewerToken);
        this.state = Objects.requireNonNull(state);
        this.discoveryController =
                Objects.requireNonNull(discoveryController);
        this.interactionController =
                Objects.requireNonNull(interactionController);
    }

    public void requestNextCandidate() {
        if (pendingNextRequestId == null) {
            pendingNextRequestId = UUID.randomUUID();
        }

        discoveryController.next(
                pendingNextRequestId,
                viewerToken
        );
    }

    public void receiveNextResult(NextPreviewOutputData result) {
        if (!result.getRequestId().equals(pendingNextRequestId)) {
            return;
        }

        if (result.getStatus()
                == NextPreviewOutputData.Status.RETRYABLE_FAILURE) {

            retryHandler.accept(
                    "Unable to load profiles. Click Retry to continue."
            );

            return;
        }

        pendingNextRequestId = null;
    }

    private void requestOpenProfile() {
        if (!state.hasActiveCandidate()) {
            return;
        }

        if (pendingOpenRequestId == null) {
            pendingOpenRequestId = UUID.randomUUID();
        }

        interactionController.open(
                pendingOpenRequestId,
                viewerToken,
                state.getCurrentExposure()
        );
    }

    public boolean receiveOpenResult(OpenProfileOutputData result) {
        if (!result.getRequestId().equals(pendingOpenRequestId)
                || !result.getExposureId().equals(state.getCurrentExposure())) {
            return false;
        }

        if (result.getStatus() == OpenProfileResult.Status.RETRYABLE_FAILURE) {
            retryHandler.accept(
                    "Unable to open profile. Click Retry to continue."
            );
            return false;
        }

        pendingOpenRequestId = null;

        if (result.getStatus() == OpenProfileResult.Status.SESSION_EXPIRED) {
            state.clearCandidate();
            errorHandler.accept("Sign in again to continue.");
            return false;
        }

        if (result.getStatus() == OpenProfileResult.Status.PROFILE_UNAVAILABLE) {
            errorHandler.accept("This profile is no longer available.");
            return false;
        }

        if (result.getStatus() == OpenProfileResult.Status.READY) {
            restoreCandidate();
            return true;
        }

        return false;
    }

    public void receiveFeedback(InteractionViewModel result) {
        feedbackResult = result;
    }

    public boolean submitFeedback(FeedbackEvent event) {

        if (state.getPendingFeedback() != null) {
            return false;
        }

        state.setPendingFeedback(event);

        return deliverPendingFeedback();
    }

    private boolean deliverPendingFeedback() {

        FeedbackEvent event = state.getPendingFeedback();

        if (event == null) {
            return false;
        }

        feedbackResult = null;

        interactionController.interact(viewerToken, event);

        if (feedbackResult == null
                || feedbackResult.getStatus()
                == InteractionOutputData.Status.RETRYABLE_FAILURE) {

            retryHandler.accept(
                    "Feedback could not be confirmed. Click Retry to continue."
            );

            return false;
        }

        state.setPendingFeedback(null);

        if (feedbackResult.getStatus()
                == InteractionOutputData.Status.SESSION_EXPIRED) {

            state.clearCandidate();
            errorHandler.accept(feedbackResult.getMessage());
            return false;
        }

        if (feedbackResult.getStatus()
                == InteractionOutputData.Status.ACCEPTED
                || feedbackResult.getStatus()
                == InteractionOutputData.Status.ALREADY_APPLIED) {

            return true;
        }

        errorHandler.accept(feedbackResult.getMessage());
        return false;
    }

    public void setErrorHandler(Consumer<String> handler) {
        errorHandler = Objects.requireNonNull(handler);
    }

    public void setRetryHandler(Consumer<String> handler) {
        retryHandler = Objects.requireNonNull(handler);
    }

    public void setRestoreHandler(Runnable handler) {
        restoreHandler = Objects.requireNonNull(handler);
    }

    private void restoreCandidate() {
        if (state.hasActiveCandidate()) {
            restoreHandler.run();
        }
    }

    public void handleAction(String action) {

        FeedbackEvent reactionEvent;

        if ("RETRY".equals(action)) {
            FeedbackEvent pending = state.getPendingFeedback();

            if (pending == null) {
                if (pendingNextRequestId != null) {
                    requestNextCandidate();
                } else if (pendingOpenRequestId != null) {
                    requestOpenProfile();
                }
                return;
            }

            if (deliverPendingFeedback()) {
                if (pending.closesExposure()) {
                    state.clearCandidate();
                    requestNextCandidate();
                } else {
                    restoreCandidate();
                }
            }

            return;

        } else {
            if (state.getPendingFeedback() != null) {
                return;
            }

            if ("REFRESH".equals(action)
                    && !state.hasActiveCandidate()) {
                requestNextCandidate();
                return;
            }

            if (!state.hasActiveCandidate()) {
                return;
            }

            if ("OPEN_PROFILE".equals(action)) {
                requestOpenProfile();
                return;
            }

            FeedbackEvent.Type type;

            if ("LIKE".equals(action)) {
                type = FeedbackEvent.Type.LIKE;
            } else if ("PASS".equals(action)) {
                type = FeedbackEvent.Type.SWIPE;
            } else if ("RECOMMEND_LESS".equals(action)) {
                type = FeedbackEvent.Type.RECOMMEND_LESS;
            } else if ("DISLIKE".equals(action)) {
                type = FeedbackEvent.Type.DISLIKE;
            } else if ("REFRESH".equals(action)) {
                type = FeedbackEvent.Type.CLOSE;
            } else {
                return;
            }

            reactionEvent = FeedbackEvent.reaction(
                    UUID.randomUUID(),
                    state.getCurrentExposure(),
                    state.nextSequence(),
                    type
            );
        }

        if (submitFeedback(reactionEvent)) {
            state.clearCandidate();
            requestNextCandidate();
        }
    }
}