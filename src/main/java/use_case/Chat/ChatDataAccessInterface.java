package usecase.chat;

import entity.ChatConversation;
import java.io.IOException;
import java.util.List;

/** Defines the ChatDataAccessInterface contract. */
public interface ChatDataAccessInterface {
  /**
   * Returns the conversation.
    *
   * @param firstUserId the first user id
   * @param secondUserId the second user id
   * @return the conversation
   */
  ChatConversation getConversation(int firstUserId, int secondUserId);

  /**
   * Returns the all conversations.
    *
   * @return the all conversations
   */
  List<ChatConversation> getAllConversations();

  /**
   * Saves conversation.
    *
   * @param conversation the conversation
   * @throws IOException if the operation cannot complete as requested
   */
  void saveConversation(ChatConversation conversation) throws IOException;
}
