package interfaceadapter.discovery;

import entity.matchmaking.ProfileId;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import usecase.discovery.NextPreviewOutputData;

/** Formatted public values only; safe for a future View to render. */
public final class DiscoveryViewModel {
  private final UUID requestId;
  private final NextPreviewOutputData.Status status;
  private final Optional<Card> card;
  private final String message;

  /** Creates a new DiscoveryViewModel. */
  public DiscoveryViewModel(
      UUID requestId, NextPreviewOutputData.Status status, Optional<Card> card, String message) {
    this.requestId = Objects.requireNonNull(requestId);
    this.status = Objects.requireNonNull(status);
    boolean hasCard =
        status == NextPreviewOutputData.Status.SELECTED
            || status == NextPreviewOutputData.Status.READY;
    if (hasCard != card.isPresent()) {
      throw new IllegalArgumentException("Card payload");
    }
    this.card = card;
    this.message = Objects.requireNonNull(message);
  }

  /**
   * Returns the request id.
    *
   * @return the request id
   */
  public UUID getRequestId() {
    return requestId;
  }

  public NextPreviewOutputData.Status getStatus() {
    return status;
  }

  /**
   * Returns the card.
    *
   * @return the card
   */
  public Optional<Card> getCard() {
    return card;
  }

  /**
   * Returns the message.
    *
   * @return the message
   */
  public String getMessage() {
    return message;
  }

  /** Represents Card. */
  public static final class Card {
    private final ProfileId profileId;
    private final long profileRevision;
    private final String displayName;
    private final int ageYears;
    private final Optional<UUID> primaryPhotoId;
    private final Optional<String> distanceLabel;
    private final Optional<String> bioExcerpt;
    private final List<String> interestLabels;
    private final Optional<UUID> previewToken;
    private final Set<String> renderedKeys;

    /** Performs the Card operation. */
    public Card(
        ProfileId id,
        long revision,
        String name,
        int age,
        Optional<UUID> photo,
        Optional<String> distance,
        Optional<String> bio,
        List<String> interests,
        Optional<UUID> previewToken,
        Set<String> renderedKeys) {
      profileId = Objects.requireNonNull(id);
      profileRevision = revision;
      displayName = Objects.requireNonNull(name);
      ageYears = age;
      primaryPhotoId = Objects.requireNonNull(photo);
      distanceLabel = Objects.requireNonNull(distance);
      bioExcerpt = Objects.requireNonNull(bio);
      interestLabels = List.copyOf(interests);
      this.previewToken = previewToken;
      this.renderedKeys = Set.copyOf(renderedKeys);
    }

    /**
     * Returns the profile id.
      *
     * @return the profile id
     */
    public ProfileId getProfileId() {
      return profileId;
    }

    /**
     * Returns the profile revision.
      *
     * @return the profile revision
     */
    public long getProfileRevision() {
      return profileRevision;
    }

    /**
     * Returns the display name.
      *
     * @return the display name
     */
    public String getDisplayName() {
      return displayName;
    }

    /**
     * Returns the age years.
      *
     * @return the age years
     */
    public int getAgeYears() {
      return ageYears;
    }

    /**
     * Returns the primary photo id.
      *
     * @return the primary photo id
     */
    public Optional<UUID> getPrimaryPhotoId() {
      return primaryPhotoId;
    }

    /**
     * Returns the distance label.
      *
     * @return the distance label
     */
    public Optional<String> getDistanceLabel() {
      return distanceLabel;
    }

    /**
     * Returns the bio excerpt.
      *
     * @return the bio excerpt
     */
    public Optional<String> getBioExcerpt() {
      return bioExcerpt;
    }

    /**
     * Returns the preview token.
      *
     * @return the preview token
     */
    public Optional<UUID> getPreviewToken() {
      return previewToken;
    }

    /**
     * Returns the rendered keys.
      *
     * @return the rendered keys
     */
    public Set<String> getRenderedKeys() {
      return renderedKeys;
    }

    /**
     * Returns the interest labels.
      *
     * @return the interest labels
     */
    public List<String> getInterestLabels() {
      return interestLabels;
    }
  }
}
