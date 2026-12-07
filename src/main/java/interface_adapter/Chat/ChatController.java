package interfaceadapter.chat;

import interfaceadapter.profile.login.LoginToken;
import usecase.chat.ChatInputBoundary;

/** Represents ChatController. */
public class ChatController {
  private final ChatInputBoundary chatInputBoundary;
  private final LoginToken loginToken;

  /**
   * Creates a new ChatController.
    *
   * @param chatInputBoundary the chat input boundary
   * @param loginToken the login token
   */
  public ChatController(ChatInputBoundary chatInputBoundary, LoginToken loginToken) {
    this.chatInputBoundary = chatInputBoundary;
    this.loginToken = loginToken;
  }

  /**
   * Opens conversation.
    *
   * @param partnerUserId the partner user id
   */
  public void openConversation(int partnerUserId) {
    chatInputBoundary.openConversation(currentUserId(), partnerUserId);
  }

  /**
   * Sends message.
    *
   * @param recipientUserId the recipient user id
   * @param content the content
   */
  public void sendMessage(int recipientUserId, String content) {
    chatInputBoundary.sendMessage(currentUserId(), recipientUserId, content);
  }

  /**
   * Performs the current user id operation.
    *
   * @return the current user id
   */
  private int currentUserId() {
    Integer userId = loginToken.getUserId();
    return userId == null ? 0 : userId;
  }
}
