package usecase.discovery;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Represents NextPreviewOutputData. */
public final class NextPreviewOutputData {
  /** Defines the available Status values. */
  public enum Status {
    SELECTED,
    READY,
    EMPTY,
    SESSION_EXPIRED,
    VIEWER_UNAVAILABLE,
    RETRYABLE_FAILURE
  }

  private final UUID requestId;
  private final Status status;
  private final SelectedCandidateData selectedCandidate;
  private final UUID previewToken;

  public NextPreviewOutputData(
      UUID requestId, Status status, Optional<SelectedCandidateData> selected) {
    this(requestId, status, selected.orElse(null), null);
  }

  public static NextPreviewOutputData ready(UUID requestId, PreviewOffer offer) {
    return new NextPreviewOutputData(
        requestId, Status.READY, offer.getSelection(), offer.getToken());
  }

  private NextPreviewOutputData(
      UUID requestId, Status status, SelectedCandidateData selected, UUID token) {
    this.requestId = Objects.requireNonNull(requestId);
    this.status = Objects.requireNonNull(status);
    boolean hasSelection = status == Status.SELECTED || status == Status.READY;
    if (hasSelection != (selected != null) || (status == Status.READY) != (token != null)) {
      throw new IllegalArgumentException("Result payload");
    }
    selectedCandidate = selected;
    previewToken = token;
  }

  public UUID getRequestId() {
    return requestId;
  }

  public Status getStatus() {
    return status;
  }

  public Optional<SelectedCandidateData> getSelectedCandidate() {
    return Optional.ofNullable(selectedCandidate);
  }

  public Optional<UUID> getPreviewToken() {
    return Optional.ofNullable(previewToken);
  }
}
