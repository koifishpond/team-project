package use_case.Chat;

import java.time.LocalDateTime;

public class ChatMessageData {
    private final boolean sentByCurrentUser;
    private final String content;
    private final LocalDateTime sentTime;

    public ChatMessageData(boolean sentByCurrentUser, String content, LocalDateTime sentTime) {
        this.sentByCurrentUser = sentByCurrentUser;
        this.content = content;
        this.sentTime = sentTime;
    }

    public boolean isSentByCurrentUser() {
        return sentByCurrentUser;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getSentTime() {
        return sentTime;
    }
}
