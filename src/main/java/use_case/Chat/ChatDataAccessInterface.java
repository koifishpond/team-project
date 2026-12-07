package usecase.chat;

import entity.ChatConversation;
import java.io.IOException;
import java.util.List;

/** Defines the ChatDataAccessInterface contract. */
public interface ChatDataAccessInterface {
  ChatConversation getConversation(int firstUserId, int secondUserId);

  List<ChatConversation> getAllConversations();

  void saveConversation(ChatConversation conversation) throws IOException;
}
