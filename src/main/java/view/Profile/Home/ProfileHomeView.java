package view.profile.home;

import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

/** Displays the signed-in user's available sections. */
public class ProfileHomeView extends JPanel {
  private static final long serialVersionUID = 1L;

  /** Defines the sections available from the profile home screen. */
  public enum Section {
    TEXTING,
    MATCHING,
    EDIT_PREFERENCE,
    LOGOUT
  }

  /** Handles navigation to a selected section. */
  @FunctionalInterface
  public interface NavigationHandler {
    /**
     * Opens the selected profile section.
     *
     * @param section the section to open
     */
    void openSection(Section section);
  }

  /** Creates the profile home screen. */
  public ProfileHomeView(NavigationHandler navigationHandler) {
    setLayout(new GridLayout(1, 4, 8, 8));
    add(createButton("Texting", Section.TEXTING, navigationHandler));
    add(createButton("Matching", Section.MATCHING, navigationHandler));
    add(createButton("Edit Preference", Section.EDIT_PREFERENCE, navigationHandler));
    add(createButton("Log out", Section.LOGOUT, navigationHandler));
  }
  /**
   * Handles create button behavior.
   *
   * @param label the label value
   * @param section the section value
   * @param navigationHandler the navigationHandler value
   *
   * @return the create button result
   */

  private JButton createButton(String label, Section section, NavigationHandler navigationHandler) {
    JButton button = new JButton(label);
    button.addActionListener(event -> navigationHandler.openSection(section));
    return button;
  }
}
