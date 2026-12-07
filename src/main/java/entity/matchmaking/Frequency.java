package entity.matchmaking;

/** Defines the available Frequency values. */
public enum Frequency {
  NEVER("Never"),
  SOMETIMES("Sometimes"),
  REGULARLY("Regularly");
  private final String label;

  Frequency(String label) {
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
