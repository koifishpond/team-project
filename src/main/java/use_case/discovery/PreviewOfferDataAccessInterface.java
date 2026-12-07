package usecase.discovery;

import java.util.Optional;
import java.util.UUID;

/**
 * Issues or reuses one session-bound offer under the same transaction as eligibility and revisions.
 */
@FunctionalInterface
public interface PreviewOfferDataAccessInterface {
  /**
   * Performs the issue or reuse operation.
    *
   * @param sessionToken the session token
   * @param selection the selection
   * @return the issue or reuse
   */
  Optional<PreviewOffer> issueOrReuse(UUID sessionToken, SelectedCandidateData selection);
}
