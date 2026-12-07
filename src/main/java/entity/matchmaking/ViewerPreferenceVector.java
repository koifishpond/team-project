package entity.matchmaking;

/** Signed affinities in a versioned feature space, separate from editable partner settings. */
public final class ViewerPreferenceVector {
  private final int version;
  private final double[] affinities;

  /** Creates a new ViewerPreferenceVector. */
  public ViewerPreferenceVector(int version, double[] affinities) {
    this.version = version;
    this.affinities = affinities.clone();
    if (version < 1 || affinities.length == 0) {
      throw new IllegalArgumentException("Invalid preference vector shape");
    }
    for (double affinity : this.affinities) {
      if (!Double.isFinite(affinity) || Math.abs(affinity) > 1) {
        throw new IllegalArgumentException("Invalid preference coordinate");
      }
    }
  }

  /**
   * Performs version.
   *
   * @return the requested value
   */
  public int version() {
    return version;
  }

  /**
   * Performs dimension.
   *
   * @return the requested value
   */
  public int dimension() {
    return affinities.length;
  }

  /**
   * Performs affinity at.
   *
   * @param index the index value
   * @return the requested value
   */
  public double affinityAt(int index) {
    return affinities[index];
  }
}
