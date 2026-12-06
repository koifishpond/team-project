package view.Profile.EditPreference;

import entity.Preference;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.function.Consumer;

public class EditPreferenceView extends JPanel {

    private final JTextField firstName = new JTextField();
    private final JTextField lastName = new JTextField();
    private final JTextField dateOfBirth = new JTextField();

    private final JComboBox<String> gender =
            new JComboBox<>(new String[]{"Male", "Female"});

    private final JCheckBox attractedToMale =
            new JCheckBox("Male");

    private final JCheckBox attractedToFemale =
            new JCheckBox("Female");

    private final JComboBox<String> intent =
            new JComboBox<>(new String[]{"NA", "Short", "Long"});

    private final JTextArea description = new JTextArea(4, 25);

    private int userId;

    public EditPreferenceView(Consumer<Preference> onSave,
                              Runnable onReturnHome) {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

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

    private Preference readPreference() {
        Preference preference = new Preference(userId);

        preference.firstName = firstName.getText().strip();
        preference.lastName = lastName.getText().strip();

        preference.dateOfBirth =
                LocalDate.parse(dateOfBirth.getText().strip());

        preference.gender = (String) gender.getSelectedItem();
        preference.intent = (String) intent.getSelectedItem();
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

    public void loadPreference(int userId, Preference preference) {
        this.userId = userId;

        if (preference == null) {
            preference = new Preference(userId);
        }

        firstName.setText(preference.firstName);
        lastName.setText(preference.lastName);

        dateOfBirth.setText(preference.dateOfBirth == null
                ? "" : preference.dateOfBirth.toString());

        gender.setSelectedItem(preference.gender);
        intent.setSelectedItem(preference.intent);

        description.setText(preference.description);

        attractedToMale.setSelected(
                preference.attractedTo != null
                        && preference.attractedTo.contains("Male"));

        attractedToFemale.setSelected(
                preference.attractedTo != null
                        && preference.attractedTo.contains("Female"));
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Preference Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}