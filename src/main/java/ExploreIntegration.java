import dataaccess.discovery.InMemoryDiscoveryDataAccess;
import interfaceadapter.discovery.DetailPresenter;
import interfaceadapter.discovery.DetailViewModel;
import interfaceadapter.discovery.DiscoveryController;
import interfaceadapter.discovery.DiscoveryInteractionController;
import interfaceadapter.discovery.DiscoveryPresenter;
import interfaceadapter.discovery.DiscoveryViewModel;
import interfaceadapter.discovery.InteractionPresenter;
import interfaceadapter.discovery.InteractionViewModel;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Clock;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import usecase.discovery.DiscoveryDataAccessInterface;
import usecase.discovery.EligibilityPolicy;
import usecase.discovery.FeedbackDataAccessInterface;
import usecase.discovery.FeedbackEvent;
import usecase.discovery.InteractionOutputData;
import usecase.discovery.InteractionOutputData.Rejection;
import usecase.discovery.NextPreviewInteractor;
import usecase.discovery.NextPreviewOutputData.Status;
import usecase.discovery.OpenProfileDataAccessInterface;
import usecase.discovery.OpenProfileInteractor;
import usecase.discovery.PreviewOfferDataAccessInterface;
import usecase.discovery.RecordFeedbackInteractor;
import usecase.discovery.ViewerScorer;
import usecase.discovery.ViewerSessionDataAccessInterface;
import view.explore.ExploreView;
import view.explore.FullProfileDialog;

/** Wires the Explore panel to matchmaking. The caller retains navigation and login ownership. */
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

  /** Performs the createView operation. */
  public static ExploreView createView(
      final UUID viewerToken, final InMemoryDiscoveryDataAccess data, final Clock clock) {

    ExploreView exploreView = new ExploreView();
    connect(exploreView, viewerToken, data, clock);
    return exploreView;
  }

  /** Performs the connectSignedIn operation. */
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
        view,
        login::token,
        login.sessions(),
        profiles,
        offers,
        details,
        feedback,
        eligibility,
        clock,
        requestLogin,
        login::requestSetup,
        login::close);
  }

  /** Compatibility for the existing Explore fixture driver. */
  public static void connect(
      final ExploreView view,
      final UUID token,
      final InMemoryDiscoveryDataAccess data,
      final Clock clock) {
    connect(view, token, data, clock, new EligibilityPolicy());
  }

  /** Performs the connect operation. */
  public static void connect(
      final ExploreView view,
      final UUID token,
      final InMemoryDiscoveryDataAccess data,
      final Clock clock,
      final EligibilityPolicy eligibility) {
    new ExploreIntegration(
        view,
        () -> token,
        data,
        data,
        data,
        data,
        data,
        eligibility,
        clock,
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
    previews =
        new DiscoveryController(
            new NextPreviewInteractor(
                sessions,
                profiles,
                new DiscoveryPresenter(present(this::showPreview)),
                eligibility,
                new ViewerScorer(),
                clock,
                offers));

    interactions =
        new DiscoveryInteractionController(
            new RecordFeedbackInteractor(
                feedback, new InteractionPresenter(present(this::showReceipt))),
            new OpenProfileInteractor(details, new DetailPresenter(present(this::showDetails))));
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

  /**
   * Performs present.
   *
   * @param render the render value
   * @return the requested value
   */
  private <T> Consumer<T> present(final Consumer<T> render) {
    return model ->
        SwingUtilities.invokeLater(
            () -> {
              if (!closed) {
                busy = false;
                render.accept(model);
              }
            });
  }

  /**
   * Performs visibility changed.
   *
   * @param event the event value
   */
  private void visibilityChanged(final HierarchyEvent event) {
    if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
      resumeIfVisible();
    }
  }

  /** Performs resum isible. */
  private void resumeIfVisible() {
    if (closed || !view.isShowing()) {
      return;
    }
    if (!started) {
      started = true;
      next();
    } else {
      if (whenVisible != null) {
        Runnable render = whenVisible;
        whenVisible = null;
        render.run();
      } else {
        if (exhausted && !busy && retry == null) {
          next();
        }
      }
    }
  }

  /**
   * Performs on visible.
   *
   * @param result the result value
   */
  private void onVisible(final Runnable result) {
    if (view.isShowing()) {
      result.run();
    } else {
      whenVisible = result;
    }
  }

  /** The most recently submitted command. */
  private Runnable command;

  /** Performs next. */
  private void next() {
    exhausted = false;
    preview = null;
    view.displayError("Finding an eligible profile...");
    UUID requestId = UUID.randomUUID();
    submit(() -> previews.next(requestId, session.get()));
  }

  /**
   * Performs show preview.
   *
   * @param model the model value
   */
  private void showPreview(final DiscoveryViewModel model) {
    exhausted = model.getStatus() == Status.EMPTY;
    switch (model.getStatus()) {
      case READY:
        preview = model;
        onVisible(
            () -> {
              view.displayDiscoveryResult(model);
              if (!token().equals(renderedToken)) {
                sequence = 0;
                activeViewMillis = 0;
                acknowledgedViewMillis = 0;
                pendingViewMillis = 0;
                dialogBaseMillis = 0;
                deliver(
                    FeedbackEvent.previewShown(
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
        onVisible(
            () -> {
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

  /**
   * Performs token.
   *
   * @return the requested value
   */
  private UUID token() {
    return preview.getCard().orElseThrow().getPreviewToken().orElseThrow();
  }

  /**
   * Performs action.
   *
   * @param action the action value
   */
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
      submit(() -> interactions.open(requestId, session.get(), exposure));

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
    deliver(FeedbackEvent.reaction(UUID.randomUUID(), exposure, ++sequence, type));
  }

  /**
   * Performs show details.
   *
   * @param model the model value
   */
  private void showDetails(final DetailViewModel model) {
    switch (model.getStatus()) {
      case READY:
        onVisible(
            () -> {
              dialogBaseMillis = activeViewMillis;
              activeDialog = view.createDetailDialog(model);
              view.setActionsEnabled(false);

              activeDialog.addWindowListener(
                  new WindowAdapter() {
                    @Override
                    public void windowOpened(final WindowEvent event) {
                      deliver(
                          FeedbackEvent.profileOpened(
                              UUID.randomUUID(),
                              model.getPreviewToken(),
                              ++sequence,
                              model.getRenderedKeys()));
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

  /** Performs handl essio xpired. */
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

  /** Performs clos ctiv ialog. */
  private void closeActiveDialog() {
    if (activeDialog != null) {
      activeDialog.stopTracking();
      activeDialog.dispose();
    }
  }

  /** Performs restor revie ctions. */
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

  /**
   * Performs record active view.
   *
   * @param millis the millis value
   */
  private void recordActiveView(final long millis) {
    activeViewMillis = Math.max(activeViewMillis, dialogBaseMillis + millis);
    flushActiveView();
  }

  /** Performs flus ctiv iew. */
  private void flushActiveView() {
    if (closed || busy || retry != null || preview == null) {
      return;
    }

    if (activeViewMillis <= acknowledgedViewMillis) {
      return;
    }

    pendingViewMillis = activeViewMillis;
    deliver(FeedbackEvent.activeView(UUID.randomUUID(), token(), ++sequence, pendingViewMillis));
  }

  /**
   * Performs deliver.
   *
   * @param event the event value
   */
  private void deliver(final FeedbackEvent event) {
    pendingEvent = event;
    submit(() -> interactions.interact(session.get(), event));
  }

  /**
   * Performs show receipt.
   *
   * @param receipt the receipt value
   */
  private void showReceipt(final InteractionViewModel receipt) {
    FeedbackEvent event = pendingEvent;
    if (event == null
        || !event.id().equals(receipt.getEventId())
        || !event.exposureId().equals(receipt.getExposureId())) {
      return;
    }
    if (receipt.getStatus() == InteractionOutputData.Status.RETRYABLE_FAILURE) {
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
            acknowledgedViewMillis = Math.max(acknowledgedViewMillis, pendingViewMillis);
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

        if (receipt.getRejection().orElseThrow() == Rejection.PREVIEW_UNAVAILABLE) {
          next();
        } else {
          if (event.type() == FeedbackEvent.Type.PREVIEW_SHOWN) {
            view.displayError(receipt.getMessage());
          } else {
            restorePreviewActions();
            onVisible(() -> JOptionPane.showMessageDialog(view, receipt.getMessage()));
          }
        }
        break;
      default:
        throw new IllegalStateException("Unexpected interaction status");
    }
  }

  /**
   * Performs show retry.
   *
   * @param message the message value
   */
  private void showRetry(final String message) {
    retry = command;
    view.displayRetryableError(message);
  }

  /**
   * Performs submit.
   *
   * @param task the task value
   */
  private void submit(final Runnable task) {
    command = task;
    retry = null;
    busy = true;
    view.setActionsEnabled(false);
    new SwingWorker<Void, Void>() {
      /**
       * Runs the active interaction task in a background thread.
       *
       * @return the completed worker result
       */
      @Override
      protected Void doInBackground() {
        task.run();
        return null;
      }

      /** Handles completion of the background interaction task. */
      @Override
      protected void done() {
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

  /** Disconnects the view on the event-dispatch thread when the owner ends the session. */
  @Override
  public void close() {
    closed = true;
    closeActiveDialog();
    view.removeHierarchyListener(visibility);
    view.setInteractionListener(null);
    view.displayEmptyFeed();
    new SwingWorker<Void, Void>() {
      @Override
      protected Void doInBackground() {
        endSession.run();
        return null;
      }
    }.execute();
  }
}
