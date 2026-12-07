package view.chat;

import interfaceadapter.chat.ChatController;
import interfaceadapter.chat.ChatViewModel;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import usecase.chat.ChatMessageData;
import usecase.chat.ChatOutputData;

/** Represents ChatView. */
public class ChatView extends JPanel {
  private static final long serialVersionUID = 1L;
  private final ChatController controller;
  private final ChatViewModel viewModel;
  private final DefaultListModel<String> messages = new DefaultListModel<>();
  private final JLabel status = new JLabel("Select a match.");
  private final JTextField messageField = new JTextField(32);
  private final JButton sendButton = new JButton("Send");

  /** Creates a new ChatView. */
  public ChatView(ChatController controller, ChatViewModel viewModel, Runnable onBack) {
    this.controller = controller;
    this.viewModel = viewModel;
    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

    JButton backButton = new JButton("Back to matches");
    backButton.addActionListener(event -> onBack.run());
    add(backButton, BorderLayout.NORTH);
    add(new JScrollPane(new JList<>(messages)), BorderLayout.CENTER);

    JPanel compose = new JPanel(new BorderLayout(8, 8));
    compose.add(status, BorderLayout.NORTH);
    compose.add(messageField, BorderLayout.CENTER);
    compose.add(sendButton, BorderLayout.EAST);
    add(compose, BorderLayout.SOUTH);

    messageField.setEnabled(false);
    sendButton.setEnabled(false);
    sendButton.addActionListener(event -> sendMessage());
    messageField.addActionListener(event -> sendMessage());
    viewModel.addPropertyChangeListener(
        event -> {
          if ("conversation".equals(event.getPropertyName())) {
            renderConversation();
          } else {
            if ("unavailable".equals(event.getPropertyName())) {
              messages.clear();
              messageField.setEnabled(false);
              sendButton.setEnabled(false);
              status.setText(viewModel.getErrorMessage());
            } else {
              if ("error".equals(event.getPropertyName())) {
                status.setText(viewModel.getErrorMessage());
              }
            }
          }
        });
  }
  /**
   * Verifies send message.
   */

  private void sendMessage() {
    ChatOutputData conversation = viewModel.getConversation();
    if (conversation != null) {
      controller.sendMessage(conversation.getPartnerUserId(), messageField.getText());
    }
  }
  /**
   * Verifies render conversation.
   */

  private void renderConversation() {
    ChatOutputData conversation = viewModel.getConversation();
    messages.clear();
    for (ChatMessageData message : conversation.getMessages()) {
      String sender = message.isSentByCurrentUser() ? "You" : conversation.getPartnerUsername();
      messages.addElement(sender + ": " + message.getContent());
    }
    status.setText("Chatting with " + conversation.getPartnerUsername());
    messageField.setEnabled(true);
    sendButton.setEnabled(true);
    messageField.setText("");
  }
}
