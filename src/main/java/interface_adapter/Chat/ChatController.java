package interface_adapter.Chat;

import interface_adapter.Profile.Login.LoginToken;
import use_case.Chat.ChatInputBoundary;

public class ChatController {
    private final ChatInputBoundary chatInputBoundary;
    private final LoginToken loginToken;

    public ChatController(ChatInputBoundary chatInputBoundary, LoginToken loginToken) {
        this.chatInputBoundary = chatInputBoundary;
        this.loginToken = loginToken;
    }

    public void openConversation(int partnerUserId) {
        chatInputBoundary.openConversation(currentUserId(), partnerUserId);
    }

    public void sendMessage(int recipientUserId, String content) {
        chatInputBoundary.sendMessage(currentUserId(), recipientUserId, content);
    }

    private int currentUserId() {
        Integer userId = loginToken.getUserId();
        return userId == null ? 0 : userId;
    }
}
