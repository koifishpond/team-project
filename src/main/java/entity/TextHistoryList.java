package entity;

import java.util.ArrayList;
import java.util.List;

/** Represents TextHistoryList. */
public class TextHistoryList {
  public List<TextEntity> textHistory = new ArrayList<>();

  public void addNewTextToHistory(TextEntity textObject) {
    textHistory.add(textObject);
  }
}
