package data_access;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import entity.Preference;

final class PersistentPreferenceDataAccessTest {
    @TempDir
    Path temp;

    @Test
    void savedPreferenceReloadsWithAllFields() throws IOException {
        Path file = temp.resolve("preferences.json");
        PersistentPreferenceDataAccess before = new PersistentPreferenceDataAccess(file);
        Preference preference = new Preference(100000001);
        preference.firstName = "Alex";
        preference.gender = "Male";
        preference.attractedTo = Set.of("Female");
        preference.dateOfBirth = LocalDate.of(1998, 5, 4);
        preference.age = 28;
        preference.intent = "Long";
        preference.location = new float[] {-79.38f, 43.65f};
        preference.interests = new String[] {"Books"};
        before.savePreference(preference);

        PersistentPreferenceDataAccess after = new PersistentPreferenceDataAccess(file);
        after.load();

        Preference loaded = after.getPreference(100000001);
        assertEquals("Alex", loaded.firstName);
        assertNull(loaded.lastName);
        assertEquals(Set.of("Female"), loaded.attractedTo);
        assertEquals(LocalDate.of(1998, 5, 4), loaded.dateOfBirth);
        assertEquals("Long", loaded.intent);
        assertArrayEquals(new float[] {-79.38f, 43.65f}, loaded.location);
        assertArrayEquals(new String[] {"Books"}, loaded.interests);
        assertTrue(after.existsByUserId(100000001));
        assertFalse(after.existsByUserId(100000002));
    }
}
