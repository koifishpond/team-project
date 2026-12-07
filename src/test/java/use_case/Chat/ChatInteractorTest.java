package usecase.chat;

import static org.junit.jupiter.api.Assertions.*;

import dataaccess.chat.ChatDataAccessObject;
import dataaccess.chat.ChatDatabase;
import dataaccess.chat.ChatJsonFileStorage;
import dataaccess.managematches.MatchDataAccessObject;
import dataaccess.profile.ProfileDataAccessObject;
import dataaccess.profile.ProfileDatabase;
import entity.ChatConversation;
import entity.Profile;
import interfaceadapter.chat.ChatPresenter;
import interfaceadapter.chat.ChatViewModel;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ChatInteractorTest {
  private static final int FIRST_USER_ID = 400000001;
  private static final int SECOND_USER_ID = 400000002;
  private static final int THIRD_USER_ID = 400000003;
  /**
   * Verifies sends and presents message from either participant perspective.
   */

  @Test
  void sendsAndPresentsMessageFromEitherParticipantPerspective() {
    ProfileDatabase profiles = profilesWithTwoUsers();
    ChatDatabase chats = new ChatDatabase();
    ChatViewModel viewModel = new ChatViewModel();
    MatchDataAccessObject matches = matchesForFirstTwoUsers(profiles);
    ChatInteractor interactor =
        new ChatInteractor(
            new ProfileDataAccessObject(profiles),
            new ChatDataAccessObject(chats),
            matches,
            matches,
            new ChatPresenter(viewModel));

    interactor.loadMatchedParticipants(SECOND_USER_ID);
    assertEquals(FIRST_USER_ID, viewModel.getMatchedParticipants().get(0).getUserId());

    interactor.sendMessage(FIRST_USER_ID, SECOND_USER_ID, "  Hello there  ");

    assertEquals(1, chats.getAllConversations().size());
    assertEquals("Hello there", viewModel.getConversation().getMessages().get(0).getContent());
    assertTrue(viewModel.getConversation().getMessages().get(0).isSentByCurrentUser());

    interactor.openConversation(SECOND_USER_ID, FIRST_USER_ID);
    assertFalse(viewModel.getConversation().getMessages().get(0).isSentByCurrentUser());
  }
  /**
   * Verifies rejects blank messages and self conversations.
   */

  @Test
  void rejectsBlankMessagesAndSelfConversations() {
    ProfileDatabase profiles = profilesWithTwoUsers();
    ChatDatabase chats = new ChatDatabase();
    ChatViewModel viewModel = new ChatViewModel();
    MatchDataAccessObject matches = matchesForFirstTwoUsers(profiles);
    ChatInteractor interactor =
        new ChatInteractor(
            new ProfileDataAccessObject(profiles),
            new ChatDataAccessObject(chats),
            matches,
            matches,
            new ChatPresenter(viewModel));

    interactor.sendMessage(FIRST_USER_ID, SECOND_USER_ID, "  ");
    assertEquals("Message cannot be empty.", viewModel.getErrorMessage());
    assertTrue(chats.getAllConversations().isEmpty());

    interactor.openConversation(FIRST_USER_ID, FIRST_USER_ID);
    assertEquals("You cannot start a conversation with yourself.", viewModel.getErrorMessage());

    interactor.openConversation(FIRST_USER_ID, 499999999);
    assertEquals("Both conversation participants must have profiles.", viewModel.getErrorMessage());
  }
  /**
   * Verifies rejects unmatched profiles for opening and sending.
   */

  @Test
  void rejectsUnmatchedProfilesForOpeningAndSending() {
    ProfileDatabase profiles = profilesWithThreeUsers();
    ChatDatabase chats = new ChatDatabase();
    ChatViewModel viewModel = new ChatViewModel();
    MatchDataAccessObject matches = matchesForFirstTwoUsers(profiles);
    ChatInteractor interactor =
        new ChatInteractor(
            new ProfileDataAccessObject(profiles),
            new ChatDataAccessObject(chats),
            matches,
            matches,
            new ChatPresenter(viewModel));

    assertNull(matches.getActiveMatch(FIRST_USER_ID, THIRD_USER_ID));
    interactor.loadMatchedParticipants(FIRST_USER_ID);
    assertEquals(1, viewModel.getMatchedParticipants().size());
    assertEquals(SECOND_USER_ID, viewModel.getMatchedParticipants().get(0).getUserId());

    interactor.openConversation(FIRST_USER_ID, THIRD_USER_ID);
    assertEquals("You can only chat with an active match.", viewModel.getErrorMessage());
    interactor.sendMessage(FIRST_USER_ID, THIRD_USER_ID, "Not allowed");
    assertEquals("You can only chat with an active match.", viewModel.getErrorMessage());
    assertTrue(chats.getAllConversations().isEmpty());
  }
  /**
   * Verifies persists and restores conversation history.
   *
   * @param tempDirectory the tempDirectory value
   *
   * @throws IOException if persists and restores conversation history fails
   */

  @Test
  void persistsAndRestoresConversationHistory(@TempDir Path tempDirectory) throws IOException {
    ProfileDatabase profiles = profilesWithTwoUsers();
    ProfileDataAccessObject profileDataAccess = new ProfileDataAccessObject(profiles);
    ChatDatabase firstDatabase = new ChatDatabase();
    ChatDataAccessObject firstDataAccess = new ChatDataAccessObject(firstDatabase);
    ChatConversation conversation = new ChatConversation(FIRST_USER_ID, SECOND_USER_ID);
    conversation.addMessage(
        SECOND_USER_ID, "Reply", java.time.LocalDateTime.parse("2026-01-02T03:04:05"));
    firstDataAccess.saveConversation(conversation);
    Path saveFile = tempDirectory.resolve("chats.json");
    new ChatJsonFileStorage(firstDataAccess, profileDataAccess)
        .saveAllConversationsToJson(saveFile);

    ChatDatabase restoredDatabase = new ChatDatabase();
    ChatDataAccessObject restoredDataAccess = new ChatDataAccessObject(restoredDatabase);
    new ChatJsonFileStorage(restoredDataAccess, profileDataAccess)
        .loadConversationsFromJson(saveFile);

    assertEquals(
        "Reply",
        restoredDataAccess
            .getConversation(SECOND_USER_ID, FIRST_USER_ID)
            .getHistory()
            .textHistory
            .get(0)
            .returnContent());
    assertFalse(
        restoredDataAccess
            .getConversation(SECOND_USER_ID, FIRST_USER_ID)
            .getHistory()
            .textHistory
            .get(0)
            .sendByUser);
  }
  /**
   * Handles profiles with two users behavior.
   *
   * @return the profiles with two users result
   */

  private ProfileDatabase profilesWithTwoUsers() {
    ProfileDatabase database = new ProfileDatabase();
    database.saveProfile(
        Profile.restore("alice", "secret", "alice@example.com", "555-0001", FIRST_USER_ID));
    database.saveProfile(
        Profile.restore("bob", "secret", "bob@example.com", "555-0002", SECOND_USER_ID));
    return database;
  }
  /**
   * Handles profiles with three users behavior.
   *
   * @return the profiles with three users result
   */

  private ProfileDatabase profilesWithThreeUsers() {
    ProfileDatabase database = profilesWithTwoUsers();
    database.saveProfile(
        Profile.restore("carol", "secret", "carol@example.com", "555-0003", THIRD_USER_ID));
    return database;
  }
  /**
   * Handles matches for first two users behavior.
   *
   * @param profiles the profiles value
   *
   * @return the matches for first two users result
   */

  private MatchDataAccessObject matchesForFirstTwoUsers(ProfileDatabase profiles) {
    MatchDataAccessObject matches =
        new MatchDataAccessObject(new ProfileDataAccessObject(profiles));
    matches.saveMatch(FIRST_USER_ID, SECOND_USER_ID, Instant.parse("2026-01-01T00:00:00Z"));
    return matches;
  }
}
