package interfaceadapter.chat;

import java.util.List;
import usecase.chat.ChatOutputBoundary;
import usecase.chat.ChatOutputData;
import usecase.chat.ChatParticipantData;

/** Represents ChatPresenter. */
public class ChatPresenter implements ChatOutputBoundary {
  private final ChatViewModel chatViewModel;

  /**
   * Creates a new ChatPresenter.
    *
   * @param chatViewModel the chat view model
   */
  public ChatPresenter(ChatViewModel chatViewModel) {
    this.chatViewModel = chatViewModel;
  }

  /**
   * Presents profiles to the view.
    *
   * @param profiles the profiles
   */
  @Override
  public void presentProfiles(List<ChatParticipantData> profiles) {
    chatViewModel.setProfiles(profiles);
  }

  /**
   * Presents matched participants to the view.
    *
   * @param participants the participants
   */
  @Override
  public void presentMatchedParticipants(List<ChatParticipantData> participants) {
    chatViewModel.setMatchedParticipants(participants);
  }

  /**
   * Presents conversation to the view.
    *
   * @param conversation the conversation
   */
  @Override
  public void presentConversation(ChatOutputData conversation) {
    chatViewModel.setConversation(conversation);
  }

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  @Override
  public void prepareFailView(String errorMessage) {
    chatViewModel.setErrorMessage(errorMessage);
  }

  /**
   * Prepares the view for unavailable view.
    *
   * @param errorMessage the error message
   */
  @Override
  public void prepareUnavailableView(String errorMessage) {
    chatViewModel.setUnavailable(errorMessage);
  }
}
