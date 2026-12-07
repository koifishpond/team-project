package usecase.chat;

/** Defines the ChatInputBoundary contract. */
public interface ChatInputBoundary {
  void loadProfiles();

  void loadMatchedParticipants(int userId);

  void openConversation(int currentUserId, int partnerUserId);

  void sendMessage(int senderUserId, int recipientUserId, String content);
}
