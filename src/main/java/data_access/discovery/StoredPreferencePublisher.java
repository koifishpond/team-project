package data_access.discovery;

import java.util.Collection;
import java.util.UUID;

import entity.Preference;
import entity.matchmaking.ProfileId;

/** Publishes saved preferences to Explore at startup, because discovery profiles are kept in memory. */
public final class StoredPreferencePublisher {
    private StoredPreferencePublisher() {
    }

    /** Publishes each preference that still maps to a valid discovery profile. Returns how many were published. */
    public static int publishAll(InMemoryDiscoveryDataAccess discovery, Collection<Preference> preferences) {
        PreferenceDiscoveryBridge bridge = new PreferenceDiscoveryBridge(discovery);
        int published = 0;
        for (Preference preference : preferences) {
            UUID token = discovery.startSession(new ProfileId(preference.getUserId()));
            try {
                if (bridge.saveAndPublish(token, preference).getStatus()
                        == use_case.discovery.ProfileCommitResult.Status.SUCCESS) {
                    published++;
                }
            } finally {
                discovery.endSession(token);
            }
        }
        return published;
    }
}
