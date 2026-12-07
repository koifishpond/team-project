package view.profile.login;

import interfaceadapter.profile.login.LoginController;
import interfaceadapter.profile.login.LoginViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import view.profile.LoginCommand;
import view.profile.NavigateCommand;
import view.profile.ProfileCommand;

/** Displays the login form and its related navigation actions. */
public class LoginView extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final Color SUCCESS_COLOR = new Color(35, 120, 65);
  private static final Color FAILURE_COLOR = new Color(175, 45, 45);

  private final LoginController loginController;
  private final Runnable onCreateProfile;
  private final Runnable onForgotPassword;
  private final LoginViewModel loginViewModel;
  private final JTextField usernameField = new JTextField(20);
  private final JPasswordField passwordField = new JPasswordField(20);
  private final JLabel statusLabel = new JLabel(" ");
  private final ProfileCommand loginCommand;
  private final ProfileCommand createProfileCommand;
  private final ProfileCommand forgotPasswordCommand;

  /** Creates the login screen and connects its actions to the supplied dependencies. */
  public LoginView(
      LoginController loginController,
      LoginViewModel loginViewModel,
      Runnable onCreateProfile,
      Runnable onForgotPassword) {
    this.loginController = loginController;
    this.loginViewModel = loginViewModel;
    this.onCreateProfile = onCreateProfile;
    this.onForgotPassword = onForgotPassword;
    this.loginCommand =
        new LoginCommand(
            loginController, usernameField::getText, () -> new String(passwordField.getPassword()));
    this.createProfileCommand = new NavigateCommand(onCreateProfile);
    this.forgotPasswordCommand = new NavigateCommand(onForgotPassword);

    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

    JPanel fieldsPanel = new JPanel(new GridLayout(0, 2, 8, 8));
    addField(fieldsPanel, "Username", usernameField);
    addField(fieldsPanel, "Password", passwordField);

    JButton loginButton = new JButton("Log in");
    loginButton.addActionListener(event -> loginCommand.execute());
    JButton createProfileButton = new JButton("Create profile");
    createProfileButton.addActionListener(event -> createProfileCommand.execute());
    JButton forgotPasswordButton = new JButton("Forgot your password?");
    forgotPasswordButton.addActionListener(event -> forgotPasswordCommand.execute());

    JPanel buttonsPanel = new JPanel();
    buttonsPanel.add(loginButton);
    buttonsPanel.add(createProfileButton);
    buttonsPanel.add(forgotPasswordButton);

    JPanel footerPanel = new JPanel(new BorderLayout(8, 8));
    footerPanel.add(statusLabel, BorderLayout.CENTER);
    footerPanel.add(buttonsPanel, BorderLayout.EAST);

    add(fieldsPanel, BorderLayout.CENTER);
    add(footerPanel, BorderLayout.SOUTH);
    loginViewModel.addPropertyChangeListener(event -> updateStatus());
  }
  /**
   * Verifies add field.
   *
   * @param panel the panel value
   * @param label the label value
   * @param field the field value
   */

  private void addField(JPanel panel, String label, JComponent field) {
    panel.add(new JLabel(label));
    panel.add(field);
  }
  /**
   * Verifies update status.
   */

  private void updateStatus() {
    Runnable update =
        () -> {
          LoginViewModel.State state = loginViewModel.getState();
          statusLabel.setText(state.getMessage());
          statusLabel.setForeground(state.isSuccess() ? SUCCESS_COLOR : FAILURE_COLOR);
        };
    if (SwingUtilities.isEventDispatchThread()) {
      update.run();
    } else {
      SwingUtilities.invokeLater(update);
    }
  }
}
