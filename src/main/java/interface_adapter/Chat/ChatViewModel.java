package interface_adapter.Chat;

import use_case.Chat.ChatOutputData;
import use_case.Chat.ChatParticipantData;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

public class ChatViewModel {
    private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
    private List<ChatParticipantData> profiles;
    private List<ChatParticipantData> matchedParticipants;
    private ChatOutputData conversation;
    private String errorMessage;

    public List<ChatParticipantData> getProfiles() {
        return profiles;
    }

    public List<ChatParticipantData> getMatchedParticipants() {
        return matchedParticipants;
    }

    public ChatOutputData getConversation() {
        return conversation;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setProfiles(List<ChatParticipantData> profiles) {
        this.profiles = profiles;
        this.matchedParticipants = null;
        this.conversation = null;
        this.errorMessage = null;
        propertyChangeSupport.firePropertyChange("profiles", null, profiles);
    }

    public void setMatchedParticipants(List<ChatParticipantData> matchedParticipants) {
        this.matchedParticipants = matchedParticipants;
        this.conversation = null;
        this.errorMessage = null;
        propertyChangeSupport.firePropertyChange("matchedParticipants", null, matchedParticipants);
    }

    public void setConversation(ChatOutputData conversation) {
        this.conversation = conversation;
        this.errorMessage = null;
        propertyChangeSupport.firePropertyChange("conversation", null, conversation);
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        propertyChangeSupport.firePropertyChange("error", null, errorMessage);
    }

    public void setUnavailable(String errorMessage) {
        this.conversation = null;
        this.errorMessage = errorMessage;
        propertyChangeSupport.firePropertyChange("unavailable", null, errorMessage);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        propertyChangeSupport.addPropertyChangeListener(listener);
    }
}
