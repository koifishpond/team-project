package usecase.chat;

import static org.junit.jupiter.api.Assertions.*;

import dataaccess.chat.ChatDataAccessObject;
import dataaccess.chat.ChatDatabase;
import dataaccess.chat.ChatLastMessageDataAccess;
import dataaccess.chat.PersistentChatDataAccess;
import dataaccess.managematches.MatchDataAccessObject;
import dataaccess.profile.ProfileDataAccessObject;
import dataaccess.profile.ProfileDatabase;
import entity.ChatConversation;
import entity.Profile;
import interfaceadapter.chat.ChatController;
import interfaceadapter.chat.ChatPresenter;
import interfaceadapter.chat.ChatViewModel;
import interfaceadapter.managematches.MatchesPresenter;
import interfaceadapter.managematches.MatchesViewModel;
import interfaceadapter.profile.login.LoginToken;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.managematches.block.BlockInputData;
import usecase.managematches.block.BlockInteractor;
import usecase.managematches.listmatches.ListMatchesInputData;
import usecase.managematches.listmatches.ListMatchesInteractor;
import usecase.managematches.listmatches.ListMatchesOutputBoundary;
import usecase.managematches.listmatches.ListMatchesOutputData;
import usecase.managematches.unmatch.UnmatchInputData;
import usecase.managematches.unmatch.UnmatchInteractor;

class ChatMatchIntegrationTest {
  private static final int ALICE = 510000001;
  private static final int BOB = 510000002;
  private static final int CARA = 510000003;
  /**
   * Verifies real match store controls chat in both directions and after unmatch.
   *
   * @param temp the temp value
   */

  @Test
  void realMatchStoreControlsChatInBothDirectionsAndAfterUnmatch(@TempDir Path temp)
      throws IOException {
    ProfileDataAccessObject profiles = profiles();
    MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
    matches.saveMatch(ALICE, BOB, Instant.parse("2026-12-01T10:00:00Z"));
    PersistentChatDataAccess chats =
        new PersistentChatDataAccess(new ChatDatabase(), profiles, temp.resolve("chats.json"));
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

    PersistentChatDataAccess reloaded =
        new PersistentChatDataAccess(new ChatDatabase(), profiles, temp.resolve("chats.json"));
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
  /**
   * Verifies blocks either way and missing login or profile are rejected.
   */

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
  /**
   * Verifies direct blocks deny active matches in both directions.
   */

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
  /**
   * Verifies rematched pair appears only once in chat participants.
   */

  @Test
  void rematchedPairAppearsOnlyOnceInChatParticipants() {
    ProfileDataAccessObject profiles = profiles();
    MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
    matches.saveMatch(ALICE, BOB, Instant.now());
    matches.getActiveMatch(ALICE, BOB).end();
    matches.saveMatch(ALICE, BOB, Instant.now());
    ChatViewModel state = new ChatViewModel();
    ChatInteractor interactor =
        new ChatInteractor(
            profiles,
            new ChatDataAccessObject(new ChatDatabase()),
            matches,
            matches,
            new ChatPresenter(state));

    interactor.loadMatchedParticipants(ALICE);

    assertEquals(1, state.getMatchedParticipants().size());
    assertEquals(BOB, state.getMatchedParticipants().get(0).getUserId());
  }
  /**
   * Verifies failed save does not retain or present message.
   *
   * @param temp the temp value
   *
   * @throws IOException if failed save does not retain or present message fails
   */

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
    PersistentChatDataAccess chats =
        new PersistentChatDataAccess(database, profiles, notDirectory.resolve("chats.json"));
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
  /**
   * Verifies displays stored messages in timestamp order.
   */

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
  /**
   * Verifies last message ordering survives reloading saved chats.
   *
   * @param temp the temp value
   *
   * @throws IOException if last message ordering survives reloading saved chats fails
   */

  @Test
  void lastMessageOrderingSurvivesReloadingSavedChats(@TempDir Path temp) throws IOException {
    ProfileDataAccessObject profiles = profiles();
    MatchDataAccessObject matches = new MatchDataAccessObject(profiles);
    matches.saveMatch(ALICE, BOB, Instant.parse("2026-12-01T10:00:00Z"));
    matches.saveMatch(ALICE, CARA, Instant.parse("2026-12-02T10:00:00Z"));
    PersistentChatDataAccess chats =
        new PersistentChatDataAccess(new ChatDatabase(), profiles, temp.resolve("chats.json"));
    LoginToken token = new LoginToken();
    token.setUserId(ALICE);
    controller(profiles, matches, chats, new ChatViewModel(), token).sendMessage(BOB, "hello");

    PersistentChatDataAccess reloaded =
        new PersistentChatDataAccess(new ChatDatabase(), profiles, temp.resolve("chats.json"));
    reloaded.load();
    List<Integer> order = new ArrayList<>();
    new ListMatchesInteractor(
            matches,
            new ChatLastMessageDataAccess(reloaded),
            new ListMatchesOutputBoundary() {
  /**
   * Verifies prepare success view.
   *
   * @param outputData the outputData value
   */
              @Override
              public void prepareSuccessView(ListMatchesOutputData outputData) {
                outputData.getMatches().forEach(match -> order.add(match.getOtherUserId()));
              }
  /**
   * Verifies prepare fail view.
   *
   * @param errorMessage the errorMessage value
   */

              @Override
              public void prepareFailView(String errorMessage) {
                fail(errorMessage);
              }
            })
        .execute(new ListMatchesInputData(ALICE));

    assertEquals(List.of(BOB, CARA), order);
    assertNull(new ChatLastMessageDataAccess(reloaded).getLastMessageTime(ALICE, CARA));
  }
  /**
   * Handles controller behavior.
   *
   * @return the controller result
   */

  private static ChatController controller(
      ProfileDataAccessObject profiles,
      MatchDataAccessObject matches,
      ChatDataAccessInterface chats,
      ChatViewModel state,
      LoginToken token) {
    return new ChatController(
        new ChatInteractor(profiles, chats, matches, matches, new ChatPresenter(state)), token);
  }
  /**
   * Handles profiles behavior.
   *
   * @return the profiles result
   */

  private static ProfileDataAccessObject profiles() {
    ProfileDataAccessObject profiles = new ProfileDataAccessObject(new ProfileDatabase());
    profiles.saveProfile(Profile.restore("alice", "secret", "alice@example.com", "5550001", ALICE));
    profiles.saveProfile(Profile.restore("bob", "secret", "bob@example.com", "5550002", BOB));
    profiles.saveProfile(Profile.restore("cara", "secret", "cara@example.com", "5550003", CARA));
    return profiles;
  }
}
