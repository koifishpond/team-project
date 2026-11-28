import use_case.discovery.InteractionOutputData;
import javax.swing.JOptionPane;
import interface_adapter.discovery.InteractionViewModel;

import interface_adapter.discovery.InteractionPresenter;
import use_case.discovery.RecordFeedbackInteractor;
import use_case.discovery.OpenProfileInteractor;

import interface_adapter.discovery.DiscoveryController;
import use_case.discovery.NextPreviewInteractor;
import use_case.discovery.EligibilityPolicy;
import use_case.discovery.ViewerScorer;
import use_case.discovery.ExplorationPolicy;

import use_case.discovery.NextPreviewOutputBoundary;

import interface_adapter.discovery.DiscoveryPresenter;
import use_case.discovery.FeedbackEvent;
import javax.swing.SwingUtilities;

import data_access.discovery.InMemoryDiscoveryDataAccess;
import java.time.Clock;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import use_case.discovery.SelectedCandidateData;
import interface_adapter.discovery.DiscoveryInteractionController;

import view.Explore.ExploreView;

public class ExploreIntegration {

    /**
     * Creates and initializes an Explore panel for an authenticated viewer.
     *
     * Call once per authenticated session on the Swing event dispatch thread.
     * Reuse the returned panel when navigating between application pages
     * to preserve the current candidate and any pending feedback event.
     *
     * The supplied data-access object and viewer token must belong
     * to the active application session.
     */

    public static ExploreView createView(
            UUID viewerToken,
            InMemoryDiscoveryDataAccess data,
            Clock clock) {

        ExploreView exploreView = new ExploreView();
        connect(exploreView, viewerToken, data, clock);
        return exploreView;
    }

    public static void connect(
            ExploreView exploreView,
            UUID viewerToken,
            InMemoryDiscoveryDataAccess data,
            Clock clock) {
        AtomicReference<SelectedCandidateData> currentCandidate =
                new AtomicReference<>();

        AtomicReference<UUID> currentExposure =
                new AtomicReference<>();

        AtomicLong feedbackSequence = new AtomicLong(0);

        AtomicReference<InteractionViewModel> feedbackResult =
                new AtomicReference<>();

        AtomicReference<FeedbackEvent> pendingReaction =
                new AtomicReference<>();

        AtomicReference<DiscoveryInteractionController> interactionRef =
                new AtomicReference<>();

        DiscoveryPresenter presenter = new DiscoveryPresenter(
                model -> {
                    System.out.println(model.getStatus() + ": " + model.getMessage());

                    SwingUtilities.invokeLater(() -> {
                        exploreView.displayDiscoveryResult(model);

                        SelectedCandidateData candidate = currentCandidate.get();
                        UUID exposureId = currentExposure.get();

                        if (model.getCard().isPresent()
                                && candidate != null
                                && exposureId != null
                                && interactionRef.get() != null) {

                            interactionRef.get().interact(
                                    viewerToken,
                                    FeedbackEvent.previewShown(
                                            UUID.randomUUID(),
                                            exposureId,
                                            feedbackSequence.incrementAndGet(),
                                            candidate.getExposureKeys()
                                    )
                            );

                            System.out.println("PREVIEW_SHOWN sent");
                        }
                    });
                }
        );

        NextPreviewOutputBoundary output = result -> {
            SelectedCandidateData candidate =
                    result.getSelectedCandidate().orElse(null);

            currentCandidate.set(candidate);
            currentExposure.set(null);
            feedbackSequence.set(0);

            if (candidate != null) {
                UUID exposureId = UUID.randomUUID();

                if (data.preparePreview(viewerToken, exposureId, candidate)) {
                    currentExposure.set(exposureId);
                    System.out.println("Preview prepared: " + exposureId);
                } else {
                    System.out.println("Could not prepare preview");
                    currentCandidate.set(null);

                    SwingUtilities.invokeLater(() -> {
                        exploreView.displayError("Please try again later.");

                        JOptionPane.showMessageDialog(
                                exploreView,
                                "Unable to load this profile. Please try again later.",
                                "Preview Unavailable",
                                JOptionPane.ERROR_MESSAGE
                        );
                    });

                    return;
                }
            }

            presenter.present(result);
        };

        DiscoveryController controller = new DiscoveryController(
                new NextPreviewInteractor(
                        data,
                        data,
                        output,
                        new EligibilityPolicy(),
                        new ViewerScorer(),
                        clock,
                        ExplorationPolicy.disabled()
                )
        );

        DiscoveryInteractionController interactions =
                new DiscoveryInteractionController(
                        new RecordFeedbackInteractor(
                                data,
                                new InteractionPresenter(
                                        result -> {
                                            feedbackResult.set(result);
                                            System.out.println(
                                                    "Feedback status: " + result.getStatus()
                                            );
                                        }
                                )
                        ),
                        new OpenProfileInteractor(
                                data,
                                result -> {
                                    System.out.println(
                                            "Open profile result: " + result.getStatus()
                                    );

                                    if (result.getDetail().isEmpty()) {
                                        SwingUtilities.invokeLater(() ->
                                                JOptionPane.showMessageDialog(
                                                        exploreView,
                                                        "Unable to open this profile. Please try again.",
                                                        "Profile Unavailable",
                                                        JOptionPane.ERROR_MESSAGE
                                                )
                                        );
                                        return;
                                    }

                                    result.getDetail().ifPresent(detail -> {
                                        SwingUtilities.invokeLater(() -> {
                                            exploreView.showFullProfile(
                                                    detail.getDisplayName(),
                                                    detail.getAgeYears(),
                                                    detail.getBio().orElse("No bio available"),
                                                    detail.getAreaLabel().orElse("Unknown"),
                                                    detail.getInterestTags().stream()
                                                            .map(tag -> tag.getLabel())
                                                            .collect(java.util.stream.Collectors.joining(", "))
                                            );

                                            UUID exposureId = currentExposure.get();

                                            if (exposureId != null
                                                    && exposureId.equals(detail.getExposureId())) {

                                                interactionRef.get().interact(
                                                        viewerToken,
                                                        FeedbackEvent.profileOpened(
                                                                UUID.randomUUID(),
                                                                exposureId,
                                                                feedbackSequence.incrementAndGet(),
                                                                detail.getExposureKeys()
                                                        )
                                                );

                                                System.out.println("PROFILE_OPENED sent");
                                            }
                                        });
                                    });
                                }
                        )
                );

        interactionRef.set(interactions);

        exploreView.setInteractionListener(action -> {
            SelectedCandidateData candidate = currentCandidate.get();
            UUID exposureId = currentExposure.get();

            FeedbackEvent reactionEvent;

            if ("RETRY".equals(action)) {
                reactionEvent = pendingReaction.get();

                if (reactionEvent == null) {
                    return;
                }

            } else {
                if (candidate == null || exposureId == null
                        || pendingReaction.get() != null) {
                    return;
                }

                if ("OPEN_PROFILE".equals(action)) {
                    interactions.open(
                            UUID.randomUUID(),
                            viewerToken,
                            exposureId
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
                        exposureId,
                        feedbackSequence.incrementAndGet(),
                        type
                );
            }

            pendingReaction.set(reactionEvent);
            feedbackResult.set(null);

            interactions.interact(viewerToken, reactionEvent);

            InteractionViewModel result = feedbackResult.get();

            if (result == null ||
                    result.getStatus() == InteractionOutputData.Status.RETRYABLE_FAILURE) {

                exploreView.displayRetryableError(
                        "Interaction could not be confirmed. Click Retry to continue."
                );
                return;
            }

            pendingReaction.set(null);

            if (result.getStatus() == InteractionOutputData.Status.SESSION_EXPIRED) {
                currentCandidate.set(null);
                currentExposure.set(null);

                exploreView.displayError(result.getMessage());
                return;
            }

            if (result.getStatus() == InteractionOutputData.Status.ACCEPTED
                    || result.getStatus() == InteractionOutputData.Status.ALREADY_APPLIED) {

                currentCandidate.set(null);
                currentExposure.set(null);

                controller.next(UUID.randomUUID(), viewerToken);

            } else {
                exploreView.displayError(result.getMessage());

                JOptionPane.showMessageDialog(
                        exploreView,
                        result.getMessage(),
                        "Interaction Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        controller.next(UUID.randomUUID(), viewerToken);
    }
}