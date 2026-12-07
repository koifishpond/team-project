package view.Profile.EditPreference;

import entity.Preference;
import entity.matchmaking.LocationArea;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.function.Consumer;

/**
 * Displays the form for editing and publishing user preferences.
 */
public final class EditPreferenceView extends JPanel {

    /** Spacing between the main layout components. */
    private static final int LAYOUT_GAP = 10;

    /** Padding around the preference form. */
    private static final int PADDING = 15;

    /** Spacing between form fields. */
    private static final int FORM_GAP = 8;

    /** Number of rows in the bio text area. */
    private static final int BIO_ROWS = 4;

    /** Number of columns in the bio text area. */
    private static final int BIO_COLUMNS = 25;

    private static final LocationArea[] CITIES = LocationArea.values();

    /** Input for the user's first name. */
    private final JTextField firstName = new JTextField();

    /** Input for the user's last name. */
    private final JTextField lastName = new JTextField();

    /** Input for the user's date of birth. */
    private final JTextField dateOfBirth = new JTextField();

    /** Selection of the user's gender. */
    private final JComboBox<String> gender =
            new JComboBox<>(new String[]{"Male", "Female"});

    /** Selection of interest in male profiles. */
    private final JCheckBox attractedToMale =
            new JCheckBox("Male");

    /** Selection of interest in female profiles. */
    private final JCheckBox attractedToFemale =
            new JCheckBox("Female");

    /** Selection of relationship intent. */
    private final JComboBox<String> intent =
            new JComboBox<>(new String[]{"NA", "Short", "Long"});

    private final JComboBox<String> city = new JComboBox<>();

    /** Input for the user's profile description. */
    private final JTextArea description =
            new JTextArea(BIO_ROWS, BIO_COLUMNS);

    /** ID of the user currently editing preferences. */
    private int userId;

    /**
     * Creates the preference editing form.
     *
     * @param onSave callback for saving preferences
     * @param onReturnHome callback for returning to the home screen
     */
    public EditPreferenceView(
            final Consumer<Preference> onSave,
            final Runnable onReturnHome) {

        setLayout(new BorderLayout(LAYOUT_GAP, LAYOUT_GAP));
        setBorder(BorderFactory.createEmptyBorder(
                PADDING, PADDING, PADDING, PADDING));

        JPanel form = new JPanel(
                new GridLayout(0, 2, FORM_GAP, FORM_GAP));

        form.add(new JLabel("First name"));
        form.add(firstName);

        form.add(new JLabel("Last name"));
        form.add(lastName);

        form.add(new JLabel("Date of birth (YYYY-MM-DD)"));
        form.add(dateOfBirth);

        form.add(new JLabel("Gender"));
        form.add(gender);

        JPanel attractionPanel = new JPanel();
        attractionPanel.add(attractedToMale);
        attractionPanel.add(attractedToFemale);

        form.add(new JLabel("Interested in"));
        form.add(attractionPanel);

        form.add(new JLabel("Relationship intent"));
        form.add(intent);

        city.addItem("Not specified");
        for (LocationArea area : CITIES) {
            city.addItem(area.getLabel());
        }
        form.add(new JLabel("City (optional)"));
        form.add(city);

        description.setLineWrap(true);
        description.setWrapStyleWord(true);

        form.add(new JLabel("Bio"));
        form.add(new JScrollPane(description));

        JButton saveButton = new JButton("Save and Publish");
        JButton backButton = new JButton("Back to Home");

        saveButton.addActionListener(event -> {
            try {
                onSave.accept(readPreference());
            } catch (DateTimeParseException exception) {
                showError("Enter your date of birth as YYYY-MM-DD.");
            }
        });

        backButton.addActionListener(event -> onReturnHome.run());

        JPanel buttons = new JPanel();
        buttons.add(backButton);
        buttons.add(saveButton);

        add(new JLabel("Edit Preferences"), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    /**
     * Reads the current form values into a preference entity.
     *
     * @return preferences entered by the user
     */
    private Preference readPreference() {
        Preference preference = new Preference(userId);

        preference.firstName = firstName.getText().strip();
        preference.lastName = lastName.getText().strip();

        preference.dateOfBirth =
                LocalDate.parse(dateOfBirth.getText().strip());

        preference.gender = (String) gender.getSelectedItem();
        preference.intent = (String) intent.getSelectedItem();
        int cityIndex = city.getSelectedIndex();
        if (cityIndex > 0) {
            preference.locationArea = CITIES[cityIndex - 1].name();
        }
        preference.description = description.getText();

        preference.attractedTo = new HashSet<>();

        if (attractedToMale.isSelected()) {
            preference.attractedTo.add("Male");
        }

        if (attractedToFemale.isSelected()) {
            preference.attractedTo.add("Female");
        }

        return preference;
    }

    /**
     * Loads the current user's preferences into the form.
     *
     * @param activeUserId the authenticated user's ID
     * @param preference the existing preferences, if available
     */
    public void loadPreference(
            final int activeUserId,
            final Preference preference) {

        this.userId = activeUserId;

        Preference loaded = preference == null
                ? new Preference(activeUserId) : preference;

        firstName.setText(loaded.firstName);
        lastName.setText(loaded.lastName);

        dateOfBirth.setText(loaded.dateOfBirth == null
                ? "" : loaded.dateOfBirth.toString());

        gender.setSelectedItem(loaded.gender);
        intent.setSelectedItem(loaded.intent);
        city.setSelectedIndex(0);
        for (int index = 0; index < CITIES.length; index++) {
            if (CITIES[index].name().equals(loaded.locationArea)) {
                city.setSelectedIndex(index + 1);
                break;
            }
        }
        description.setText(loaded.description);

        attractedToMale.setSelected(
                loaded.attractedTo != null
                        && loaded.attractedTo.contains("Male"));

        attractedToFemale.setSelected(
                loaded.attractedTo != null
                        && loaded.attractedTo.contains("Female"));
    }

    /**
     * Displays an error encountered while editing preferences.
     *
     * @param message the error message to display
     */
    public void showError(final String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Preference Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
