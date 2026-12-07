package dataaccess.chat;

import entity.ChatConversation;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import usecase.chat.ChatDataAccessInterface;
import usecase.profile.ProfileDataAccessInterface;

/** Represents PersistentChatDataAccess. */
public class PersistentChatDataAccess implements ChatDataAccessInterface {
  private final ChatDatabase database;
  private final ChatDataAccessObject memory;
  private final ChatJsonFileStorage storage;
  private final Path saveFile;

  /** Creates a new PersistentChatDataAccess. */
  public PersistentChatDataAccess(
      ChatDatabase database, ProfileDataAccessInterface profiles, Path saveFile) {
    this.database = database;
    this.memory = new ChatDataAccessObject(database);
    this.storage = new ChatJsonFileStorage(memory, profiles);
    this.saveFile = saveFile;
  }

  /**
   * Performs load.
   *
   * @throws IOException if the operation cannot be completed
   */
  public void load() throws IOException {
    storage.loadConversationsFromJson(saveFile);
  }

  @Override
  public ChatConversation getConversation(int firstUserId, int secondUserId) {
    return memory.getConversation(firstUserId, secondUserId);
  }

  @Override
  public List<ChatConversation> getAllConversations() {
    return memory.getAllConversations();
  }

  @Override
  public void saveConversation(ChatConversation conversation) throws IOException {
    ChatConversation previous =
        memory.getConversation(conversation.getFirstUserId(), conversation.getSecondUserId());
    memory.saveConversation(conversation);
    try {
      storage.saveAllConversationsToJson(saveFile);
    } catch (IOException exception) {
      if (previous == null) {
        database.deleteConversation(conversation.getFirstUserId(), conversation.getSecondUserId());
      } else {
        memory.saveConversation(previous);
      }
      throw exception;
    }
  }
}
