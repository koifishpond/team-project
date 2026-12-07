package dataaccess.chat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import entity.ChatConversation;
import entity.TextEntity;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import usecase.chat.ChatDataAccessInterface;
import usecase.profile.ProfileDataAccessInterface;

/** Represents ChatJsonFileStorage. */
public class ChatJsonFileStorage {
  private final ChatDataAccessInterface chatDataAccess;
  private final ProfileDataAccessInterface profileDataAccess;
  private final ObjectMapper objectMapper = new ObjectMapper();

  /**
   * Creates a new ChatJsonFileStorage instance.
   *
   * @param profileDataAccess the profile data access value
   */
  public ChatJsonFileStorage(
      ChatDataAccessInterface chatDataAccess, ProfileDataAccessInterface profileDataAccess) {
    this.chatDataAccess = chatDataAccess;
    this.profileDataAccess = profileDataAccess;
  }

  /** Saves the allConversationsToJson. */
  public void saveAllConversationsToJson(Path destination) throws IOException {
    Path absoluteDestination = destination.toAbsolutePath();
    Path parentDirectory = absoluteDestination.getParent();
    Files.createDirectories(parentDirectory);

    ArrayNode conversations = objectMapper.createArrayNode();
    for (ChatConversation conversation : chatDataAccess.getAllConversations()) {
      ObjectNode conversationNode = conversations.addObject();
      conversationNode.put("firstUserId", conversation.getFirstUserId());
      conversationNode.put("secondUserId", conversation.getSecondUserId());
      ArrayNode messages = conversationNode.putArray("messages");
      for (TextEntity message : conversation.getHistory().textHistory) {
        ObjectNode messageNode = messages.addObject();
        messageNode.put("sendByFirstUser", message.sendByUser);
        messageNode.put("content", message.returnContent());
        messageNode.put("sentTime", message.sentTime.toString());
      }
    }

    Path temporaryFile = Files.createTempFile(parentDirectory, "chats-", ".json.tmp");
    try {
      objectMapper
          .writerWithDefaultPrettyPrinter()
          .writeValue(temporaryFile.toFile(), conversations);
      try {
        Files.move(
            temporaryFile,
            absoluteDestination,
            StandardCopyOption.ATOMIC_MOVE,
            StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException exception) {
        Files.move(temporaryFile, absoluteDestination, StandardCopyOption.REPLACE_EXISTING);
      }
    } finally {
      Files.deleteIfExists(temporaryFile);
    }
  }

  /** Loads the conversationsFromJson. */
  public void loadConversationsFromJson(Path source) throws IOException {
    if (Files.notExists(source)) {
      return;
    }
    JsonNode conversationArray = objectMapper.readTree(source.toFile());
    if (conversationArray == null || !conversationArray.isArray()) {
      throw new IOException("Chat save file must contain a JSON array.");
    }

    List<ChatConversation> conversations = new ArrayList<>();
    Set<String> participantPairs = new HashSet<>();
    for (JsonNode conversationNode : conversationArray) {
      ChatConversation conversation = readConversation(conversationNode);
      String pair = conversation.getFirstUserId() + ":" + conversation.getSecondUserId();
      if (!participantPairs.add(pair)) {
        throw new IOException("Chat save file contains duplicate conversations.");
      }
      conversations.add(conversation);
    }

    for (ChatConversation conversation : conversations) {
      chatDataAccess.saveConversation(conversation);
    }
  }

  /**
   * Performs read conversation.
   *
   * @param conversationNode the conversation node value
   * @return the requested value
   * @throws IOException if the operation cannot be completed
   */
  private ChatConversation readConversation(JsonNode conversationNode) throws IOException {
    if (!conversationNode.isObject()) {
      throw new IOException("Each saved conversation must be a JSON object.");
    }
    JsonNode firstIdNode = conversationNode.get("firstUserId");
    JsonNode secondIdNode = conversationNode.get("secondUserId");
    JsonNode messagesNode = conversationNode.get("messages");
    if (firstIdNode == null
        || !firstIdNode.canConvertToInt()
        || secondIdNode == null
        || !secondIdNode.canConvertToInt()
        || messagesNode == null
        || !messagesNode.isArray()) {
      throw new IOException("Each saved conversation must have valid participants and messages.");
    }

    int firstUserId = firstIdNode.intValue();
    int secondUserId = secondIdNode.intValue();
    if (firstUserId >= secondUserId
        || profileDataAccess.getProfileByUserId(firstUserId) == null
        || profileDataAccess.getProfileByUserId(secondUserId) == null) {
      throw new IOException("Saved conversation participants must be distinct existing profiles.");
    }

    ChatConversation conversation = new ChatConversation(firstUserId, secondUserId);
    for (JsonNode messageNode : messagesNode) {
      readMessage(messageNode, conversation);
    }
    return conversation;
  }

  /**
   * Performs read message.
   *
   * @param conversation the conversation value
   * @throws IOException if the operation cannot be completed
   */
  private void readMessage(JsonNode messageNode, ChatConversation conversation) throws IOException {
    if (!messageNode.isObject()) {
      throw new IOException("Each saved message must be a JSON object.");
    }
    JsonNode senderNode = messageNode.get("sendByFirstUser");
    JsonNode contentNode = messageNode.get("content");
    JsonNode sentTimeNode = messageNode.get("sentTime");
    if (senderNode == null
        || !senderNode.isBoolean()
        || contentNode == null
        || !contentNode.isTextual()
        || contentNode.asText().trim().isEmpty()
        || sentTimeNode == null
        || !sentTimeNode.isTextual()) {
      throw new IOException(
          "Each saved message must have a sender, non-empty content, and timestamp.");
    }

    try {
      int senderUserId =
          senderNode.booleanValue()
              ? conversation.getFirstUserId()
              : conversation.getSecondUserId();
      conversation.addMessage(
          senderUserId, contentNode.asText(), LocalDateTime.parse(sentTimeNode.asText()));
    } catch (DateTimeParseException exception) {
      throw new IOException("Saved message timestamp is invalid.", exception);
    }
  }
}
