package entity.matchmaking;

/** Defines the available Gender values. */
public enum Gender {
  WOMAN("Woman"),
  MAN("Man"),
  NON_BINARY("Non-binary"),
  SELF_DESCRIBED("Self-described gender");
  private final String label;

  Gender(String label) {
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
