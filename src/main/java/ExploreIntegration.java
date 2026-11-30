import interface_adapter.Explore.ExploreCoordinator;
import interface_adapter.Explore.ExploreSessionState;

import javax.swing.JOptionPane;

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

        ExploreSessionState state = new ExploreSessionState();

        AtomicReference<ExploreCoordinator> coordinatorRef =
                new AtomicReference<>();

        DiscoveryPresenter presenter = new DiscoveryPresenter(
                model -> {
                    System.out.println(model.getStatus() + ": " + model.getMessage());

                    SwingUtilities.invokeLater(() -> {
                        exploreView.displayDiscoveryResult(model);

                        SelectedCandidateData candidate = state.getCurrentCandidate();
                        UUID exposureId = state.getCurrentExposure();

                        if (model.getCard().isPresent()
                                && candidate != null
                                && exposureId != null
                                && coordinatorRef.get() != null) {

                            boolean accepted = coordinatorRef.get().submitFeedback(
                                    FeedbackEvent.previewShown(
                                            UUID.randomUUID(),
                                            exposureId,
                                            state.nextSequence(),
                                            candidate.getExposureKeys()
                                    )
                            );

                            System.out.println("PREVIEW_SHOWN accepted: " + accepted);
                        }
                    });
                }
        );

        NextPreviewOutputBoundary output = result -> {

            coordinatorRef.get().receiveNextResult(result);

            if (result.getStatus()
                    == use_case.discovery.NextPreviewOutputData.Status.RETRYABLE_FAILURE) {
                return;
            }

            SelectedCandidateData candidate =
                    result.getSelectedCandidate().orElse(null);

            state.clearCandidate();

            if (candidate != null) {
                UUID exposureId = UUID.randomUUID();

                if (data.preparePreview(viewerToken, exposureId, candidate)) {
                    state.setCandidate(candidate, exposureId);
                    System.out.println("Preview prepared: " + exposureId);
                } else {
                    System.out.println("Could not prepare preview");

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
                        new RecordFeedbackInteractor(data, new InteractionPresenter(result -> {

                            if (coordinatorRef.get() != null) {
                                coordinatorRef.get().receiveFeedback(result);
                            }

                            System.out.println("Feedback status: " + result.getStatus());
                        })),
                        new OpenProfileInteractor(
                                data,
                                result -> {
                                    System.out.println(
                                            "Open profile result: " + result.getStatus()
                                    );

                                    if (!coordinatorRef.get().receiveOpenResult(result)) {
                                        return;
                                    }

                                    result.getDetail().ifPresent(detail -> {
                                        SwingUtilities.invokeLater(() -> {

                                            long initialViewMillis = state.getActiveViewMillis();

                                            exploreView.showFullProfile(
                                                    detail.getDisplayName(),
                                                    detail.getAgeYears(),
                                                    detail.getBio().orElse("No bio available"),
                                                    detail.getAreaLabel().orElse("Unknown"),
                                                    detail.getInterestTags().stream()
                                                            .map(tag -> tag.getLabel())
                                                            .collect(java.util.stream.Collectors.joining(", ")),

                                                    () -> {
                                                        UUID exposureId = state.getCurrentExposure();

                                                        if (exposureId == null
                                                                || !exposureId.equals(detail.getExposureId())) {
                                                            return false;
                                                        }

                                                        return coordinatorRef.get().submitFeedback(
                                                                FeedbackEvent.profileOpened(
                                                                        UUID.randomUUID(),
                                                                        exposureId,
                                                                        state.nextSequence(),
                                                                        detail.getExposureKeys().stream()
                                                                                .filter(key -> key.startsWith("age:")
                                                                                        || key.startsWith("interest:"))
                                                                                .collect(java.util.stream.Collectors.toSet())
                                                                )
                                                        );
                                                    },

                                                    millis -> {
                                                        if (state.getPendingFeedback() != null) {
                                                            return false;
                                                        }

                                                        UUID exposureId = state.getCurrentExposure();

                                                        if (exposureId == null
                                                                || !exposureId.equals(detail.getExposureId())) {
                                                            return false;
                                                        }

                                                        long cumulativeMillis = initialViewMillis + millis;
                                                        state.setActiveViewMillis(cumulativeMillis);

                                                        boolean accepted = coordinatorRef.get().submitFeedback(
                                                                FeedbackEvent.activeView(
                                                                        UUID.randomUUID(),
                                                                        exposureId,
                                                                        state.nextSequence(),
                                                                        cumulativeMillis
                                                                )
                                                        );

                                                        System.out.println("ACTIVE_VIEW: " + cumulativeMillis
                                                                + " ms, accepted: " + accepted);

                                                        return accepted;
                                                    }
                                            );
                                        });
                                    });
                                }
                        )
                );

        ExploreCoordinator coordinator = new ExploreCoordinator(
                viewerToken,
                state,
                controller,
                interactions
        );

        coordinatorRef.set(coordinator);

        coordinator.setErrorHandler(exploreView::displayError);
        coordinator.setRetryHandler(exploreView::displayRetryableError);

        coordinator.setRestoreHandler(() -> {
            SelectedCandidateData candidate = state.getCurrentCandidate();

            if (candidate != null) {
                exploreView.showCandidate(
                        candidate.getDisplayName(),
                        candidate.getAgeYears(),
                        candidate.getBioExcerpt().orElse("No bio available"),
                        candidate.getPreviewInterestTags().stream()
                                .map(tag -> tag.getLabel())
                                .collect(java.util.stream.Collectors.joining(", ")),
                        candidate.getDistanceMetres().isPresent()
                                ? DiscoveryPresenter.distanceLabel(
                                candidate.getDistanceMetres().getAsInt())
                                : "Distance unavailable"
                );
            }
        });

        exploreView.setInteractionListener(coordinator::handleAction);

        coordinator.requestNextCandidate();
    }
}