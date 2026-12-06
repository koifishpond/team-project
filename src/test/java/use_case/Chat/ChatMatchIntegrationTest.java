package use_case.Chat;

import data_access.Chat.ChatDataAccessObject;
import data_access.Chat.ChatDatabase;
import data_access.Chat.ChatLastMessageDataAccess;
import data_access.Chat.PersistentChatDataAccess;
import data_access.ManageMatches.MatchDataAccessObject;
import data_access.Profile.ProfileDataAccessObject;
import data_access.Profile.ProfileDatabase;
import entity.ChatConversation;
import entity.Profile;
import interface_adapter.Chat.ChatController;
import interface_adapter.Chat.ChatPresenter;
import interface_adapter.Chat.ChatViewModel;
import interface_adapter.ManageMatches.MatchesPresenter;
import interface_adapter.ManageMatches.MatchesViewModel;
import interface_adapter.Profile.Login.LoginToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.ManageMatches.Block.BlockInputData;
import use_case.ManageMatches.Block.BlockInteractor;
import use_case.ManageMatches.ListMatches.ListMatchesInputData;
import use_case.ManageMatches.ListMatches.ListMatchesInteractor;
import use_case.ManageMatches.ListMatches.ListMatchesOutputBoundary;
import use_case.ManageMatches.ListMatches.ListMatchesOutputData;
import use_case.ManageMatches.Unmatch.UnmatchInputData;
import use_case.ManageMatches.Unmatch.UnmatchInteractor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatMatchIntegrationTest {
    private static final int ALICE = 510000001;
    private static final int BOB = 510000002;
    private static final int CARA = 510000003;

    @Test
    void realMatchStoreControlsChatInBothDirectionsAndAfterUnmatch(@TempDir Path temp) throws IOException {
        ProfileDataAccessObject profiles = profiles();
        MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
        matches.saveMatch(ALICE, BOB, Instant.parse("2026-12-01T10:00:00Z"));
        PersistentChatDataAccess chats = new PersistentChatDataAccess(
                new ChatDatabase(), profiles, temp.resolve("chats.json"));
        ChatViewModel state = new ChatViewModel();
        LoginToken token = new LoginToken();
        ChatController controller = controller(profiles, matches, chats, state, token);

        token.setUserId(ALICE);
        controller.openConversation(BOB);
        assertEquals(BOB, state.getConversation().getPartnerUserId());
        controller.sendMessage(BOB, "hello");
        assertEquals("hello", state.getConversation().getMessages().get(0).getContent());
        assertTrue(Files.exists(temp.resolve("chats.json")));

        token.setUserId(BOB);
        controller.openConversation(ALICE);
        assertFalse(state.getConversation().getMessages().get(0).isSentByCurrentUser());
        controller.sendMessage(ALICE, "hi");
        assertEquals(2, state.getConversation().getMessages().size());

        PersistentChatDataAccess reloaded = new PersistentChatDataAccess(
                new ChatDatabase(), profiles, temp.resolve("chats.json"));
        reloaded.load();
        assertEquals(2, reloaded.getConversation(ALICE, BOB).getHistory().textHistory.size());

        new UnmatchInteractor(matches, new MatchesPresenter(new MatchesViewModel()))
                .execute(new UnmatchInputData(ALICE, BOB));
        controller.sendMessage(ALICE, "not allowed");
        assertNull(state.getConversation());
        assertEquals("You can only chat with an active match.", state.getErrorMessage());
        assertEquals(2, chats.getConversation(ALICE, BOB).getHistory().textHistory.size());
        token.setUserId(ALICE);
        controller.openConversation(BOB);
        assertNull(state.getConversation());
        assertEquals("You can only chat with an active match.", state.getErrorMessage());
    }

    @Test
    void blocksEitherWayAndMissingLoginOrProfileAreRejected() {
        ProfileDataAccessObject profiles = profiles();
        MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
        matches.saveMatch(ALICE, BOB, Instant.now());
        matches.saveMatch(ALICE, CARA, Instant.now());
        ChatDataAccessObject chats = new ChatDataAccessObject(new ChatDatabase());
        ChatViewModel state = new ChatViewModel();
        LoginToken token = new LoginToken();
        ChatController controller = controller(profiles, matches, chats, state, token);

        controller.openConversation(BOB);
        assertNull(state.getConversation());
        token.setUserId(ALICE);
        controller.openConversation(999999999);
        assertEquals("Both conversation participants must have profiles.", state.getErrorMessage());

        MatchesPresenter presenter = new MatchesPresenter(new MatchesViewModel());
        new BlockInteractor(matches, presenter).execute(new BlockInputData(BOB, ALICE));
        controller.openConversation(BOB);
        assertEquals("You can only chat with an active match.", state.getErrorMessage());
        matches.addBlock(ALICE, CARA);
        controller.openConversation(CARA);
        assertEquals("You can only chat with an active match.", state.getErrorMessage());
        token.setUserId(CARA);
        controller.sendMessage(ALICE, "blocked");
        assertEquals("You can only chat with an active match.", state.getErrorMessage());
        assertTrue(chats.getAllConversations().isEmpty());
    }

    @Test
    void directBlocksDenyActiveMatchesInBothDirections() {
        ProfileDataAccessObject profiles = profiles();
        MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
        matches.saveMatch(ALICE, BOB, Instant.now());
        matches.addBlock(ALICE, BOB);
        assertNotNull(matches.getActiveMatch(ALICE, BOB));
        ChatDataAccessObject chats = new ChatDataAccessObject(new ChatDatabase());
        ChatViewModel state = new ChatViewModel();
        LoginToken token = new LoginToken();
        ChatController controller = controller(profiles, matches, chats, state, token);

        token.setUserId(ALICE);
        controller.openConversation(BOB);
        assertNull(state.getConversation());
        assertEquals("You can only chat with an active match.", state.getErrorMessage());
        controller.sendMessage(BOB, "blocked");
        assertEquals("You can only chat with an active match.", state.getErrorMessage());

        token.setUserId(BOB);
        controller.openConversation(ALICE);
        assertNull(state.getConversation());
        assertEquals("You can only chat with an active match.", state.getErrorMessage());
        controller.sendMessage(ALICE, "blocked");
        assertEquals("You can only chat with an active match.", state.getErrorMessage());
        assertTrue(chats.getAllConversations().isEmpty());
    }

    @Test
    void rematchedPairAppearsOnlyOnceInChatParticipants() {
        ProfileDataAccessObject profiles = profiles();
        MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
        matches.saveMatch(ALICE, BOB, Instant.now());
        matches.getActiveMatch(ALICE, BOB).end();
        matches.saveMatch(ALICE, BOB, Instant.now());
        ChatViewModel state = new ChatViewModel();
        ChatInteractor interactor = new ChatInteractor(profiles,
                new ChatDataAccessObject(new ChatDatabase()), matches, matches,
                new ChatPresenter(state));

        interactor.loadMatchedParticipants(ALICE);

        assertEquals(1, state.getMatchedParticipants().size());
        assertEquals(BOB, state.getMatchedParticipants().get(0).getUserId());
    }

    @Test
    void failedSaveDoesNotRetainOrPresentMessage(@TempDir Path temp) throws IOException {
        ProfileDataAccessObject profiles = profiles();
        MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
        matches.saveMatch(ALICE, BOB, Instant.now());
        ChatDatabase database = new ChatDatabase();
        ChatConversation original = new ChatConversation(ALICE, BOB);
        original.addMessage(ALICE, "previous", LocalDateTime.parse("2026-01-01T10:00:00"));
        database.saveConversation(original);
        Path notDirectory = Files.createFile(temp.resolve("not-a-directory"));
        PersistentChatDataAccess chats = new PersistentChatDataAccess(
                database, profiles, notDirectory.resolve("chats.json"));
        ChatViewModel state = new ChatViewModel();
        LoginToken token = new LoginToken();
        token.setUserId(ALICE);
        ChatController controller = controller(profiles, matches, chats, state, token);

        controller.openConversation(BOB);
        controller.sendMessage(BOB, "unsaved");
        assertTrue(state.getErrorMessage().startsWith("Could not save message:"));
        assertEquals(1, chats.getConversation(ALICE, BOB).getHistory().textHistory.size());
        assertEquals(1, state.getConversation().getMessages().size());
    }

    @Test
    void displaysStoredMessagesInTimestampOrder() {
        ProfileDataAccessObject profiles = profiles();
        MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
        matches.saveMatch(ALICE, BOB, Instant.now());
        ChatDatabase database = new ChatDatabase();
        ChatConversation conversation = new ChatConversation(ALICE, BOB);
        conversation.addMessage(BOB, "later", LocalDateTime.parse("2026-01-02T10:00:00"));
        conversation.addMessage(ALICE, "earlier", LocalDateTime.parse("2026-01-01T10:00:00"));
        database.saveConversation(conversation);
        ChatViewModel state = new ChatViewModel();
        LoginToken token = new LoginToken();
        token.setUserId(ALICE);

        controller(profiles, matches, new ChatDataAccessObject(database), state, token)
                .openConversation(BOB);

        assertEquals("earlier", state.getConversation().getMessages().get(0).getContent());
        assertEquals("later", state.getConversation().getMessages().get(1).getContent());
    }

    @Test
    void lastMessageOrderingSurvivesReloadingSavedChats(@TempDir Path temp) throws IOException {
        ProfileDataAccessObject profiles = profiles();
        MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
        matches.saveMatch(ALICE, BOB, Instant.parse("2026-12-01T10:00:00Z"));
        matches.saveMatch(ALICE, CARA, Instant.parse("2026-12-02T10:00:00Z"));
        PersistentChatDataAccess chats = new PersistentChatDataAccess(
                new ChatDatabase(), profiles, temp.resolve("chats.json"));
        LoginToken token = new LoginToken();
        token.setUserId(ALICE);
        controller(profiles, matches, chats, new ChatViewModel(), token).sendMessage(BOB, "hello");

        PersistentChatDataAccess reloaded = new PersistentChatDataAccess(
                new ChatDatabase(), profiles, temp.resolve("chats.json"));
        reloaded.load();
        List<Integer> order = new ArrayList<>();
        new ListMatchesInteractor(matches, new ChatLastMessageDataAccess(reloaded),
                new ListMatchesOutputBoundary() {
                    @Override
                    public void prepareSuccessView(ListMatchesOutputData outputData) {
                        outputData.getMatches().forEach(match -> order.add(match.getOtherUserId()));
                    }

                    @Override
                    public void prepareFailView(String errorMessage) {
                        fail(errorMessage);
                    }
                }).execute(new ListMatchesInputData(ALICE));

        assertEquals(List.of(BOB, CARA), order);
        assertNull(new ChatLastMessageDataAccess(reloaded).getLastMessageTime(ALICE, CARA));
    }

    private static ChatController controller(ProfileDataAccessObject profiles,
                                             MatchDataAccessObject matches,
                                             ChatDataAccessInterface chats,
                                             ChatViewModel state,
                                             LoginToken token) {
        return new ChatController(new ChatInteractor(
                profiles, chats, matches, matches, new ChatPresenter(state)), token);
    }

    private static ProfileDataAccessObject profiles() {
        ProfileDataAccessObject profiles = new ProfileDataAccessObject(new ProfileDatabase());
        profiles.saveProfile(Profile.restore("alice", "secret", "alice@example.com", "5550001", ALICE));
        profiles.saveProfile(Profile.restore("bob", "secret", "bob@example.com", "5550002", BOB));
        profiles.saveProfile(Profile.restore("cara", "secret", "cara@example.com", "5550003", CARA));
        return profiles;
    }
}
