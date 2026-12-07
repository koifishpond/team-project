package dataaccess.discovery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import entity.matchmaking.GeoDistance.Coordinates;
import entity.matchmaking.LocationArea;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import usecase.discovery.GeocodingDataAccessInterface;

/** Open-Meteo geocoding of the closed Ontario city catalog. */
public final class OpenMeteoGeocodingDataAccess implements GeocodingDataAccessInterface {
  private static final String SEARCH = "https://geocoding-api.open-meteo.com/v1/search";
  private static final Map<LocationArea, Integer> CITY_IDS =
      Map.of(
          LocationArea.TORONTO,
          6167865,
          LocationArea.MISSISSAUGA,
          6075357,
          LocationArea.BRAMPTON,
          5907364,
          LocationArea.MARKHAM,
          6066513,
          LocationArea.VAUGHAN,
          6173577);
  private static final Duration TIMEOUT = Duration.ofSeconds(2);
  private final Transport transport;
  private final ObjectMapper json = new ObjectMapper();
  private final Path cacheFile;
  private Map<LocationArea, Coordinates> snapshot;

  @FunctionalInterface
  interface Transport {
    String get(URI uri) throws IOException, InterruptedException;
  }

  /**
   * Creates a geocoding data access object using the supplied cache and transport mode.
   *
   * @param cacheFile the cache file value
   * @param offline the offline value
   */
  public OpenMeteoGeocodingDataAccess(Path cacheFile, boolean offline) {
    this(cacheFile, offline ? uri -> "" : httpTransport());
  }

  /**
   * Creates a geocoding data access object using the supplied transport.
   *
   * @param cacheFile the cache file value
   * @param transport the HTTP transport value
   */
  OpenMeteoGeocodingDataAccess(Path cacheFile, Transport transport) {
    this.cacheFile = cacheFile;
    this.transport = transport;
  }

  /**
   * Performs http transport.
   *
   * @return the requested value
   */
  private static Transport httpTransport() {
    HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    return uri -> {
      HttpRequest request = HttpRequest.newBuilder(uri).timeout(TIMEOUT).GET().build();
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
      return response.statusCode() == 200 ? response.body() : "";
    };
  }

  @Override
  public synchronized Map<LocationArea, Coordinates> loadCoordinates() {
    if (snapshot != null) {
      return snapshot;
    }
    Map<LocationArea, Coordinates> verified = readCache();
    boolean refreshed = false;
    for (LocationArea area : LocationArea.values()) {
      try {
        Optional<Coordinates> result = lookup(area);
        if (result.isPresent()) {
          Coordinates point = result.orElseThrow();
          verified.put(area, point);
          refreshed = true;
          System.out.printf(
              "Open-Meteo verified %s (%d) at %.5f, %.5f%n",
              area.getLabel(), CITY_IDS.get(area), point.latitude(), point.longitude());
        }
      } catch (IOException exception) {
        // Keep last verified coordinates; unspecified cities use bundled centres.
      } catch (InterruptedException exception) {
        Thread.currentThread().interrupt();
        break;
      }
    }
    if (refreshed) {
      writeCache(verified);
    }
    snapshot = Map.copyOf(verified);
    return snapshot;
  }

  /**
   * Performs lookup.
   *
   * @param area the area value
   * @return the requested value
   * @throws IOException if the operation cannot be completed
   * @throws InterruptedException if the operation cannot be completed
   */
  private Optional<Coordinates> lookup(LocationArea area) throws IOException, InterruptedException {
    String name = URLEncoder.encode(area.getLabel() + ", Ontario", StandardCharsets.UTF_8);
    URI uri = URI.create(SEARCH + "?name=" + name + "&countryCode=CA&language=en&count=10");
    JsonNode body = json.readTree(transport.get(uri));
    if (body == null) {
      return Optional.empty();
    }
    JsonNode results = body.path("results");
    for (JsonNode result : results) {
      JsonNode id = result.path("id");
      JsonNode latitude = result.path("latitude");
      JsonNode longitude = result.path("longitude");
      if (id.isIntegralNumber()
          && id.canConvertToInt()
          && id.intValue() == CITY_IDS.get(area)
          && "CA".equals(result.path("country_code").asText())
          && "Ontario".equals(result.path("admin1").asText())
          && latitude.isNumber()
          && longitude.isNumber()) {
        try {
          return Optional.of(new Coordinates(latitude.doubleValue(), longitude.doubleValue()));
        } catch (IllegalArgumentException exception) {
          return Optional.empty();
        }
      }
    }
    return Optional.empty();
  }

  /**
   * Performs read cache.
   *
   * @return the requested value
   */
  private Map<LocationArea, Coordinates> readCache() {
    Properties properties = new Properties();
    Map<LocationArea, Coordinates> result = new EnumMap<>(LocationArea.class);
    try (InputStream stream = Files.newInputStream(cacheFile)) {
      properties.load(stream);
    } catch (IOException | IllegalArgumentException exception) {
      return result;
    }
    for (LocationArea area : LocationArea.values()) {
      String[] fields = properties.getProperty(area.name(), "").split(",");
      if (fields.length == 3 && fields[0].equals(CITY_IDS.get(area).toString())) {
        try {
          result.put(
              area, new Coordinates(Double.parseDouble(fields[1]), Double.parseDouble(fields[2])));
        } catch (IllegalArgumentException exception) {
          // Ignore a malformed cache entry for this area.
        }
      }
    }
    return result;
  }

  /**
   * Performs write cache.
   *
   * @param verified the verified value
   */
  private void writeCache(Map<LocationArea, Coordinates> verified) {
    Properties properties = new Properties();
    verified.forEach(
        (area, point) ->
            properties.setProperty(
                area.name(),
                CITY_IDS.get(area) + "," + point.latitude() + "," + point.longitude()));
    try {
      Files.createDirectories(cacheFile.toAbsolutePath().getParent());
      try (OutputStream stream = Files.newOutputStream(cacheFile)) {
        properties.store(stream, "Verified Open-Meteo city centres (GeoNames)");
      }
    } catch (IOException exception) {
      // This run can still use the live coordinates.
    }
  }
}
