package use_case.discovery;

import java.util.Optional;
import java.util.UUID;

/**
 * Issues or reuses one session-bound offer under the same transaction as eligibility and revisions.
 */
@FunctionalInterface
public interface PreviewOfferDataAccessInterface {
  Optional<PreviewOffer> issueOrReuse(UUID sessionToken, SelectedCandidateData selection);
}
