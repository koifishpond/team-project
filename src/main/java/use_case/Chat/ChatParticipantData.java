package use_case.Chat;

public class ChatParticipantData {
    private final int userId;
    private final String username;

    public ChatParticipantData(int userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String toString() {
        return username;
    }
}
