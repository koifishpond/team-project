package dataaccess.chat;

import entity.ChatConversation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Represents ChatDatabase. */
public class ChatDatabase {
  private final Map<String, ChatConversation> conversations = new HashMap<>();

  /**
   * Returns the conversation.
   *
   * @param secondUserId the second user id value
   * @return the requested value
   */
  public ChatConversation getConversation(int firstUserId, int secondUserId) {
    return conversations.get(key(firstUserId, secondUserId));
  }

  /**
   * Returns the all conversations.
   *
   * @return the requested value
   */
  public List<ChatConversation> getAllConversations() {
    return new ArrayList<>(conversations.values());
  }

  /** Saves the conversation. */
  public void saveConversation(ChatConversation conversation) {
    if (conversation == null) {
      throw new IllegalArgumentException("conversation cannot be null");
    }
    conversations.put(
        key(conversation.getFirstUserId(), conversation.getSecondUserId()), conversation);
  }

  /**
   * Performs delete conversation.
   *
   * @param secondUserId the second user id value
   */
  public void deleteConversation(int firstUserId, int secondUserId) {
    conversations.remove(key(firstUserId, secondUserId));
  }

  /**
   * Performs key.
   *
   * @param secondUserId the second user id value
   * @return the requested value
   */
  private String key(int firstUserId, int secondUserId) {
    return Math.min(firstUserId, secondUserId) + ":" + Math.max(firstUserId, secondUserId);
  }
}
