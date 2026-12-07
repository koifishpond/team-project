package dataaccess.discovery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.matchmaking.GeoDistance.Coordinates;
import entity.matchmaking.LocationArea;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class OpenMeteoGeocodingDataAccessTest {
  /**
   * Verifies accepts only verified public ontario cities and caches successful coordinates.
   */
  @TempDir Path directory;

  @Test
  void acceptsOnlyVerifiedPublicOntarioCitiesAndCachesSuccessfulCoordinates() {
    Path cache = directory.resolve("geocoding.properties");
    List<URI> requests = new ArrayList<>();
    OpenMeteoGeocodingDataAccess provider =
        new OpenMeteoGeocodingDataAccess(
            cache,
            uri -> {
              requests.add(uri);
              switch (uri.getQuery().split("[+,]", 3)[0]) {
                case "name=Toronto":
                  return response(6167865, "CA", "Ontario", "43.70", "-79.42");
                case "name=Mississauga":
                  return response(6075357, "CA", "Quebec", "43.57", "-79.65");
                case "name=Brampton":
                  return response(5907364, "US", "Ontario", "43.67", "-79.74");
                case "name=Markham":
                  return response(6066513, "CA", "Ontario", "91", "-79.27");
                default:
                  return response(1, "CA", "Ontario", "43.80", "-79.49")
                      .replace(
                          "]}", "," + result(6173577, "CA", "Ontario", "43.83", "-79.50") + "]}");
              }
            });
    Map<LocationArea, Coordinates> points = provider.loadCoordinates();
    assertEquals(2, points.size());
    assertEquals(43.70, points.get(LocationArea.TORONTO).latitude());
    assertEquals(-79.50, points.get(LocationArea.VAUGHAN).longitude());
    assertFalse(points.containsKey(LocationArea.MARKHAM));
    assertEquals(LocationArea.values().length, requests.size());
    for (LocationArea area : LocationArea.values()) {
      assertTrue(
          requests.stream()
              .anyMatch(
                  uri ->
                      uri.getHost().equals("geocoding-api.open-meteo.com")
                          && uri.getPath().equals("/v1/search")
                          && uri.getQuery()
                              .equals(
                                  "name="
                                      + area.getLabel()
                                      + ",+Ontario&countryCode=CA&language=en&count=10")));
    }
    assertSame(points, provider.loadCoordinates());
    assertEquals(5, requests.size());
    OpenMeteoGeocodingDataAccess outage =
        new OpenMeteoGeocodingDataAccess(
            cache,
            uri -> {
              throw new IOException("Synthetic outage");
            });
    assertEquals(43.70, outage.loadCoordinates().get(LocationArea.TORONTO).latitude());
    assertEquals(2, outage.loadCoordinates().size());
  }
  /**
   * Verifies malformed response and offline with no cache leave city unknown to adapter.
   */

  @Test
  void malformedResponseAndOfflineWithNoCacheLeaveCityUnknownToAdapter() {
    Path cache = directory.resolve("first-run.properties");
    assertTrue(
        new OpenMeteoGeocodingDataAccess(cache, uri -> "{bad json").loadCoordinates().isEmpty());
    assertTrue(new OpenMeteoGeocodingDataAccess(cache, true).loadCoordinates().isEmpty());
  }
  /**
   * Handles response behavior.
   *
   * @param id the id value
   * @param country the country value
   * @param province the province value
   * @param lat the lat value
   * @param lon the lon value
   *
   * @return the response result
   */

  private static String response(int id, String country, String province, String lat, String lon) {
    return "{\"results\":[" + result(id, country, province, lat, lon) + "]}";
  }
  /**
   * Handles result behavior.
   *
   * @param id the id value
   * @param country the country value
   * @param province the province value
   * @param lat the lat value
   * @param lon the lon value
   *
   * @return the result result
   */

  private static String result(int id, String country, String province, String lat, String lon) {
    return String.format(
        "{\"id\":%d,\"country_code\":\"%s\",\"admin1\":\"%s\","
            + "\"latitude\":%s,\"longitude\":%s}",
        id, country, province, lat, lon);
  }
}
