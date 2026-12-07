package usecase.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dataaccess.chat.ChatDatabase;
import dataaccess.chat.PersistentChatDataAccess;
import dataaccess.managematches.PersistentMatchDataAccess;
import dataaccess.profile.ProfileDataAccessObject;
import dataaccess.profile.ProfileDatabase;
import dataaccess.profile.ProfileJsonFileStorage;
import entity.Profile;
import interfaceadapter.chat.ChatController;
import interfaceadapter.chat.ChatPresenter;
import interfaceadapter.chat.ChatViewModel;
import interfaceadapter.profile.login.LoginPresenter;
import interfaceadapter.profile.login.LoginToken;
import interfaceadapter.profile.login.LoginViewModel;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.profile.login.LoginInputData;
import usecase.profile.login.LoginInteractor;

class ChatTwoAccountsPersistenceTest {
  /** One application launch: stores are rebuilt from the saved files, as Main does. */
  private static final class Launch {
    final ProfileDataAccessObject profiles = new ProfileDataAccessObject(new ProfileDatabase());
    final PersistentMatchDataAccess matches;
    final PersistentChatDataAccess chats;
    final LoginToken token = new LoginToken();
    final ChatViewModel chatState = new ChatViewModel();
    final ChatController chat;
    final LoginInteractor login;
    final LoginViewModel loginState = new LoginViewModel();

    Launch(Path profileFile, Path chatFile, Path matchFile) throws IOException {
      new ProfileJsonFileStorage(profiles).loadProfilesFromJson(profileFile);
      matches = new PersistentMatchDataAccess(profiles, matchFile);
      matches.load();
      chats = new PersistentChatDataAccess(new ChatDatabase(), profiles, chatFile);
      chats.load();
      chat =
          new ChatController(
              new ChatInteractor(profiles, chats, matches, matches, new ChatPresenter(chatState)),
              token);
      login = new LoginInteractor(profiles, new LoginPresenter(loginState, token));
    }
  /**
   * Verifies log in.
   *
   * @param username the username value
   */

    void logIn(String username) {
      login.execute(new LoginInputData(username, "secret"));
    }
  /**
   * Verifies log out.
   */

    void logOut() {
      token.clear();
    }
  }
  /**
   * Verifies two saved profiles share one conversation across logins and restarts.
   *
   * @param temp the temp value
   */

  @Test
  void twoSavedProfilesShareOneConversationAcrossLoginsAndRestarts(@TempDir Path temp)
      throws IOException {
    Path profileFile = temp.resolve("profiles.json");
    Path chatFile = temp.resolve("chats.json");
    Path matchFile = temp.resolve("matches.json");

    ProfileDataAccessObject signedUp = new ProfileDataAccessObject(new ProfileDatabase());
    Profile alice = new Profile("alice", "secret", "alice@example.com", "5550001");
    Profile bob = new Profile("bob", "secret", "bob@example.com", "5550002");
    signedUp.saveProfile(alice);
    signedUp.saveProfile(bob);
    new ProfileJsonFileStorage(signedUp).saveAllProfilesToJson(profileFile);

    Launch first = new Launch(profileFile, chatFile, matchFile);
    first.matches.saveMatch(
        alice.getUserId(), bob.getUserId(), Instant.parse("2026-12-01T10:00:00Z"));

    first.logIn("alice");
    assertTrue(first.loginState.getState().isSuccess());
    first.chat.openConversation(bob.getUserId());
    first.chat.sendMessage(bob.getUserId(), "hi bob");
    first.logOut();

    first.logIn("bob");
    first.chat.openConversation(alice.getUserId());
    assertEquals(1, first.chatState.getConversation().getMessages().size());
    assertEquals("hi bob", first.chatState.getConversation().getMessages().get(0).getContent());
    assertFalse(first.chatState.getConversation().getMessages().get(0).isSentByCurrentUser());
    first.chat.sendMessage(alice.getUserId(), "hi alice");

    Launch second = new Launch(profileFile, chatFile, matchFile);
    for (String username : new String[] {"alice", "bob"}) {
      Profile current = second.profiles.getProfile(username);
      assertNotNull(current);
      Profile other = second.profiles.getProfile(username.equals("alice") ? "bob" : "alice");
      second.logIn(username);
      second.chat.openConversation(other.getUserId());
      assertEquals(2, second.chatState.getConversation().getMessages().size(), username);
      assertEquals("hi bob", second.chatState.getConversation().getMessages().get(0).getContent());
      assertEquals(
          "hi alice", second.chatState.getConversation().getMessages().get(1).getContent());
      second.logOut();
    }
  }
}
