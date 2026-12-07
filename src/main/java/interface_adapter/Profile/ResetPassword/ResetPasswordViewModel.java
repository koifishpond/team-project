package interfaceadapter.profile.resetpassword;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Represents ResetPasswordViewModel. */
public class ResetPasswordViewModel {
  /** Defines the available Step values. */
  public enum Step {
    VERIFY_ACCOUNT,
    NEW_PASSWORD
  }

  private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
  private State state = new State(Step.VERIFY_ACCOUNT, "", false);

  /**
   * Returns the state.
    *
   * @return the state
   */
  public State getState() {
    return state;
  }

  /**
   * Performs the show new password step operation.
   */
  public void showNewPasswordStep() {
    setState(Step.NEW_PASSWORD, "", false);
  }

  /**
   * Performs the show message operation.
    *
   * @param message the message
   */
  public void showMessage(String message) {
    setState(state.getStep(), message, false);
  }

  /**
   * Performs the complete operation.
    *
   * @param message the message
   */
  public void complete(String message) {
    setState(Step.VERIFY_ACCOUNT, message, true);
  }

  /**
   * Performs the add property change listener operation.
    *
   * @param listener the listener
   */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    propertyChangeSupport.addPropertyChangeListener(listener);
  }

  /**
   * Sets the state.
    *
   * @param step the step
   * @param message the message
   * @param completed the completed
   */
  private void setState(Step step, String message, boolean completed) {
    State previousState = state;
    state = new State(step, message, completed);
    propertyChangeSupport.firePropertyChange("state", previousState, state);
  }

  /** Represents State. */
  public static final class State {
    private final Step step;
    private final String message;
    private final boolean completed;

    /**
     * Performs the state operation.
      *
     * @param step the step
     * @param message the message
     * @param completed the completed
     * @return the state
     */
    private State(Step step, String message, boolean completed) {
      this.step = step;
      this.message = message;
      this.completed = completed;
    }

    /**
     * Returns the step.
      *
     * @return the step
     */
    public Step getStep() {
      return step;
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
     * Checks whether completed.
      *
     * @return the is completed
     */
    public boolean isCompleted() {
      return completed;
    }
  }
}
