package data_access.discovery;

import entity.Preference;
import entity.matchmaking.ProfileFields;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PreferenceProfileMapperTest {

    @Test
    void mapsExistingUserPreferences() {
        Preference preference = new Preference(100000001);

        preference.firstName = "Alex";
        preference.lastName = "Smith";
        preference.dateOfBirth = LocalDate.of(2000, 5, 12);
        preference.gender = "Male";
        preference.attractedTo = Set.of("Female");
        preference.intent = "Long";
        preference.description = "I enjoy reading.";

        ProfileFields.Input input =
                PreferenceProfileMapper.map(preference);

        assertEquals("Alex Smith", input.displayName);
        assertEquals(preference.dateOfBirth, input.dateOfBirth);
        assertEquals("MAN", input.gender);
        assertEquals("SELECTED", input.audience);
        assertEquals(1, input.acceptedGenders.size());
        assertTrue(input.acceptedGenders.contains("WOMAN"));
        assertEquals("LONG_TERM", input.relationshipIntent);
        assertEquals(preference.description, input.bio);
    }

    @Test
    void incompletePreferencesDoNotInventInformation() {
        Preference preference = new Preference(100000001);

        ProfileFields.Input input =
                PreferenceProfileMapper.map(preference);

        assertEquals("", input.displayName);
        assertNull(input.dateOfBirth);
        assertNull(input.gender);
        assertEquals("UNSET", input.audience);
        assertNull(input.acceptedGenders);
        assertNull(input.relationshipIntent);
        assertNull(input.bio);
    }
}