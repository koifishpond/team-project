package entity.matchmaking;

/** Straight-line distance in integer metres. */
public final class GeoDistance {
  private static final int EARTH_RADIUS_METRES = 6_371_000;

  /** Creates a new GeoDistance instance. */
  private GeoDistance() {}

  /** A validated geographic point independent of the coordinate provider. */
  public static final class Coordinates {
    private final double latitude;
    private final double longitude;

    /** Performs the Coordinates operation. */
    public Coordinates(double latitude, double longitude) {
      if (!Double.isFinite(latitude)
          || !Double.isFinite(longitude)
          || Math.abs(latitude) > 90
          || Math.abs(longitude) > 180) {
        throw new IllegalArgumentException("Coordinates");
      }
      this.latitude = latitude;
      this.longitude = longitude;
    }

    /**
     * Performs latitude.
     *
     * @return the requested value
     */
    public double latitude() {
      return latitude;
    }

    /**
     * Performs longitude.
     *
     * @return the requested value
     */
    public double longitude() {
      return longitude;
    }
  }

  /**
   * Performs between.
   *
   * @param second the second value
   * @return the requested value
   */
  public static int between(LocationArea first, LocationArea second) {
    return metres(
        first.getLatitude(), first.getLongitude(), second.getLatitude(), second.getLongitude());
  }

  /** Performs the between operation. */
  public static int between(Coordinates first, Coordinates second) {
    double firstLatitude = Math.toRadians(first.latitude());
    double secondLatitude = Math.toRadians(second.latitude());
    double latitudeTerm = Math.pow(Math.sin((secondLatitude - firstLatitude) / 2), 2);
    double longitudeTerm =
        Math.pow(Math.sin(Math.toRadians(second.longitude() - first.longitude()) / 2), 2);
    double haversine =
        latitudeTerm + Math.cos(firstLatitude) * Math.cos(secondLatitude) * longitudeTerm;
    return (int) Math.round(2 * EARTH_RADIUS_METRES * Math.asin(Math.sqrt(Math.min(1, haversine))));
  }

  /**
   * Performs metres.
   *
   * @param lon2 the lon2 value
   * @return the requested value
   */
  public static int metres(double lat1, double lon1, double lat2, double lon2) {
    return between(new Coordinates(lat1, lon1), new Coordinates(lat2, lon2));
  }
}
