package view.managematches;

import interfaceadapter.managematches.MatchesController;
import interfaceadapter.managematches.MatchesViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

/** The Matches screen: a list of active matches with Open chat, Unmatch and Block buttons. */
public class MatchesView extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final Color ERROR_COLOR = new Color(175, 45, 45);

  private final MatchesController controller;
  private final MatchesViewModel viewModel;
  private final IntConsumer onOpenChat;
  private final DefaultListModel<MatchesViewModel.Row> listModel = new DefaultListModel<>();
  private final JList<MatchesViewModel.Row> matchesList = new JList<>(listModel);
  private final JLabel statusLabel = new JLabel(" ");
  private final JButton openChatButton = new JButton("Open chat");
  private final JButton unmatchButton = new JButton("Unmatch");
  private final JButton blockButton = new JButton("Block");
  /**
   * Handles matches view behavior.
   */

  public MatchesView(
      MatchesController controller, MatchesViewModel viewModel, IntConsumer onOpenChat) {
    this(controller, viewModel, onOpenChat, null);
  }

  /**
   * Creates the matches screen.
   *
   * @param onOpenChat called with the other user's ID when "Open chat" is clicked
   */
  public MatchesView(
      MatchesController controller,
      MatchesViewModel viewModel,
      IntConsumer onOpenChat,
      Runnable onReturnHome) {
    this.controller = controller;
    this.viewModel = viewModel;
    this.onOpenChat = onOpenChat;

    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

    matchesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    matchesList.addListSelectionListener(event -> updateButtons());

    openChatButton.addActionListener(event -> openChat());
    unmatchButton.addActionListener(event -> confirmAndUnmatch());
    blockButton.addActionListener(event -> confirmAndBlock());
    JButton refreshButton = new JButton("Refresh");
    refreshButton.addActionListener(event -> controller.loadMatches());
    JButton backButton = new JButton("Back to Home");
    backButton.addActionListener(event -> onReturnHome.run());

    JPanel buttonsPanel = new JPanel();
    if (onReturnHome != null) {
      buttonsPanel.add(backButton);
    }
    buttonsPanel.add(openChatButton);
    buttonsPanel.add(unmatchButton);
    buttonsPanel.add(blockButton);
    buttonsPanel.add(refreshButton);

    JPanel footerPanel = new JPanel(new BorderLayout(8, 8));
    footerPanel.add(statusLabel, BorderLayout.CENTER);
    footerPanel.add(buttonsPanel, BorderLayout.EAST);

    add(new JLabel("Your matches"), BorderLayout.NORTH);
    add(new JScrollPane(matchesList), BorderLayout.CENTER);
    add(footerPanel, BorderLayout.SOUTH);

    viewModel.addPropertyChangeListener(event -> refresh());
    updateButtons();
  }
  /**
   * Verifies open chat.
   */

  private void openChat() {
    MatchesViewModel.Row selected = matchesList.getSelectedValue();
    if (selected != null) {
      onOpenChat.accept(selected.getUserId());
    }
  }
  /**
   * Verifies confirm and unmatch.
   */

  private void confirmAndUnmatch() {
    MatchesViewModel.Row selected = matchesList.getSelectedValue();
    if (selected != null
        && confirm(
            "Unmatch "
                + selected.getDisplayName()
                + "? Neither of you will be able to send new messages.")) {
      controller.unmatch(selected.getUserId());
    }
  }
  /**
   * Verifies confirm and block.
   */

  private void confirmAndBlock() {
    MatchesViewModel.Row selected = matchesList.getSelectedValue();
    if (selected != null
        && confirm(
            "Block "
                + selected.getDisplayName()
                + "? They will never be able to contact you again.")) {
      controller.block(selected.getUserId());
    }
  }
  /**
   * Handles confirm behavior.
   *
   * @param question the question value
   *
   * @return the confirm result
   */

  private boolean confirm(String question) {
    int answer =
        JOptionPane.showConfirmDialog(
            this,
            question,
            "Are you sure?",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
    return answer == JOptionPane.YES_OPTION;
  }
  /**
   * Verifies update buttons.
   */

  private void updateButtons() {
    boolean somethingSelected = matchesList.getSelectedValue() != null;
    openChatButton.setEnabled(somethingSelected);
    unmatchButton.setEnabled(somethingSelected);
    blockButton.setEnabled(somethingSelected);
  }
  /**
   * Verifies refresh.
   */

  private void refresh() {
    Runnable update =
        () -> {
          MatchesViewModel.State state = viewModel.getState();
          listModel.clear();
          for (MatchesViewModel.Row row : state.getRows()) {
            listModel.addElement(row);
          }
          statusLabel.setText(state.getMessage().isEmpty() ? " " : state.getMessage());
          statusLabel.setForeground(state.isError() ? ERROR_COLOR : getForeground());
          updateButtons();
        };
    if (SwingUtilities.isEventDispatchThread()) {
      update.run();
    } else {
      SwingUtilities.invokeLater(update);
    }
  }
}
