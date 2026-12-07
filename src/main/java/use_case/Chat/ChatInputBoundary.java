package usecase.chat;

/** Defines the ChatInputBoundary contract. */
public interface ChatInputBoundary {
  /**
   * Loads profiles and presents the result.
   */
  void loadProfiles();

  /**
   * Loads matched participants and presents the result.
    *
   * @param userId the user id
   */
  void loadMatchedParticipants(int userId);

  /**
   * Opens conversation.
    *
   * @param currentUserId the current user id
   * @param partnerUserId the partner user id
   */
  void openConversation(int currentUserId, int partnerUserId);

  /**
   * Sends message.
    *
   * @param senderUserId the sender user id
   * @param recipientUserId the recipient user id
   * @param content the content
   */
  void sendMessage(int senderUserId, int recipientUserId, String content);
}
