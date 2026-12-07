package entity.matchmaking;

/** Defines the available InterestTag values. */
public enum InterestTag {
  ART("Art"),
  BOARD_GAMES("Board games"),
  BOOKS("Books"),
  COOKING("Cooking"),
  FILM("Film"),
  FITNESS("Fitness"),
  GAMING("Gaming"),
  HIKING("Hiking"),
  MUSIC("Music"),
  SPORTS("Sports"),
  TRAVEL("Travel"),
  VOLUNTEERING("Volunteering");
  private final String label;

  InterestTag(String label) {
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
