package usecase.discovery;

import entity.matchmaking.GeoDistance.Coordinates;
import entity.matchmaking.LocationArea;
import java.util.Map;

/**
 * Supplies a snapshot of verified public city-centre coordinates. Missing cities use offline
 * centres.
 */
@FunctionalInterface
public interface GeocodingDataAccessInterface {
  /**
   * Loads coordinates and presents the result.
    *
   * @return the load coordinates
   */
  Map<LocationArea, Coordinates> loadCoordinates();
}
