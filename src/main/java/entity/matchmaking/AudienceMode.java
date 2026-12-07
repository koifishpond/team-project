package entity.matchmaking;

/** Defines the available AudienceMode values. */
public enum AudienceMode {
  UNSET("Unset"),
  ANY("Any"),
  SELECTED("Selected");
  private final String label;

  AudienceMode(String label) {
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
