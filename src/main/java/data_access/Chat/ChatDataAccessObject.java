package data_access.Chat;

import entity.ChatConversation;
import use_case.Chat.ChatDataAccessInterface;

import java.util.List;

public class ChatDataAccessObject implements ChatDataAccessInterface {
    private final ChatDatabase chatDatabase;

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
