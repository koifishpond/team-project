package usecase.chat;

import java.util.List;

/** Defines the ChatOutputBoundary contract. */
public interface ChatOutputBoundary {
  /**
   * Presents profiles to the view.
    *
   * @param profiles the profiles
   */
  void presentProfiles(List<ChatParticipantData> profiles);

  /**
   * Presents matched participants to the view.
    *
   * @param participants the participants
   */
  void presentMatchedParticipants(List<ChatParticipantData> participants);

  /**
   * Presents conversation to the view.
    *
   * @param conversation the conversation
   */
  void presentConversation(ChatOutputData conversation);

  /**
   * Prepares the view for fail view.
    *
   * @param errorMessage the error message
   */
  void prepareFailView(String errorMessage);

  /**
   * Prepares the view for unavailable view.
    *
   * @param errorMessage the error message
   */
  void prepareUnavailableView(String errorMessage);
}
