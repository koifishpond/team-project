import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import data_access.discovery.InMemoryDiscoveryDataAccess;
import entity.matchmaking.PairState;
import entity.matchmaking.ProfileFields;
import entity.matchmaking.ProfileId;
import interface_adapter.Profile.Login.LoginToken;
import interface_adapter.discovery.DiscoveryViewModel;
import java.awt.event.HierarchyEvent;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.discovery.DiscoveryDataAccessInterface;
import use_case.discovery.EligibilityPolicy;
import use_case.discovery.NextPreviewOutputData.Status;
import use_case.discovery.ProfileCommitResult;
import view.Explore.ExploreView;

class ExploreIntegrationTest {
    @Test
    void emptyFeedRefreshesOnReentryInTheSameDiscoverySession() throws Exception {
        Clock clock = Clock.systemUTC();
        InMemoryDiscoveryDataAccess data = new InMemoryDiscoveryDataAccess(clock);
        ProfileId viewer = new ProfileId(100000001);
        ProfileId candidate = new ProfileId(100000002);
        UUID viewerSetup = publish(data, viewer, "Viewer");
        LoginToken login = new LoginToken();
        login.setUserId(viewer.getValue());
        SignedInDiscovery session = new SignedInDiscovery(login, data, () -> { });
        List<UUID> reads = new CopyOnWriteArrayList<>();
        DiscoveryDataAccessInterface feed = (resolved, date) -> {
            reads.add(resolved.getDiscoverySessionId());
            return data.load(resolved, date);
        };
        ExploreIntegration[] binding = new ExploreIntegration[1];
        RecordingView[] view = new RecordingView[1];
        SwingUtilities.invokeAndWait(() -> {
            view[0] = new RecordingView();
            binding[0] = ExploreIntegration.connectSignedIn(view[0], session, feed, data, data, data,
                    new EligibilityPolicy(), clock, () -> { });
        });
        try {
            assertEquals(Status.EMPTY, view[0].awaitResult().getStatus());
            SwingUtilities.invokeAndWait(() -> view[0].navigate(false));
            publish(data, candidate, "Morgan");
            data.setPairState(data.resolve(viewerSetup).getViewer().orElseThrow(), candidate, PairState.clear());
            assertEquals(1, reads.size(), "An exhausted feed stays idle while hidden");
            SwingUtilities.invokeAndWait(() -> view[0].navigate(true));
            DiscoveryViewModel result = view[0].awaitResult();
            assertEquals(Status.READY, result.getStatus());
            assertEquals(candidate, result.getCard().orElseThrow().getProfileId());
            assertEquals(List.of(reads.get(0), reads.get(0)), reads);
        } finally {
            SwingUtilities.invokeAndWait(binding[0]::close);
        }
    }

    private static UUID publish(InMemoryDiscoveryDataAccess data, ProfileId owner, String name) {
        UUID token = data.startSession(owner);
        ProfileFields.Input fields = new ProfileFields.Input();
        fields.displayName = name;
        fields.dateOfBirth = LocalDate.of(1998, 1, 1);
        fields.audience = "ANY";
        assertEquals(ProfileCommitResult.Status.SUCCESS, data.createDraft(token).getStatus());
        assertEquals(ProfileCommitResult.Status.SUCCESS, data.commit(token, owner, 1,
                InMemoryDiscoveryDataAccess.Operation.SAVE, fields).getStatus());
        assertEquals(ProfileCommitResult.Status.SUCCESS, data.commit(token, owner, 2,
                InMemoryDiscoveryDataAccess.Operation.PUBLISH, null).getStatus());
        return token;
    }

    private static final class RecordingView extends ExploreView {
        private final LinkedBlockingQueue<DiscoveryViewModel> results = new LinkedBlockingQueue<>();
        private boolean visible = true;

        @Override
        public boolean isShowing() {
            return visible;
        }

        @Override
        public void displayDiscoveryResult(DiscoveryViewModel model) {
            super.displayDiscoveryResult(model);
            results.add(model);
        }

        void navigate(boolean showing) {
            visible = showing;
            dispatchEvent(new HierarchyEvent(this, HierarchyEvent.HIERARCHY_CHANGED,
                    this, null, HierarchyEvent.SHOWING_CHANGED));
        }

        DiscoveryViewModel awaitResult() throws InterruptedException {
            DiscoveryViewModel result = results.poll(5, TimeUnit.SECONDS);
            assertNotNull(result, "Explore should render a result");
            return result;
        }
    }
}
