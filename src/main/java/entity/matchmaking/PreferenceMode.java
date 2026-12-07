package entity.matchmaking;

/** Defines the available PreferenceMode values. */
public enum PreferenceMode {
  SOFT("Soft"),
  HARD("Hard");
  private final String label;

  PreferenceMode(String label) {
    this.label = label;
  }

  /**
   * Returns the label.
   *
   * @return the requested value
   */
  public String getLabel() {
    return label;
  }
}
