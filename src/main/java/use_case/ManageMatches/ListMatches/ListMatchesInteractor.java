package usecase.managematches.listmatches;

import entity.Match;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Represents ListMatchesInteractor. */
public class ListMatchesInteractor implements ListMatchesInputBoundary {
  private final ListMatchesDataAccessInterface dataAccess;
  private final LastMessageTimeDataAccessInterface lastMessageTimes;
  private final ListMatchesOutputBoundary presenter;

  /**
   * Creates a new ListMatchesInteractor.
    *
   * @param dataAccess the data access
   * @param presenter the presenter
   */
  public ListMatchesInteractor(
      ListMatchesDataAccessInterface dataAccess, ListMatchesOutputBoundary presenter) {
    this(dataAccess, null, presenter);
  }

  /**
   * When lastMessageTimes is given, matches with messages are listed first, newest message first.
   */
  public ListMatchesInteractor(
      ListMatchesDataAccessInterface dataAccess,
      LastMessageTimeDataAccessInterface lastMessageTimes,
      ListMatchesOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.lastMessageTimes = lastMessageTimes;
    this.presenter = presenter;
  }

  /**
   * Performs the execute operation.
    *
   * @param inputData the input data
   */
  @Override
  public void execute(ListMatchesInputData inputData) {
    int userId = inputData.getUserId();
    if (dataAccess.getDisplayName(userId) == null) {
      presenter.prepareFailView("User not found.");
      return;
    }

    List<MatchSummary> summaries = new ArrayList<>();
    Map<Integer, Instant> lastMessages = new HashMap<>();
    for (Match match : dataAccess.getMatchesFor(userId)) {
      if (!match.isActive()) {
        continue;
      }
      int otherUserId = match.getOtherUserId(userId);
      if (dataAccess.hasBlocked(userId, otherUserId)
          || dataAccess.hasBlocked(otherUserId, userId)) {
        continue;
      }
      String name = dataAccess.getDisplayName(otherUserId);
      if (name == null) {
        continue;
      }
      summaries.add(new MatchSummary(otherUserId, name, match.getMatchedAt()));
      if (lastMessageTimes != null) {
        Instant lastMessage = lastMessageTimes.getLastMessageTime(userId, otherUserId);
        if (lastMessage != null) {
          lastMessages.put(otherUserId, lastMessage);
        }
      }
    }

    Comparator<MatchSummary> byLastMessage =
        Comparator.comparing(
            summary -> lastMessages.get(summary.getOtherUserId()),
            Comparator.nullsLast(Comparator.reverseOrder()));
    summaries.sort(
        byLastMessage.thenComparing(Comparator.comparing(MatchSummary::getMatchedAt).reversed()));
    presenter.prepareSuccessView(new ListMatchesOutputData(summaries));
  }
}
