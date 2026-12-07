package data_access;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import entity.Preference;

/** Keeps every user's preferences in a JSON file so they survive restarts. */
public class PersistentPreferenceDataAccess implements PreferenceDataAccessInterface {
    private final Map<Integer, Preference> preferences = new LinkedHashMap<>();
    private final Path saveFile;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PersistentPreferenceDataAccess(Path saveFile) {
        this.saveFile = saveFile;
    }

    /** Reads the save file, if there is one. Call once at startup. */
    public void load() throws IOException {
        if (Files.notExists(saveFile) || Files.size(saveFile) == 0) {
            return;
        }
        JsonNode root = objectMapper.readTree(saveFile.toFile());
        if (root == null || !root.path("preferences").isArray()) {
            throw new IOException("Preference save file must contain a preferences array.");
        }
        for (JsonNode node : root.get("preferences")) {
            if (!node.path("userId").canConvertToInt()) {
                throw new IOException("Saved preference is missing its userId.");
            }
            Preference preference = new Preference(node.get("userId").intValue());
            preference.firstName = text(node, "firstName");
            preference.lastName = text(node, "lastName");
            preference.gender = text(node, "gender");
            preference.locationArea = text(node, "locationArea");
            preference.intent = node.hasNonNull("intent") ? node.get("intent").asText() : "NA";
            preference.description = text(node, "description");
            preference.age = node.path("age").asInt(-1);
            if (node.hasNonNull("dateOfBirth")) {
                preference.dateOfBirth = LocalDate.parse(node.get("dateOfBirth").asText());
            }
            if (node.path("attractedTo").isArray()) {
                preference.attractedTo = new LinkedHashSet<>();
                node.get("attractedTo").forEach(item -> preference.attractedTo.add(item.asText()));
            }
            if (node.path("location").isArray() && node.get("location").size() == 2) {
                preference.location = new float[] {
                    (float) node.get("location").get(0).asDouble(), (float) node.get("location").get(1).asDouble()};
            }
            if (node.path("interests").isArray()) {
                List<String> interests = new ArrayList<>();
                node.get("interests").forEach(item -> interests.add(item.asText()));
                preference.interests = interests.toArray(new String[0]);
            }
            preferences.put(preference.getUserId(), preference);
        }
    }

    /** Every saved preference, for republishing profiles at startup. */
    public List<Preference> all() {
        return new ArrayList<>(preferences.values());
    }

    @Override
    public Preference getPreference(int userId) {
        return preferences.get(userId);
    }

    @Override
    public void savePreference(Preference preference) {
        if (preference != null) {
            preferences.put(preference.getUserId(), preference);
            save();
        }
    }

    @Override
    public boolean existsByUserId(int userId) {
        return preferences.containsKey(userId);
    }

    @Override
    public void deletePreference(int userId) {
        if (preferences.remove(userId) != null) {
            save();
        }
    }

    private static String text(JsonNode node, String field) {
        return node.hasNonNull(field) ? node.get(field).asText() : null;
    }

    private void save() {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            ArrayNode array = root.putArray("preferences");
            for (Preference preference : preferences.values()) {
                ObjectNode node = array.addObject();
                node.put("userId", preference.getUserId());
                node.put("firstName", preference.firstName);
                node.put("lastName", preference.lastName);
                node.put("gender", preference.gender);
                node.put("locationArea", preference.locationArea);
                node.put("intent", preference.intent);
                node.put("description", preference.description);
                node.put("age", preference.age);
                node.put("dateOfBirth", preference.dateOfBirth == null ? null : preference.dateOfBirth.toString());
                ArrayNode attracted = node.putArray("attractedTo");
                if (preference.attractedTo != null) {
                    Set<String> values = preference.attractedTo;
                    values.forEach(attracted::add);
                }
                ArrayNode location = node.putArray("location");
                if (preference.location != null) {
                    for (float value : preference.location) {
                        location.add(value);
                    }
                }
                ArrayNode interests = node.putArray("interests");
                if (preference.interests != null) {
                    for (String interest : preference.interests) {
                        interests.add(interest);
                    }
                }
            }
            Path temp = saveFile.resolveSibling(saveFile.getFileName() + ".tmp");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(temp.toFile(), root);
            Files.move(temp, saveFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            System.err.println("Could not save preferences to " + saveFile + ": " + exception.getMessage());
        }
    }
}
