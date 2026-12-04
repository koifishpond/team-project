package use_case.Chat;

import java.util.List;

public interface ChatOutputBoundary {
    void presentProfiles(List<ChatParticipantData> profiles);

    void presentMatchedParticipants(List<ChatParticipantData> participants);

    void presentConversation(ChatOutputData conversation);

    void prepareFailView(String errorMessage);

    void prepareUnavailableView(String errorMessage);
}
