package interfaceadapter.managematches;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Everything the Matches screen shows. The view redraws whenever the state changes. */
public class MatchesViewModel {
  private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
  private State state = new State(new ArrayList<>(), "", false);

  /**
   * Returns the state.
    *
   * @return the state
   */
  public State getState() {
    return state;
  }

  /** Sets the state. */
  public void setState(List<Row> rows, String message, boolean error) {
    State previousState = state;
    state = new State(rows, message, error);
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

  /** One line in the matches list. */
  public static final class Row {
    private final int userId;
    private final String displayName;
    private final String matchedOn;

    /** Performs the Row operation. */
    public Row(int userId, String displayName, String matchedOn) {
      this.userId = userId;
      this.displayName = displayName;
      this.matchedOn = matchedOn;
    }

    /**
     * Returns the user id.
      *
     * @return the user id
     */
    public int getUserId() {
      return userId;
    }

    /**
     * Returns the display name.
      *
     * @return the display name
     */
    public String getDisplayName() {
      return displayName;
    }

    /**
     * Returns the matched on.
      *
     * @return the matched on
     */
    public String getMatchedOn() {
      return matchedOn;
    }

    /**
     * Returns a string representation of this object.
      *
     * @return the to string
     */
    @Override
    public String toString() {
      return displayName + "  (matched " + matchedOn + ")";
    }
  }

  /** Represents State. */
  public static final class State {
    private final List<Row> rows;
    private final String message;
    private final boolean error;

    /**
     * Performs the state operation.
      *
     * @param rows the rows
     * @param message the message
     * @param error the error
     * @return the state
     */
    private State(List<Row> rows, String message, boolean error) {
      this.rows = Collections.unmodifiableList(new ArrayList<>(rows));
      this.message = message;
      this.error = error;
    }

    /**
     * Returns the rows.
      *
     * @return the rows
     */
    public List<Row> getRows() {
      return rows;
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
     * Checks whether error.
      *
     * @return the is error
     */
    public boolean isError() {
      return error;
    }
  }
}
