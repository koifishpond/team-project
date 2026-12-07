package interfaceadapter.chat;

import java.util.List;
import usecase.chat.ChatOutputBoundary;
import usecase.chat.ChatOutputData;
import usecase.chat.ChatParticipantData;

/** Represents ChatPresenter. */
public class ChatPresenter implements ChatOutputBoundary {
  private final ChatViewModel chatViewModel;

  public ChatPresenter(ChatViewModel chatViewModel) {
    this.chatViewModel = chatViewModel;
  }

  @Override
  public void presentProfiles(List<ChatParticipantData> profiles) {
    chatViewModel.setProfiles(profiles);
  }

  @Override
  public void presentMatchedParticipants(List<ChatParticipantData> participants) {
    chatViewModel.setMatchedParticipants(participants);
  }

  @Override
  public void presentConversation(ChatOutputData conversation) {
    chatViewModel.setConversation(conversation);
  }

  @Override
  public void prepareFailView(String errorMessage) {
    chatViewModel.setErrorMessage(errorMessage);
  }

  @Override
  public void prepareUnavailableView(String errorMessage) {
    chatViewModel.setUnavailable(errorMessage);
  }
}
