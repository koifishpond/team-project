package use_case.discovery;

import entity.matchmaking.GeoDistance.Coordinates;
import entity.matchmaking.LocationArea;
import java.util.Map;

/**
 * Supplies a snapshot of verified public city-centre coordinates. Missing cities use offline
 * centres.
 */
@FunctionalInterface
public interface GeocodingDataAccessInterface {
  Map<LocationArea, Coordinates> loadCoordinates();
}
