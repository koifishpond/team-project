package usecase.chat;

import java.util.List;

/** Defines the ChatOutputBoundary contract. */
public interface ChatOutputBoundary {
  void presentProfiles(List<ChatParticipantData> profiles);

  void presentMatchedParticipants(List<ChatParticipantData> participants);

  void presentConversation(ChatOutputData conversation);

  void prepareFailView(String errorMessage);

  void prepareUnavailableView(String errorMessage);
}
