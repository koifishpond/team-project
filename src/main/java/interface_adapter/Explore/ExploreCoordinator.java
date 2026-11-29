package interface_adapter.Explore;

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

    private Consumer<String> errorHandler = message -> {};
    private Consumer<String> retryHandler = message -> {};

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
        discoveryController.next(
                UUID.randomUUID(),
                viewerToken
        );
    }

    public void receiveFeedback(InteractionViewModel result) {
        feedbackResult = result;
    }

    public void setErrorHandler(Consumer<String> handler) {
        errorHandler = Objects.requireNonNull(handler);
    }

    public void setRetryHandler(Consumer<String> handler) {
        retryHandler = Objects.requireNonNull(handler);
    }

    public void handleAction(String action) {

        FeedbackEvent reactionEvent;

        if ("RETRY".equals(action)) {
            reactionEvent = state.getPendingReaction();

            if (reactionEvent == null) {
                return;
            }

        } else {
            if (!state.hasActiveCandidate()
                    || state.getPendingReaction() != null) {
                return;
            }

            if ("OPEN_PROFILE".equals(action)) {
                interactionController.open(
                        UUID.randomUUID(),
                        viewerToken,
                        state.getCurrentExposure()
                );
                return;
            }

            FeedbackEvent.Type type;

            if ("LIKE".equals(action)) {
                type = FeedbackEvent.Type.LIKE;
            } else if ("PASS".equals(action)) {
                type = FeedbackEvent.Type.SWIPE;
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

        state.setPendingReaction(reactionEvent);
        feedbackResult = null;

        interactionController.interact(
                viewerToken,
                reactionEvent
        );

        if (feedbackResult == null ||
                feedbackResult.getStatus()
                        == InteractionOutputData.Status.RETRYABLE_FAILURE) {

            retryHandler.accept(
                    "Interaction could not be confirmed. Click Retry to continue."
            );
            return;
        }

        state.setPendingReaction(null);

        if (feedbackResult.getStatus()
                == InteractionOutputData.Status.SESSION_EXPIRED) {

            state.clearCandidate();
            errorHandler.accept(feedbackResult.getMessage());
            return;
        }

        if (feedbackResult.getStatus()
                == InteractionOutputData.Status.ACCEPTED
                || feedbackResult.getStatus()
                == InteractionOutputData.Status.ALREADY_APPLIED) {

            state.clearCandidate();
            requestNextCandidate();

        } else {
            errorHandler.accept(feedbackResult.getMessage());
        }
    }
}