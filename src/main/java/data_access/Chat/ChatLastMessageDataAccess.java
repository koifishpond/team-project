package dataaccess.chat;

import entity.ChatConversation;
import entity.TextEntity;
import java.time.Instant;
import java.time.ZoneId;
import usecase.chat.ChatDataAccessInterface;
import usecase.managematches.listmatches.LastMessageTimeDataAccessInterface;

/**
 * Reads the latest message time from saved chat history, so it survives restarts with the chats.
 */
public class ChatLastMessageDataAccess implements LastMessageTimeDataAccessInterface {
  private final ChatDataAccessInterface chats;

  /**
   * Creates a new ChatLastMessageDataAccess instance.
   *
   * @param chats the chats value
   */
  public ChatLastMessageDataAccess(ChatDataAccessInterface chats) {
    this.chats = chats;
  }

  @Override
  public Instant getLastMessageTime(int userId, int otherUserId) {
    ChatConversation conversation = chats.getConversation(userId, otherUserId);
    if (conversation == null) {
      return null;
    }
    Instant latest = null;
    for (TextEntity text : conversation.getHistory().textHistory) {
      Instant sent = text.sentTime.atZone(ZoneId.systemDefault()).toInstant();
      if (latest == null || sent.isAfter(latest)) {
        latest = sent;
      }
    }
    return latest;
  }
}
