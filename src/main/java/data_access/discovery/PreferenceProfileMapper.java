package data_access.discovery;

import entity.Preference;
import entity.matchmaking.ProfileFields;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class PreferenceProfileMapper {

    private PreferenceProfileMapper() {
    }

    /**
     * Converts existing user preferences into discovery profile fields.
     *
     * @param preference the user's existing preferences
     * @return the mapped discovery profile input
     */
    public static ProfileFields.Input map(final Preference preference) {
        Objects.requireNonNull(preference);

        ProfileFields.Input input = new ProfileFields.Input();

        String firstName = preference.firstName == null
                ? "" : preference.firstName.strip();

        String lastName = preference.lastName == null
                ? "" : preference.lastName.strip();

        input.displayName = (firstName + " " + lastName).strip();
        input.dateOfBirth = preference.dateOfBirth;
        input.bio = preference.description;
        input.gender = mapGender(preference.gender);
        input.locationArea = preference.locationArea;

        if (preference.interests != null) {
            input.interestTags = new ArrayList<>(
                    Arrays.asList(preference.interests));
        }

        if ("Long".equals(preference.intent)) {
            input.relationshipIntent = "LONG_TERM";
        } else if ("Short".equals(preference.intent)) {
            input.relationshipIntent = "SHORT_TERM";
        }

        List<String> acceptedGenders = new ArrayList<>();

        if (preference.attractedTo != null) {
            for (String gender : preference.attractedTo) {
                String mapped = mapGender(gender);

                if (mapped != null && !acceptedGenders.contains(mapped)) {
                    acceptedGenders.add(mapped);
                }
            }
        }

        if (!acceptedGenders.isEmpty()) {
            input.audience = "SELECTED";
            input.acceptedGenders = acceptedGenders;
        }

        return input;
    }

    private static String mapGender(final String gender) {
        if ("Male".equalsIgnoreCase(gender)) {
            return "MAN";
        }

        if ("Female".equalsIgnoreCase(gender)) {
            return "WOMAN";
        }

        return null;
    }
}
