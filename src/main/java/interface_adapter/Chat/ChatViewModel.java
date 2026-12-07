package interfaceadapter.chat;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import usecase.chat.ChatOutputData;
import usecase.chat.ChatParticipantData;

/** Represents ChatViewModel. */
public class ChatViewModel {
  private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
  private List<ChatParticipantData> profiles;
  private List<ChatParticipantData> matchedParticipants;
  private ChatOutputData conversation;
  private String errorMessage;

  /**
   * Returns the profiles.
    *
   * @return the profiles
   */
  public List<ChatParticipantData> getProfiles() {
    return profiles;
  }

  /**
   * Returns the matched participants.
    *
   * @return the matched participants
   */
  public List<ChatParticipantData> getMatchedParticipants() {
    return matchedParticipants;
  }

  /**
   * Returns the conversation.
    *
   * @return the conversation
   */
  public ChatOutputData getConversation() {
    return conversation;
  }

  /**
   * Returns the error message.
    *
   * @return the error message
   */
  public String getErrorMessage() {
    return errorMessage;
  }

  /** Sets the profiles. */
  public void setProfiles(List<ChatParticipantData> profiles) {
    this.profiles = profiles;
    this.matchedParticipants = null;
    this.conversation = null;
    this.errorMessage = null;
    propertyChangeSupport.firePropertyChange("profiles", null, profiles);
  }

  /** Sets the matchedParticipants. */
  public void setMatchedParticipants(List<ChatParticipantData> matchedParticipants) {
    this.matchedParticipants = matchedParticipants;
    this.conversation = null;
    this.errorMessage = null;
    propertyChangeSupport.firePropertyChange("matchedParticipants", null, matchedParticipants);
  }

  /** Sets the conversation. */
  public void setConversation(ChatOutputData conversation) {
    this.conversation = conversation;
    this.errorMessage = null;
    propertyChangeSupport.firePropertyChange("conversation", null, conversation);
  }

  /**
   * Sets the error message.
    *
   * @param errorMessage the error message
   */
  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
    propertyChangeSupport.firePropertyChange("error", null, errorMessage);
  }

  /** Sets the unavailable. */
  public void setUnavailable(String errorMessage) {
    this.conversation = null;
    this.errorMessage = errorMessage;
    propertyChangeSupport.firePropertyChange("unavailable", null, errorMessage);
  }

  /**
   * Performs the add property change listener operation.
    *
   * @param listener the listener
   */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    propertyChangeSupport.addPropertyChangeListener(listener);
  }
}
