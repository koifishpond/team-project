package interfaceadapter.profile.createprofile;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Represents ProfileViewModel. */
public class ProfileViewModel {
  private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
  private State state = new State(false, "", null);

  /**
   * Returns the state.
    *
   * @return the state
   */
  public State getState() {
    return state;
  }

  /** Sets the state. */
  public void setState(boolean success, String message, String username) {
    State previousState = state;
    state = new State(success, message, username);
    propertyChangeSupport.firePropertyChange("state", previousState, state);
  }

  /**
   * Performs the add property change listener operation.
    *
   * @param listener the listener
   */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    propertyChangeSupport.addPropertyChangeListener(listener);
  }

  /** Represents State. */
  public static final class State {
    private final boolean success;
    private final String message;
    private final String username;

    /**
     * Performs the state operation.
      *
     * @param success the success
     * @param message the message
     * @param username the username
     * @return the state
     */
    private State(boolean success, String message, String username) {
      this.success = success;
      this.message = message;
      this.username = username;
    }

    /**
     * Checks whether success.
      *
     * @return the is success
     */
    public boolean isSuccess() {
      return success;
    }

    /**
     * Returns the message.
      *
     * @return the message
     */
    public String getMessage() {
      return message;
    }

    /**
     * Returns the username.
      *
     * @return the username
     */
    public String getUsername() {
      return username;
    }
  }
}
