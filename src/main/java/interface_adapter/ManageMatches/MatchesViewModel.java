package interface_adapter.ManageMatches;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Everything the Matches screen shows. The view redraws whenever the state changes. */
public class MatchesViewModel {
    private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
    private State state = new State(new ArrayList<>(), "", false);

    public State getState() {
        return state;
    }

    public void setState(List<Row> rows, String message, boolean error) {
        State previousState = state;
        state = new State(rows, message, error);
        propertyChangeSupport.firePropertyChange("state", previousState, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        propertyChangeSupport.addPropertyChangeListener(listener);
    }

    /** One line in the matches list. */
    public static final class Row {
        private final int userId;
        private final String displayName;
        private final String matchedOn;

        public Row(int userId, String displayName, String matchedOn) {
            this.userId = userId;
            this.displayName = displayName;
            this.matchedOn = matchedOn;
        }

        public int getUserId() {
            return userId;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getMatchedOn() {
            return matchedOn;
        }

        @Override
        public String toString() {
            return displayName + "  (matched " + matchedOn + ")";
        }
    }

    public static final class State {
        private final List<Row> rows;
        private final String message;
        private final boolean error;

        private State(List<Row> rows, String message, boolean error) {
            this.rows = Collections.unmodifiableList(new ArrayList<>(rows));
            this.message = message;
            this.error = error;
        }

        public List<Row> getRows() {
            return rows;
        }

        public String getMessage() {
            return message;
        }

        public boolean isError() {
            return error;
        }
    }
}
