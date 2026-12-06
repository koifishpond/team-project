package use_case.Chat;

import entity.ChatConversation;
import entity.Match;
import entity.Profile;
import entity.TextEntity;
import use_case.ManageMatches.ActiveMatchDataAccessInterface;
import use_case.ManageMatches.ListMatches.ListMatchesDataAccessInterface;
import use_case.Profile.ProfileDataAccessInterface;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ChatInteractor implements ChatInputBoundary {
    private final ProfileDataAccessInterface profileDataAccess;
    private final ChatDataAccessInterface chatDataAccess;
    private final ActiveMatchDataAccessInterface activeMatches;
    private final ListMatchesDataAccessInterface matches;
    private final ChatOutputBoundary chatOutputBoundary;

    public ChatInteractor(ProfileDataAccessInterface profileDataAccess,
                          ChatDataAccessInterface chatDataAccess,
                          ActiveMatchDataAccessInterface activeMatches,
                          ListMatchesDataAccessInterface matches,
                          ChatOutputBoundary chatOutputBoundary) {
        this.profileDataAccess = profileDataAccess;
        this.chatDataAccess = chatDataAccess;
        this.activeMatches = activeMatches;
        this.matches = matches;
        this.chatOutputBoundary = chatOutputBoundary;
    }

    @Override
    public void loadProfiles() {
        List<ChatParticipantData> profiles = new ArrayList<>();
        profileDataAccess.getAllProfiles().stream()
                .sorted(Comparator.comparing(Profile::getUsername))
                .forEach(profile -> profiles.add(
                        new ChatParticipantData(profile.getUserId(), profile.getUsername())));
        chatOutputBoundary.presentProfiles(profiles);
    }

    @Override
    public void loadMatchedParticipants(int userId) {
        if (profileDataAccess.getProfileByUserId(userId) == null) {
            chatOutputBoundary.prepareFailView("Both conversation participants must have profiles.");
            return;
        }

        List<ChatParticipantData> participants = new ArrayList<>();
        for (Match match : matches.getMatchesFor(userId)) {
            int otherUserId = match.getOtherUserId(userId);
            Profile matchedProfile = profileDataAccess.getProfileByUserId(otherUserId);
            if (match.isActive() && matchedProfile != null && isEligibleMatch(userId, otherUserId)) {
                participants.add(new ChatParticipantData(
                        matchedProfile.getUserId(), matchedProfile.getUsername()));
            }
        }
        participants.sort(Comparator.comparing(ChatParticipantData::getUsername));
        chatOutputBoundary.presentMatchedParticipants(participants);
    }

    @Override
    public void openConversation(int currentUserId, int partnerUserId) {
        Profile currentUser = profileDataAccess.getProfileByUserId(currentUserId);
        Profile partner = profileDataAccess.getProfileByUserId(partnerUserId);
        if (!areValidParticipants(currentUserId, partnerUserId, currentUser, partner)) {
            return;
        }

        ChatConversation conversation = chatDataAccess.getConversation(currentUserId, partnerUserId);
        List<ChatMessageData> messages = new ArrayList<>();
        if (conversation != null) {
            List<TextEntity> history = new ArrayList<>(conversation.getHistory().textHistory);
            history.sort(Comparator.comparing(message -> message.sentTime));
            for (TextEntity message : history) {
                boolean sentByFirstUser = message.sendByUser;
                boolean sentByCurrentUser = (currentUserId == conversation.getFirstUserId())
                        == sentByFirstUser;
                messages.add(new ChatMessageData(
                        sentByCurrentUser, message.returnContent(), message.sentTime));
            }
        }
        chatOutputBoundary.presentConversation(new ChatOutputData(
                currentUserId, partnerUserId, currentUser.getUsername(), partner.getUsername(), messages));
    }

    @Override
    public void sendMessage(int senderUserId, int recipientUserId, String content) {
        Profile sender = profileDataAccess.getProfileByUserId(senderUserId);
        Profile recipient = profileDataAccess.getProfileByUserId(recipientUserId);
        if (!areValidParticipants(senderUserId, recipientUserId, sender, recipient)) {
            return;
        }
        if (content == null || content.trim().isEmpty()) {
            chatOutputBoundary.prepareFailView("Message cannot be empty.");
            return;
        }

        ChatConversation existing = chatDataAccess.getConversation(senderUserId, recipientUserId);
        ChatConversation conversation = new ChatConversation(senderUserId, recipientUserId);
        if (existing != null) {
            for (TextEntity message : existing.getHistory().textHistory) {
                int previousSenderId = message.sendByUser
                        ? existing.getFirstUserId() : existing.getSecondUserId();
                conversation.addMessage(previousSenderId, message.returnContent(), message.sentTime);
            }
        }
        conversation.addMessage(senderUserId, content.trim(), LocalDateTime.now());
        try {
            chatDataAccess.saveConversation(conversation);
        } catch (IOException exception) {
            chatOutputBoundary.prepareFailView("Could not save message: " + exception.getMessage());
            return;
        }
        openConversation(senderUserId, recipientUserId);
    }

    private boolean areValidParticipants(int firstUserId, int secondUserId,
                                         Profile firstProfile, Profile secondProfile) {
        if (firstUserId == secondUserId) {
            chatOutputBoundary.prepareUnavailableView("You cannot start a conversation with yourself.");
            return false;
        }
        if (firstProfile == null || secondProfile == null) {
            chatOutputBoundary.prepareUnavailableView("Both conversation participants must have profiles.");
            return false;
        }
        if (!isEligibleMatch(firstUserId, secondUserId)) {
            chatOutputBoundary.prepareUnavailableView("You can only chat with an active match.");
            return false;
        }
        return true;
    }

    private boolean isEligibleMatch(int userId, int otherUserId) {
        return activeMatches.getActiveMatch(userId, otherUserId) != null
                && !matches.hasBlocked(userId, otherUserId)
                && !matches.hasBlocked(otherUserId, userId);
    }
}
