package entity.matchmaking;

/** Defines the available DiscoveryStatus values. */
public enum DiscoveryStatus {
  DRAFT("Draft"),
  ACTIVE("Active"),
  PAUSED("Paused");
  private final String label;

  DiscoveryStatus(String label) {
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
