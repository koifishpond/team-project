package dataaccess.chat;

import entity.ChatConversation;
import java.util.List;
import usecase.chat.ChatDataAccessInterface;

/** Represents ChatDataAccessObject. */
public class ChatDataAccessObject implements ChatDataAccessInterface {
  private final ChatDatabase chatDatabase;

  /**
   * Creates a new ChatDataAccessObject instance.
   *
   * @param chatDatabase the chat database value
   */
  public ChatDataAccessObject(ChatDatabase chatDatabase) {
    this.chatDatabase = chatDatabase;
  }

  @Override
  public ChatConversation getConversation(int firstUserId, int secondUserId) {
    return chatDatabase.getConversation(firstUserId, secondUserId);
  }

  @Override
  public List<ChatConversation> getAllConversations() {
    return chatDatabase.getAllConversations();
  }

  @Override
  public void saveConversation(ChatConversation conversation) {
    chatDatabase.saveConversation(conversation);
  }
}
