package integration;

import data_access.ManageMatches.PersistentMatchDataAccess;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;

import entity.Preference;
import data_access.discovery.PreferenceDiscoveryBridge;
import java.util.Set;

import use_case.ManageMatches.ListMatches.ListMatchesInteractor;
import use_case.ManageMatches.ListMatches.ListMatchesInputData;
import use_case.ManageMatches.ListMatches.ListMatchesOutputBoundary;
import use_case.ManageMatches.ListMatches.ListMatchesOutputData;
import use_case.ManageMatches.ListMatches.MatchSummary;

import data_access.Profile.ProfileDatabase;
import data_access.Profile.ProfileDataAccessObject;
import entity.Profile;

import use_case.discovery.BackendAcceptedLike;

import data_access.ManageMatches.MatchDataAccessObject;
import entity.Match;

import data_access.discovery.InMemoryDiscoveryDataAccess;
import entity.matchmaking.ProfileFields;
import entity.matchmaking.ProfileId;
import interface_adapter.discovery.DiscoveryPresenter;
import interface_adapter.discovery.DiscoveryViewModel;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import use_case.discovery.DiscoveryFeatures;
import use_case.discovery.EligibilityPolicy;
import use_case.discovery.FeedbackEvent;
import use_case.discovery.FeedbackResult;
import use_case.discovery.NextPreviewInputData;
import use_case.discovery.NextPreviewInteractor;
import use_case.discovery.NextPreviewOutputData;
import use_case.discovery.ProfileCommitResult;
import use_case.discovery.ResolvedViewer;
import use_case.discovery.ViewerScorer;

import static org.junit.jupiter.api.Assertions.*;

final class MutualMatchIntegrationTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-29T19:00:00Z"), ZoneOffset.UTC);
    private static final ProfileId ALEX = new ProfileId(100000001);
    private static final ProfileId MORGAN = new ProfileId(100000002);

    @Test
    void reciprocalLikesAutomaticallyCreateOneMatch() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        // Alex likes Morgan.
        DiscoveryViewModel.Card preview = feed.card(feed.alex);
        assertEquals(FeedbackResult.APPLIED, feed.show(feed.alex, preview));

        FeedbackEvent like = action(preview, FeedbackEvent.Type.LIKE);
        assertEquals(FeedbackResult.APPLIED,
                feed.data.applyFeedback(feed.alex, like));

        // A one-sided Like should not create a match.
        assertTrue(feed.matchStore.getMatchesFor(ALEX.getValue()).isEmpty());
        assertTrue(feed.matchStore.getMatchesFor(MORGAN.getValue()).isEmpty());

        // Morgan likes Alex back.
        DiscoveryViewModel.Card incoming = feed.card(feed.morgan);
        assertEquals(FeedbackResult.APPLIED, feed.show(feed.morgan, incoming));

        FeedbackEvent reciprocal = action(incoming, FeedbackEvent.Type.LIKE);
        assertEquals(FeedbackResult.APPLIED,
                feed.data.applyFeedback(feed.morgan, reciprocal));

        // Both users should now have exactly one match.
        List<Match> alexMatches = feed.matchStore.getMatchesFor(ALEX.getValue());
        List<Match> morganMatches = feed.matchStore.getMatchesFor(MORGAN.getValue());

        assertEquals(1, alexMatches.size());
        assertEquals(1, morganMatches.size());

        Match match = alexMatches.get(0);
        assertTrue(match.isActive());
        assertEquals(MORGAN.getValue(), match.getOtherUserId(ALEX.getValue()));
        assertEquals(match, morganMatches.get(0));
        assertEquals(CLOCK.instant(), match.getMatchedAt());

        // Both matchmaking histories should register the match.
        assertEquals(1, feed.data.engagementMetrics(ALEX).confirmations());
        assertEquals(1, feed.data.engagementMetrics(MORGAN).confirmations());

        // Retrying the Like should not create another match.
        assertEquals(FeedbackResult.DUPLICATE,
                feed.data.applyFeedback(feed.morgan, reciprocal));

        assertEquals(1, feed.matchStore.getMatchesFor(ALEX.getValue()).size());
        assertEquals(1, feed.matchStore.getMatchesFor(MORGAN.getValue()).size());

        // Matched users should no longer appear in each other's feed.
        assertEquals(NextPreviewOutputData.Status.EMPTY,
                feed.next(feed.alex).getStatus());
        assertEquals(NextPreviewOutputData.Status.EMPTY,
                feed.next(feed.morgan).getStatus());

        // End the match and retry the original Like.
        match.end();

        assertEquals(FeedbackResult.DUPLICATE,
                feed.data.applyFeedback(feed.morgan, reciprocal));

        // The original match must remain inactive.
        assertEquals(1, feed.matchStore.getMatchesFor(ALEX.getValue()).size());
        assertEquals(1, feed.matchStore.getMatchesFor(MORGAN.getValue()).size());
        assertFalse(match.isActive());
    }

    @Test
    void replayedLikeAutomaticallyCreatesMatch() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        DiscoveryViewModel.Card preview = feed.card(feed.alex);
        assertEquals(FeedbackResult.APPLIED, feed.show(feed.alex, preview));

        FeedbackEvent like = action(preview, FeedbackEvent.Type.LIKE);
        assertEquals(FeedbackResult.APPLIED,
                feed.data.applyFeedback(feed.alex, like));

        DiscoveryViewModel.Card incoming = feed.card(feed.morgan);
        assertEquals(FeedbackResult.APPLIED, feed.show(feed.morgan, incoming));

        FeedbackEvent reciprocal = action(incoming, FeedbackEvent.Type.LIKE);

        BackendAcceptedLike replay = new BackendAcceptedLike(
                MORGAN, ALEX, reciprocal, CLOCK.instant());

        assertEquals(FeedbackResult.APPLIED,
                feed.data.replayAcceptedLike(replay));

        assertEquals(1, feed.matchStore.getMatchesFor(ALEX.getValue()).size());
        assertEquals(1, feed.matchStore.getMatchesFor(MORGAN.getValue()).size());

        assertEquals(FeedbackResult.DUPLICATE,
                feed.data.replayAcceptedLike(replay));

        assertEquals(1, feed.matchStore.getMatchesFor(ALEX.getValue()).size());
    }

    @Test
    void mutualMatchAppearsInBothUsersMatchLists() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        DiscoveryViewModel.Card preview = feed.card(feed.alex);
        assertEquals(FeedbackResult.APPLIED, feed.show(feed.alex, preview));
        assertEquals(FeedbackResult.APPLIED,
                feed.data.applyFeedback(feed.alex,
                        action(preview, FeedbackEvent.Type.LIKE)));

        DiscoveryViewModel.Card incoming = feed.card(feed.morgan);
        assertEquals(FeedbackResult.APPLIED, feed.show(feed.morgan, incoming));
        assertEquals(FeedbackResult.APPLIED,
                feed.data.applyFeedback(feed.morgan,
                        action(incoming, FeedbackEvent.Type.LIKE)));

        List<ListMatchesOutputData> results = new ArrayList<>();

        ListMatchesOutputBoundary presenter = new ListMatchesOutputBoundary() {
            @Override
            public void prepareSuccessView(ListMatchesOutputData outputData) {
                results.add(outputData);
            }

            @Override
            public void prepareFailView(String errorMessage) {
                throw new AssertionError(errorMessage);
            }
        };

        ListMatchesInteractor interactor =
                new ListMatchesInteractor(feed.matchStore, presenter);

        interactor.execute(new ListMatchesInputData(ALEX.getValue()));
        interactor.execute(new ListMatchesInputData(MORGAN.getValue()));

        assertEquals(2, results.size());
        assertEquals(1, results.get(0).getMatches().size());
        assertEquals(1, results.get(1).getMatches().size());

        MatchSummary alexMatch = results.get(0).getMatches().get(0);
        MatchSummary morganMatch = results.get(1).getMatches().get(0);

        assertEquals(MORGAN.getValue(), alexMatch.getOtherUserId());
        assertEquals("Morgan", alexMatch.getDisplayName());

        assertEquals(ALEX.getValue(), morganMatch.getOtherUserId());
        assertEquals("Alex", morganMatch.getDisplayName());
    }

    @Test
    void usersCanDiscoverWithoutSeededPairStates() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        assertEquals(NextPreviewOutputData.Status.READY,
                feed.next(feed.alex).getStatus());

        assertEquals(NextPreviewOutputData.Status.READY,
                feed.next(feed.morgan).getStatus());
    }

    @Test
    void outgoingBlockExcludesCandidate() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        feed.matchStore.addBlock(ALEX.getValue(), MORGAN.getValue());

        assertEquals(NextPreviewOutputData.Status.EMPTY,
                feed.next(feed.alex).getStatus());
    }

    @Test
    void incomingBlockExcludesCandidate() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        feed.matchStore.addBlock(MORGAN.getValue(), ALEX.getValue());

        assertEquals(NextPreviewOutputData.Status.EMPTY,
                feed.next(feed.alex).getStatus());
    }

    @Test
    void previouslyUnmatchedUsersRemainExcluded() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        feed.matchStore.saveMatch(
                ALEX.getValue(), MORGAN.getValue(), CLOCK.instant());

        Match match = feed.matchStore.getActiveMatch(
                ALEX.getValue(), MORGAN.getValue());

        assertNotNull(match);
        match.end();
        feed.matchStore.updateMatch(match);

        assertEquals(NextPreviewOutputData.Status.EMPTY,
                feed.next(feed.alex).getStatus());

        assertEquals(NextPreviewOutputData.Status.EMPTY,
                feed.next(feed.morgan).getStatus());
    }

    @Test
    void blockPreventsLikeOnPreviouslyShownCandidate() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        DiscoveryViewModel.Card preview = feed.card(feed.alex);

        assertEquals(FeedbackResult.APPLIED,
                feed.show(feed.alex, preview));

        feed.matchStore.addBlock(MORGAN.getValue(), ALEX.getValue());

        assertEquals(FeedbackResult.PREVIEW_UNAVAILABLE,
                feed.data.applyFeedback(feed.alex,
                        action(preview, FeedbackEvent.Type.LIKE)));

        assertTrue(feed.matchStore.getMatchesFor(ALEX.getValue()).isEmpty());

        assertEquals(NextPreviewOutputData.Status.EMPTY,
                feed.next(feed.alex).getStatus());
    }

    @Test
    void oneSidedLikeExcludesCandidateWithoutSeededPairState() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        DiscoveryViewModel.Card preview = feed.card(feed.alex);

        assertEquals(FeedbackResult.APPLIED,
                feed.show(feed.alex, preview));

        assertEquals(FeedbackResult.APPLIED,
                feed.data.applyFeedback(feed.alex,
                        action(preview, FeedbackEvent.Type.LIKE)));

        assertEquals(NextPreviewOutputData.Status.EMPTY,
                feed.next(feed.alex).getStatus());

        assertEquals(NextPreviewOutputData.Status.READY,
                feed.next(feed.morgan).getStatus());

        assertTrue(feed.matchStore.getMatchesFor(ALEX.getValue()).isEmpty());
    }

    @Test
    void passExcludesCandidateWithoutSeededPairState() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        DiscoveryViewModel.Card preview = feed.card(feed.alex);

        assertEquals(FeedbackResult.APPLIED,
                feed.show(feed.alex, preview));

        assertEquals(FeedbackResult.APPLIED,
                feed.data.applyFeedback(feed.alex,
                        action(preview, FeedbackEvent.Type.SWIPE)));

        assertEquals(NextPreviewOutputData.Status.EMPTY,
                feed.next(feed.alex).getStatus());

        assertEquals(NextPreviewOutputData.Status.READY,
                feed.next(feed.morgan).getStatus());
    }

    @Test
    void usersCreatedThroughPreferenceBridgeCanDiscoverEachOther() {
        ProfileDataAccessObject profiles =
                new ProfileDataAccessObject(new ProfileDatabase());

        profiles.saveProfile(Profile.restore(
                "Alex", "password", "alex@example.com",
                "4165550001", ALEX.getValue()));

        profiles.saveProfile(Profile.restore(
                "Morgan", "password", "morgan@example.com",
                "4165550002", MORGAN.getValue()));

        MatchDataAccessObject matchStore =
                new MatchDataAccessObject(profiles);

        InMemoryDiscoveryDataAccess data =
                new InMemoryDiscoveryDataAccess(CLOCK, matchStore);

        PreferenceDiscoveryBridge bridge =
                new PreferenceDiscoveryBridge(data);

        Preference alexPreference = new Preference(ALEX.getValue());
        alexPreference.firstName = "Alex";
        alexPreference.dateOfBirth = LocalDate.of(2000, 5, 12);
        alexPreference.gender = "Male";
        alexPreference.attractedTo = Set.of("Female");

        Preference morganPreference = new Preference(MORGAN.getValue());
        morganPreference.firstName = "Morgan";
        morganPreference.dateOfBirth = LocalDate.of(2000, 6, 15);
        morganPreference.gender = "Female";
        morganPreference.attractedTo = Set.of("Male");

        UUID alexToken = data.startSession(ALEX);
        UUID morganToken = data.startSession(MORGAN);

        ProfileCommitResult alexDraft =
                bridge.initializeProfile(alexToken, alexPreference);

        ProfileCommitResult morganDraft =
                bridge.initializeProfile(morganToken, morganPreference);

        assertEquals(ProfileCommitResult.Status.SUCCESS,
                alexDraft.getStatus());

        assertEquals(ProfileCommitResult.Status.SUCCESS,
                morganDraft.getStatus());

        assertEquals(ProfileCommitResult.Status.SUCCESS,
                data.commit(
                        alexToken,
                        ALEX,
                        alexDraft.getProfile().orElseThrow().getProfileRevision(),
                        InMemoryDiscoveryDataAccess.Operation.PUBLISH,
                        null
                ).getStatus());

        assertEquals(ProfileCommitResult.Status.SUCCESS,
                data.commit(
                        morganToken,
                        MORGAN,
                        morganDraft.getProfile().orElseThrow().getProfileRevision(),
                        InMemoryDiscoveryDataAccess.Operation.PUBLISH,
                        null
                ).getStatus());

        List<DiscoveryViewModel> results = new ArrayList<>();

        NextPreviewInteractor interactor = new NextPreviewInteractor(
                data,
                data,
                new DiscoveryPresenter(results::add),
                new EligibilityPolicy(),
                new ViewerScorer(),
                CLOCK,
                data
        );

        interactor.execute(
                new NextPreviewInputData(UUID.randomUUID(), alexToken));

        interactor.execute(
                new NextPreviewInputData(UUID.randomUUID(), morganToken));

        assertEquals(2, results.size());

        assertEquals(NextPreviewOutputData.Status.READY,
                results.get(0).getStatus());

        assertEquals(NextPreviewOutputData.Status.READY,
                results.get(1).getStatus());

        assertEquals(MORGAN,
                results.get(0).getCard().orElseThrow().getProfileId());

        assertEquals(ALEX,
                results.get(1).getCard().orElseThrow().getProfileId());
    }

    @Test
    void replayedLikeCannotCreateMatchAfterBlock() {
        Fixture feed = new Fixture(new EligibilityPolicy(), null);

        // Alex likes Morgan.
        DiscoveryViewModel.Card preview = feed.card(feed.alex);

        assertEquals(FeedbackResult.APPLIED,
                feed.show(feed.alex, preview));

        assertEquals(FeedbackResult.APPLIED,
                feed.data.applyFeedback(feed.alex,
                        action(preview, FeedbackEvent.Type.LIKE)));

        // Morgan sees Alex.
        DiscoveryViewModel.Card incoming = feed.card(feed.morgan);

        assertEquals(FeedbackResult.APPLIED,
                feed.show(feed.morgan, incoming));

        FeedbackEvent reciprocal =
                action(incoming, FeedbackEvent.Type.LIKE);

        // Alex blocks Morgan before the reciprocal Like is replayed.
        feed.matchStore.addBlock(ALEX.getValue(), MORGAN.getValue());

        BackendAcceptedLike replay = new BackendAcceptedLike(
                MORGAN, ALEX, reciprocal, CLOCK.instant());

        feed.data.replayAcceptedLike(replay);

        // Neither user should receive a match.
        assertTrue(feed.matchStore.getMatchesFor(ALEX.getValue()).isEmpty());
        assertTrue(feed.matchStore.getMatchesFor(MORGAN.getValue()).isEmpty());

        assertEquals(0, feed.data.engagementMetrics(ALEX).confirmations());
        assertEquals(0, feed.data.engagementMetrics(MORGAN).confirmations());
    }

    @Test
    void mutualMatchSaveFailureCanBeRetried(@TempDir Path temp)
            throws IOException {

        Path folder = temp.resolve("storage");
        Files.writeString(folder, "Prevent saving");
        Path file = folder.resolve("matches.json");

        Fixture feed = new Fixture(new EligibilityPolicy(), null, file);

        // Alex likes Morgan.
        DiscoveryViewModel.Card preview = feed.card(feed.alex);
        assertEquals(FeedbackResult.APPLIED,
                feed.show(feed.alex, preview));

        assertEquals(FeedbackResult.APPLIED,
                feed.data.applyFeedback(feed.alex,
                        action(preview, FeedbackEvent.Type.LIKE)));

        // Morgan likes Alex back, but storage is unavailable.
        DiscoveryViewModel.Card incoming = feed.card(feed.morgan);
        assertEquals(FeedbackResult.APPLIED,
                feed.show(feed.morgan, incoming));

        FeedbackEvent reciprocal =
                action(incoming, FeedbackEvent.Type.LIKE);

        assertEquals(FeedbackResult.RETRYABLE_FAILURE,
                feed.data.applyFeedback(feed.morgan, reciprocal));

        assertTrue(feed.matchStore.getMatchesFor(ALEX.getValue()).isEmpty());
        assertTrue(feed.matchStore.getMatchesFor(MORGAN.getValue()).isEmpty());

        // Restore storage and retry the original Like.
        Files.delete(folder);
        Files.createDirectory(folder);

        assertEquals(FeedbackResult.DUPLICATE,
                feed.data.applyFeedback(feed.morgan, reciprocal));

        assertEquals(1, feed.matchStore.getMatchesFor(ALEX.getValue()).size());
        assertEquals(1, feed.matchStore.getMatchesFor(MORGAN.getValue()).size());

        // Retry again to ensure no duplicate match is created.
        assertEquals(FeedbackResult.DUPLICATE,
                feed.data.applyFeedback(feed.morgan, reciprocal));

        assertEquals(1, feed.matchStore.getMatchesFor(ALEX.getValue()).size());

        // Verify persistence after restarting.
        PersistentMatchDataAccess reloaded =
                new PersistentMatchDataAccess(
                        new ProfileDataAccessObject(new ProfileDatabase()),
                        file);

        reloaded.load();

        assertNotNull(reloaded.getActiveMatch(
                ALEX.getValue(), MORGAN.getValue()));

        assertEquals(1, reloaded.getMatchesFor(ALEX.getValue()).size());
    }

    private static FeedbackEvent action(DiscoveryViewModel.Card card, FeedbackEvent.Type type) {
        return FeedbackEvent.reaction(UUID.randomUUID(), card.getPreviewToken().orElseThrow(), 2, type);
    }

    private static final class Fixture {
        final InMemoryDiscoveryDataAccess data;
        final MatchDataAccessObject matchStore;
        final EligibilityPolicy policy;
        final UUID alex;
        final UUID morgan;

        Fixture(EligibilityPolicy policy, Integer maxKm) {
            this(policy, maxKm, null);
        }

        Fixture(EligibilityPolicy policy, Integer maxKm, Path saveFile) {
            this.policy = policy;
            ProfileDataAccessObject profiles =
                    new ProfileDataAccessObject(new ProfileDatabase());

            profiles.saveProfile(Profile.restore(
                    "Alex", "password", "alex@example.com",
                    "4165550001", ALEX.getValue()));

            profiles.saveProfile(Profile.restore(
                    "Morgan", "password", "morgan@example.com",
                    "4165550002", MORGAN.getValue()));

            matchStore = saveFile == null
                    ? new MatchDataAccessObject(profiles)
                    : new PersistentMatchDataAccess(profiles, saveFile);
            data = new InMemoryDiscoveryDataAccess(CLOCK, matchStore);
            alex = publish(ALEX, "Alex", "TORONTO", maxKm);
            morgan = publish(MORGAN, "Morgan", "MISSISSAUGA", null);
        }

        UUID publish(ProfileId user, String name, String area, Integer maxKm) {
            UUID token = data.startSession(user);
            ProfileFields.Input fields = new ProfileFields.Input();
            fields.displayName = name;
            fields.dateOfBirth = LocalDate.now(CLOCK).minusYears(28);
            fields.audience = "ANY";
            fields.locationArea = area;
            fields.bio = "Public bio";
            fields.interestTags = List.of("BOOKS");
            fields.gender = "WOMAN";
            fields.showGender = true;
            fields.relationshipIntent = "LONG_TERM";
            fields.smoking = "NEVER";
            fields.drinking = "SOMETIMES";
            fields.maxKm = maxKm;
            fields.distanceMode = maxKm == null ? null : "HARD";
            assertEquals(ProfileCommitResult.Status.SUCCESS, data.createDraft(token).getStatus());
            assertEquals(ProfileCommitResult.Status.SUCCESS, data.commit(token, user, 1,
                    InMemoryDiscoveryDataAccess.Operation.SAVE, fields).getStatus());
            assertEquals(ProfileCommitResult.Status.SUCCESS, data.commit(token, user, 2,
                    InMemoryDiscoveryDataAccess.Operation.PUBLISH, null).getStatus());
            return token;
        }

        ResolvedViewer viewer(UUID token) {
            return data.resolve(token).getViewer().orElseThrow();
        }

        DiscoveryViewModel next(UUID token) {
            List<DiscoveryViewModel> results = new ArrayList<>();
            new NextPreviewInteractor(data, data, new DiscoveryPresenter(results::add), policy,
                    new ViewerScorer(), CLOCK, data).execute(new NextPreviewInputData(UUID.randomUUID(), token));
            return results.get(0);
        }

        DiscoveryViewModel.Card card(UUID token) {
            DiscoveryViewModel result = next(token);
            assertEquals(NextPreviewOutputData.Status.READY, result.getStatus());
            return result.getCard().orElseThrow();
        }

        FeedbackResult show(UUID token, DiscoveryViewModel.Card card) {
            return data.applyFeedback(token, FeedbackEvent.previewShown(UUID.randomUUID(),
                    card.getPreviewToken().orElseThrow(), 1, card.getRenderedKeys()));
        }
    }
}
