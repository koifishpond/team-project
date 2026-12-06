package use_case.Chat;

public interface ChatInputBoundary {
    void loadProfiles();

    void loadMatchedParticipants(int userId);

    void openConversation(int currentUserId, int partnerUserId);

    void sendMessage(int senderUserId, int recipientUserId, String content);
}
