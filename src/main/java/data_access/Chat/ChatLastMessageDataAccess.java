package data_access.Chat;

import entity.ChatConversation;
import entity.TextEntity;
import use_case.Chat.ChatDataAccessInterface;
import use_case.ManageMatches.ListMatches.LastMessageTimeDataAccessInterface;

import java.time.Instant;
import java.time.ZoneId;

/** Reads the latest message time from saved chat history, so it survives restarts with the chats. */
public class ChatLastMessageDataAccess implements LastMessageTimeDataAccessInterface {
    private final ChatDataAccessInterface chats;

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
