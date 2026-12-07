import view.Explore.FullProfileDialog;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import data_access.discovery.InMemoryDiscoveryDataAccess;
import interface_adapter.discovery.DetailPresenter;
import interface_adapter.discovery.DetailViewModel;
import interface_adapter.discovery.DiscoveryController;
import interface_adapter.discovery.DiscoveryInteractionController;
import interface_adapter.discovery.DiscoveryPresenter;
import interface_adapter.discovery.DiscoveryViewModel;
import interface_adapter.discovery.InteractionPresenter;
import interface_adapter.discovery.InteractionViewModel;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.time.Clock;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import use_case.discovery.DiscoveryDataAccessInterface;
import use_case.discovery.EligibilityPolicy;
import use_case.discovery.FeedbackDataAccessInterface;
import use_case.discovery.FeedbackEvent;
import use_case.discovery.InteractionOutputData;
import use_case.discovery.InteractionOutputData.Rejection;
import use_case.discovery.NextPreviewInteractor;
import use_case.discovery.NextPreviewOutputData.Status;
import use_case.discovery.OpenProfileDataAccessInterface;
import use_case.discovery.OpenProfileInteractor;
import use_case.discovery.PreviewOfferDataAccessInterface;
import use_case.discovery.RecordFeedbackInteractor;
import use_case.discovery.ViewerScorer;
import use_case.discovery.ViewerSessionDataAccessInterface;
import view.Explore.ExploreView;

/**
 * Wires the Explore panel to matchmaking.
 * The caller retains navigation and login ownership.
 */
public final class ExploreIntegration implements AutoCloseable {
    /** The Explore view. */
    private final ExploreView view;
    /** Supplies the current discovery session token. */
    private final Supplier<UUID> session;
    /** Controller for requesting candidate previews. */
    private final DiscoveryController previews;
    /** Controller for profile interactions. */
    private final DiscoveryInteractionController interactions;
    /** Callback for requesting authentication. */
    private final Runnable requestLogin;
    /** Callback for requesting profile setup. */
    private final Runnable requestSetup;
    /** Callback for ending the discovery session. */
    private final Runnable endSession;
    /** Listener for view visibility changes. */
    private final HierarchyListener visibility = this::visibilityChanged;
    /** The current candidate preview. */
    private DiscoveryViewModel preview;
    /** Token of the acknowledged preview. */
    private UUID renderedToken;
    /** Sequence number for feedback events. */
    private long sequence;
    /** Whether discovery has started. */
    private boolean started;
    /** Whether the candidate feed is empty. */
    private boolean exhausted;
    /** Whether a request is in progress. */
    private boolean busy;
    /** Whether the integration has been disconnected. */
    private boolean closed;
    /** The command available for retry. */
    private Runnable retry;
    /** Deferred rendering action. */
    private Runnable whenVisible;

    public static ExploreView createView(
            final UUID viewerToken,
            final InMemoryDiscoveryDataAccess data,
            final Clock clock) {

        ExploreView exploreView = new ExploreView();
        connect(exploreView, viewerToken, data, clock);
        return exploreView;
    }

    public static ExploreIntegration connectSignedIn(
            final ExploreView view,
            final SignedInDiscovery login,
            final DiscoveryDataAccessInterface profiles,
            final PreviewOfferDataAccessInterface offers,
            final OpenProfileDataAccessInterface details,
            final FeedbackDataAccessInterface feedback,
            final EligibilityPolicy eligibility,
            final Clock clock,
            final Runnable requestLogin) {
        return new ExploreIntegration(
                view, login::token, login.sessions(), profiles,
                offers, details, feedback, eligibility, clock,
                requestLogin, login::requestSetup, login::close);
    }

    /** Compatibility for the existing Explore fixture driver. */
    public static void connect(
            final ExploreView view,
            final UUID token,
            final InMemoryDiscoveryDataAccess data,
            final Clock clock) {
        connect(view, token, data, clock, new EligibilityPolicy());
    }

    public static void connect(
            final ExploreView view,
            final UUID token,
            final InMemoryDiscoveryDataAccess data,
            final Clock clock,
            final EligibilityPolicy eligibility) {
        new ExploreIntegration(view, () -> token, data, data, data,
                data, data, eligibility, clock,
                () -> view.displayError("Sign in again."),
                () -> view.displayError("Publish a profile to continue."),
                () -> data.expireSession(token));
    }

    private ExploreIntegration(
            final ExploreView view,
            final Supplier<UUID> session,
            final ViewerSessionDataAccessInterface sessions,
            final DiscoveryDataAccessInterface profiles,
            final PreviewOfferDataAccessInterface offers,
            final OpenProfileDataAccessInterface details,
            final FeedbackDataAccessInterface feedback,
            final EligibilityPolicy eligibility,
            final Clock clock,
            final Runnable requestLogin,
            final Runnable requestSetup,
            final Runnable endSession) {
        this.view = view;
        this.session = session;
        this.requestLogin = requestLogin;
        this.requestSetup = requestSetup;
        this.endSession = endSession;
        previews = new DiscoveryController(
                new NextPreviewInteractor(
                        sessions, profiles,
                        new DiscoveryPresenter(present(this::showPreview)),
                        eligibility, new ViewerScorer(), clock, offers));

        interactions = new DiscoveryInteractionController(
                new RecordFeedbackInteractor(
                        feedback,
                        new InteractionPresenter(present(this::showReceipt))),
                new OpenProfileInteractor(
                        details,
                        new DetailPresenter(present(this::showDetails))));
        view.setInteractionListener(this::action);
        view.addHierarchyListener(visibility);
        resumeIfVisible();
    }

    /** Feedback event awaiting acknowledgement. */
    private FeedbackEvent pendingEvent;
    /** The currently open profile dialog. */
    private FullProfileDialog activeDialog;
    /** Cumulative active viewing duration. */
    private long activeViewMillis;
    /** Acknowledged active viewing duration. */
    private long acknowledgedViewMillis;
    /** Viewing duration awaiting acknowledgement. */
    private long pendingViewMillis;
    /** Viewing duration before opening the dialog. */
    private long dialogBaseMillis;

    private <T> Consumer<T> present(final Consumer<T> render) {
        return model -> SwingUtilities.invokeLater(() -> {
            if (!closed) {
                busy = false;
                render.accept(model);
            }
        });
    }

    private void visibilityChanged(final HierarchyEvent event) {
        if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
            resumeIfVisible();
        }
    }

    private void resumeIfVisible() {
        if (closed || !view.isShowing()) {
            return;
        }
        if (!started) {
            started = true;
            next();
        } else if (whenVisible != null) {
            Runnable render = whenVisible;
            whenVisible = null;
            render.run();
        } else if (exhausted && !busy && retry == null) {
            next();
        }
    }

    private void onVisible(final Runnable result) {
        if (view.isShowing()) {
            result.run();
        } else {
            whenVisible = result;
        }
    }

    /** The most recently submitted command. */
    private Runnable command;

    private void next() {
        exhausted = false;
        preview = null;
        view.displayError("Finding an eligible profile...");
        UUID requestId = UUID.randomUUID();
        submit(() -> previews.next(requestId, session.get()));
    }

    private void showPreview(final DiscoveryViewModel model) {
        exhausted = model.getStatus() == Status.EMPTY;
        switch (model.getStatus()) {
            case READY:
                preview = model;
                onVisible(() -> {
                    view.displayDiscoveryResult(model);
                    if (!token().equals(renderedToken)) {
                        sequence = 0;
                        activeViewMillis = 0;
                        acknowledgedViewMillis = 0;
                        pendingViewMillis = 0;
                        dialogBaseMillis = 0;
                        deliver(FeedbackEvent.previewShown(
                                UUID.randomUUID(),
                                token(),
                                ++sequence,
                                model.getCard().orElseThrow().getRenderedKeys()));
                    }
                });
                break;
            case SESSION_EXPIRED:
                handleSessionExpired();
                break;
            case VIEWER_UNAVAILABLE:
                onVisible(() -> {
                    started = false;
                    requestSetup.run();
                });
                break;
            case RETRYABLE_FAILURE:
                showRetry(model.getMessage());
                break;
            default:
                view.displayDiscoveryResult(model);
                break;
        }
    }

    private UUID token() {
        return preview.getCard().orElseThrow().getPreviewToken().orElseThrow();
    }

    private void action(final String action) {
        if (busy || closed || activeDialog != null) {
            return;
        }

        if ("RETRY".equals(action) && retry != null) {
            submit(retry);
            return;
        }

        if (retry != null) {
            return;
        }

        if ("REFRESH".equals(action) && preview == null) {
            next();
            return;
        }

        if (preview == null || !token().equals(renderedToken)) {
            return;
        }

        UUID exposure = token();

        if ("OPEN_PROFILE".equals(action)) {
            UUID requestId = UUID.randomUUID();

            submit(() -> interactions.open(
                    requestId, session.get(), exposure
            ));

            return;
        }

        FeedbackEvent.Type type;

        switch (action) {
            case "LIKE":
                type = FeedbackEvent.Type.LIKE;
                break;
            case "PASS":
                type = FeedbackEvent.Type.SWIPE;
                break;
            case "RECOMMEND_LESS":
                type = FeedbackEvent.Type.RECOMMEND_LESS;
                break;
            case "DISLIKE":
                type = FeedbackEvent.Type.DISLIKE;
                break;
            case "REFRESH":
                type = FeedbackEvent.Type.CLOSE;
                break;
            default:
                return;
        }

        deliver(FeedbackEvent.reaction(
                UUID.randomUUID(),
                exposure,
                ++sequence,
                type
        ));
    }

    private void showDetails(final DetailViewModel model) {
        switch (model.getStatus()) {
            case READY:
                onVisible(() -> {
                    dialogBaseMillis = activeViewMillis;
                    activeDialog = view.createDetailDialog(model);
                    view.setActionsEnabled(false);

                    activeDialog.addWindowListener(new WindowAdapter() {
                        @Override
                        public void windowOpened(final WindowEvent event) {
                            deliver(FeedbackEvent.profileOpened(
                                    UUID.randomUUID(),
                                    model.getPreviewToken(),
                                    ++sequence,
                                    model.getRenderedKeys()
                            ));
                        }
                    });

                    FullProfileDialog dialog = activeDialog;

                    try {
                        dialog.setVisible(true);
                    } finally {
                        dialog.stopTracking();
                        activeDialog = null;

                        flushActiveView();
                        restorePreviewActions();
                    }
                });
                break;

            case PROFILE_UNAVAILABLE:
                next();
                break;

            case SESSION_EXPIRED:
                handleSessionExpired();
                break;

            default:
                showRetry("Profile could not be loaded. Try again.");
                break;
        }
    }

    private void handleSessionExpired() {
        preview = null;
        renderedToken = null;
        pendingEvent = null;
        retry = null;

        closeActiveDialog();

        activeViewMillis = 0;
        acknowledgedViewMillis = 0;
        pendingViewMillis = 0;
        dialogBaseMillis = 0;

        view.displayError("Your session has expired.");
        onVisible(requestLogin);
    }

    private void closeActiveDialog() {
        if (activeDialog != null) {
            activeDialog.stopTracking();
            activeDialog.dispose();
        }
    }

    private void restorePreviewActions() {
        if (!closed
                && !busy
                && retry == null
                && activeDialog == null
                && preview != null
                && token().equals(renderedToken)) {

            view.displayDiscoveryResult(preview);
        }
    }

    private void recordActiveView(final long millis) {
        activeViewMillis = Math.max(
                activeViewMillis,
                dialogBaseMillis + millis
        );

        flushActiveView();
    }

    private void flushActiveView() {
        if (closed || busy || retry != null || preview == null) {
            return;
        }

        if (activeViewMillis <= acknowledgedViewMillis) {
            return;
        }

        pendingViewMillis = activeViewMillis;

        deliver(FeedbackEvent.activeView(
                UUID.randomUUID(),
                token(),
                ++sequence,
                pendingViewMillis
        ));
    }

    private void deliver(final FeedbackEvent event) {
        pendingEvent = event;
        submit(() -> interactions.interact(session.get(), event));
    }

    private void showReceipt(final InteractionViewModel receipt) {
        FeedbackEvent event = pendingEvent;
        if (event == null || !event.id().equals(receipt.getEventId())
                || !event.exposureId().equals(receipt.getExposureId())) {
            return;
        }
        if (receipt.getStatus()
                == InteractionOutputData.Status.RETRYABLE_FAILURE) {
            showRetry(receipt.getMessage());
            closeActiveDialog();
            return;
        }
        pendingEvent = null;
        switch (receipt.getStatus()) {
            case ACCEPTED:
            case ALREADY_APPLIED:

                if (event.closesExposure()) {
                    next();
                    break;
                }

                switch (event.type()) {
                    case PREVIEW_SHOWN:
                        renderedToken = event.exposureId();
                        break;

                    case OPEN:
                        if (activeDialog != null && activeDialog.isShowing()) {
                            activeDialog.startTracking(this::recordActiveView);
                        }
                        break;

                    case ACTIVE_VIEW:
                        acknowledgedViewMillis = Math.max(
                                acknowledgedViewMillis,
                                pendingViewMillis
                        );
                        break;

                    default:
                        break;
                }

                flushActiveView();
                restorePreviewActions();
                break;
            case SESSION_EXPIRED:
                handleSessionExpired();
                break;

            case REJECTED:
                busy = true;
                closeActiveDialog();
                activeViewMillis = acknowledgedViewMillis;
                busy = false;

                if (receipt.getRejection().orElseThrow()
                        == Rejection.PREVIEW_UNAVAILABLE) {
                    next();
                } else if (event.type() == FeedbackEvent.Type.PREVIEW_SHOWN) {
                    view.displayError(receipt.getMessage());
                } else {
                    restorePreviewActions();

                    onVisible(() -> JOptionPane.showMessageDialog(
                            view, receipt.getMessage()
                    ));
                }
                break;
            default:
                throw new IllegalStateException(
                        "Unexpected interaction status");
        }
    }

    private void showRetry(final String message) {
        retry = command;
        view.displayRetryableError(message);
    }

    private void submit(final Runnable task) {
        command = task;
        retry = null;
        busy = true;
        view.setActionsEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                task.run();
                return null;
            }

            @Override protected void done() {
                try {
                    get();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException exception) {
                    if (!closed) {
                        busy = false;
                        showRetry("Explore could not complete the request.");
                        closeActiveDialog();
                    }
                }
            }
        }.execute();
    }

    /**
     * Disconnects the view on the event-dispatch thread
     * when the owner ends the session.
     */
    @Override
    public void close() {
        closed = true;
        closeActiveDialog();
        view.removeHierarchyListener(visibility);
        view.setInteractionListener(null);
        view.displayEmptyFeed();
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                endSession.run();
                return null;
            }
        }.execute();
    }
}
