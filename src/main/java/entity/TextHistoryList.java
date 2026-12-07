package entity;

import java.util.ArrayList;
import java.util.List;

/** Represents TextHistoryList. */
public class TextHistoryList {
  public List<TextEntity> textHistory = new ArrayList<>();

  /**
   * Adds new text to history.
   *
   * @param textObject the text object value
   */
  public void addNewTextToHistory(TextEntity textObject) {
    textHistory.add(textObject);
  }
}
