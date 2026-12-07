package entity.matchmaking;

import java.util.Objects;

/** Represents AgePreference. */
public final class AgePreference {
  private final int minYears;
  private final int maxYears;
  private final PreferenceMode mode;

  /** Creates a new AgePreference. */
  public AgePreference(int minYears, int maxYears, PreferenceMode mode) {
    if (minYears < 18 || maxYears > 120 || minYears > maxYears) {
      throw new IllegalArgumentException("Age range");
    }
    this.minYears = minYears;
    this.maxYears = maxYears;
    this.mode = Objects.requireNonNull(mode);
  }

  /**
   * Returns the min years.
   *
   * @return the requested value
   */
  public int getMinYears() {
    return minYears;
  }

  /**
   * Returns the max years.
   *
   * @return the requested value
   */
  public int getMaxYears() {
    return maxYears;
  }

  /**
   * Returns the mode.
   *
   * @return the requested value
   */
  public PreferenceMode getMode() {
    return mode;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AgePreference)) {
      return false;
    }
    AgePreference a = (AgePreference) o;
    return minYears == a.minYears && maxYears == a.maxYears && mode == a.mode;
  }

  @Override
  public int hashCode() {
    return Objects.hash(minYears, maxYears, mode);
  }
}
