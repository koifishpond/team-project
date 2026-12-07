package usecase.discovery;

import static usecase.discovery.NextPreviewOutputData.Status.EMPTY;
import static usecase.discovery.NextPreviewOutputData.Status.RETRYABLE_FAILURE;
import static usecase.discovery.NextPreviewOutputData.Status.SELECTED;
import static usecase.discovery.NextPreviewOutputData.Status.SESSION_EXPIRED;
import static usecase.discovery.NextPreviewOutputData.Status.VIEWER_UNAVAILABLE;

import entity.matchmaking.CandidateAttributeVector;
import entity.matchmaking.MatchingProfile;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/** Represents NextPreviewInteractor. */
public final class NextPreviewInteractor implements NextPreviewInputBoundary {
  private final ViewerSessionDataAccessInterface sessions;
  private final DiscoveryDataAccessInterface discovery;
  private final NextPreviewOutputBoundary output;
  private final EligibilityPolicy eligibility;
  private final ViewerScorer scorer;
  private final Clock clock;
  private final Optional<PreviewOfferDataAccessInterface> offers;

  /**
   * Creates a new NextPreviewInteractor.
    *
   * @param sessions the sessions
   * @param discovery the discovery
   * @param output the output
   * @param eligibility the eligibility
   * @param scorer the scorer
   * @param clock the clock
   */
  public NextPreviewInteractor(
      ViewerSessionDataAccessInterface sessions,
      DiscoveryDataAccessInterface discovery,
      NextPreviewOutputBoundary output,
      EligibilityPolicy eligibility,
      ViewerScorer scorer,
      Clock clock) {
    this(sessions, discovery, output, eligibility, scorer, clock, Optional.empty());
  }

  /**
   * Creates a new NextPreviewInteractor.
    *
   * @param sessions the sessions
   * @param discovery the discovery
   * @param output the output
   * @param eligibility the eligibility
   * @param scorer the scorer
   * @param clock the clock
   * @param offers the offers
   */
  public NextPreviewInteractor(
      ViewerSessionDataAccessInterface sessions,
      DiscoveryDataAccessInterface discovery,
      NextPreviewOutputBoundary output,
      EligibilityPolicy eligibility,
      ViewerScorer scorer,
      Clock clock,
      PreviewOfferDataAccessInterface offers) {
    this(sessions, discovery, output, eligibility, scorer, clock, Optional.of(offers));
  }

  /**
   * Creates a new NextPreviewInteractor.
    *
   * @param sessions the sessions
   * @param discovery the discovery
   * @param output the output
   * @param eligibility the eligibility
   * @param scorer the scorer
   * @param clock the clock
   * @param offers the offers
   */
  private NextPreviewInteractor(
      ViewerSessionDataAccessInterface sessions,
      DiscoveryDataAccessInterface discovery,
      NextPreviewOutputBoundary output,
      EligibilityPolicy eligibility,
      ViewerScorer scorer,
      Clock clock,
      Optional<PreviewOfferDataAccessInterface> offers) {
    this.sessions = Objects.requireNonNull(sessions);
    this.discovery = Objects.requireNonNull(discovery);
    this.output = Objects.requireNonNull(output);
    this.eligibility = Objects.requireNonNull(eligibility);
    this.scorer = Objects.requireNonNull(scorer);
    this.clock = Objects.requireNonNull(clock).withZone(ZoneId.of("America/Toronto"));
    this.offers = offers;
  }

  /**
   * Performs the execute operation.
    *
   * @param input the input
   */
  @Override
  public void execute(NextPreviewInputData input) {
    Objects.requireNonNull(input);
    LocalDate effectiveDate = LocalDate.now(clock);
    NextPreviewOutputData result;
    try {
      result = select(input, effectiveDate);
    } catch (DataAccessException e) {
      result = outcome(input, RETRYABLE_FAILURE);
    }
    // Deliberately outside the catch: a Presenter failure must never trigger a second presentation.
    output.present(result);
  }

  /**
   * Performs the select operation.
    *
   * @param input the input
   * @param date the date
   * @return the select
   */
  private NextPreviewOutputData select(NextPreviewInputData input, LocalDate date) {
    SessionReadResult session = sessions.resolve(input.getSessionToken());
    if (session.getStatus() == SessionReadResult.Status.SESSION_EXPIRED) {
      return outcome(input, SESSION_EXPIRED);
    }
    if (session.getStatus() == SessionReadResult.Status.UNAVAILABLE) {
      return outcome(input, RETRYABLE_FAILURE);
    }
    ResolvedViewer resolved = session.getViewer().orElseThrow();
    DiscoveryReadResult read = discovery.load(resolved, date);
    if (read.getStatus() == DiscoveryReadResult.Status.VIEWER_UNAVAILABLE) {
      return outcome(input, VIEWER_UNAVAILABLE);
    }
    if (read.getStatus() == DiscoveryReadResult.Status.UNAVAILABLE) {
      return outcome(input, RETRYABLE_FAILURE);
    }
    DiscoverySnapshot snapshot = read.getSnapshot().orElseThrow();
    if (!date.equals(snapshot.getEffectiveDate())
        || !resolved.getViewerId().equals(snapshot.getViewer().getProfileId())) {
      return outcome(input, RETRYABLE_FAILURE);
    }
    MatchingProfile viewer = snapshot.getViewer();
    if (!eligibility.available(viewer)) {
      return outcome(input, VIEWER_UNAVAILABLE);
    }
    List<RankedCandidate> eligible = new ArrayList<>();
    for (CandidateSnapshot candidate : snapshot.getCandidates()) {
      MatchingProfile profile = candidate.getProfile();
      OptionalInt distance = eligibility.distance(viewer, profile);
      if (!eligibility.eligible(viewer, profile, candidate.getPairState(), distance)) {
        continue;
      }
      CandidateAttributeVector attributes = DiscoveryFeatures.candidate(profile, distance);
      double score = scorer.score(snapshot.getViewerPreferences(), attributes);
      eligible.add(new RankedCandidate(candidate, score, distance));
    }
    if (eligible.isEmpty()) {
      return outcome(input, EMPTY);
    }
    eligible.sort(
        Comparator.comparingDouble((RankedCandidate item) -> item.score)
            .reversed()
            .thenComparing(item -> item.candidate.getProfile().getProfileId()));
    RankedCandidate picked = eligible.get(0);
    SelectedCandidateData selected =
        new SelectedCandidateData(
            picked.candidate.getPublicProfile(), snapshot.getFeedRevision(), date, picked.distance);
    if (offers.isEmpty()) {
      return new NextPreviewOutputData(input.getRequestId(), SELECTED, Optional.of(selected));
    }
    return offers
        .orElseThrow()
        .issueOrReuse(input.getSessionToken(), selected)
        .map(offer -> NextPreviewOutputData.ready(input.getRequestId(), offer))
        .orElseGet(() -> outcome(input, RETRYABLE_FAILURE));
  }

  private static final class RankedCandidate {
    private final CandidateSnapshot candidate;
    private final double score;
    private final OptionalInt distance;

    /**
     * Performs the ranked candidate operation.
      *
     * @param candidate the candidate
     * @param score the score
     * @param distance the distance
     * @return the ranked candidate
     */
    private RankedCandidate(CandidateSnapshot candidate, double score, OptionalInt distance) {
      this.candidate = candidate;
      this.score = score;
      this.distance = distance;
    }
  }

  /**
   * Performs the outcome operation.
    *
   * @param input the input
   * @param status the status
   * @return the outcome
   */
  private NextPreviewOutputData outcome(
      NextPreviewInputData input, NextPreviewOutputData.Status status) {
    return new NextPreviewOutputData(input.getRequestId(), status, Optional.empty());
  }
}
