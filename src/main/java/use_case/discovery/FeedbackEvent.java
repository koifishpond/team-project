package usecase.discovery;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Client interaction. Backend match confirmations use a separate authoritative channel. */
public final class FeedbackEvent {
  /** Defines the available Type values. */
  public enum Type {
    PREVIEW_SHOWN,
    OPEN,
    ACTIVE_VIEW,
    SWIPE,
    RECOMMEND_LESS,
    LIKE,
    DISLIKE,
    CLOSE
  }

  final UUID id;
  final UUID exposureId;
  final Type type;
  final long sequence;
  final long cumulativeMillis;
  final Set<String> shown;
  final String target;

  /**
   * Creates a new FeedbackEvent.
    *
   * @param id the id
   * @param exposure the exposure
   * @param sequence the sequence
   * @param type the type
   * @param millis the millis
   * @param shown the shown
   * @param target the target
   */
  private FeedbackEvent(
      UUID id,
      UUID exposure,
      long sequence,
      Type type,
      long millis,
      Set<String> shown,
      String target) {
    this.id = Objects.requireNonNull(id);
    exposureId = Objects.requireNonNull(exposure);
    this.type = Objects.requireNonNull(type);
    if (sequence < 1 || millis < 0) {
      throw new IllegalArgumentException("Invalid sequence or duration");
    }
    this.sequence = sequence;
    cumulativeMillis = millis;
    this.shown = Set.copyOf(shown);
    this.target = target;
  }

  /**
   * Performs the preview shown operation.
    *
   * @param id the id
   * @param exposure the exposure
   * @param sequence the sequence
   * @param shown the shown
   * @return the preview shown
   */
  public static FeedbackEvent previewShown(
      UUID id, UUID exposure, long sequence, Set<String> shown) {
    return new FeedbackEvent(id, exposure, sequence, Type.PREVIEW_SHOWN, 0, shown, null);
  }

  /**
   * Performs the profile opened operation.
    *
   * @param id the id
   * @param exposure the exposure
   * @param sequence the sequence
   * @param shown the shown
   * @return the profile opened
   */
  public static FeedbackEvent profileOpened(
      UUID id, UUID exposure, long sequence, Set<String> shown) {
    return new FeedbackEvent(id, exposure, sequence, Type.OPEN, 0, shown, null);
  }

  /**
   * Performs the reaction operation.
    *
   * @param id the id
   * @param exposure the exposure
   * @param sequence the sequence
   * @param type the type
   * @return the reaction
   */
  public static FeedbackEvent reaction(UUID id, UUID exposure, long sequence, Type type) {
    return reaction(id, exposure, sequence, type, 0);
  }

  /** Performs the reaction operation. */
  public static FeedbackEvent reaction(
      UUID id, UUID exposure, long sequence, Type type, long millis) {
    if (type == Type.ACTIVE_VIEW || type == Type.OPEN || type == Type.PREVIEW_SHOWN) {
      throw new IllegalArgumentException("Use the typed factory");
    }
    return new FeedbackEvent(id, exposure, sequence, type, millis, Set.of(), null);
  }

  /**
   * Performs the active view operation.
    *
   * @param id the id
   * @param exposure the exposure
   * @param sequence the sequence
   * @param cumulativeMillis the cumulative millis
   * @return the active view
   */
  public static FeedbackEvent activeView(
      UUID id, UUID exposure, long sequence, long cumulativeMillis) {
    return new FeedbackEvent(
        id, exposure, sequence, Type.ACTIVE_VIEW, cumulativeMillis, Set.of(), null);
  }

  /**
   * Performs the targeted dislike operation.
    *
   * @param id the id
   * @param exposure the exposure
   * @param sequence the sequence
   * @param feature the feature
   * @return the targeted dislike
   */
  public static FeedbackEvent targetedDislike(
      UUID id, UUID exposure, long sequence, String feature) {
    return targetedDislike(id, exposure, sequence, feature, 0);
  }

  /** Performs the targetedDislike operation. */
  public static FeedbackEvent targetedDislike(
      UUID id, UUID exposure, long sequence, String feature, long millis) {
    Objects.requireNonNull(feature);
    if (!(feature.startsWith("distance:")
            || feature.startsWith("smoking:")
            || feature.startsWith("drinking:"))
        || !DiscoveryFeatures.recognizes(feature)) {
      throw new IllegalArgumentException("Unsupported dislike target");
    }
    return new FeedbackEvent(id, exposure, sequence, Type.DISLIKE, millis, Set.of(), feature);
  }

  /**
   * Performs the id operation.
    *
   * @return the id
   */
  public UUID id() {
    return id;
  }

  /**
   * Performs the exposure id operation.
    *
   * @return the exposure id
   */
  public UUID exposureId() {
    return exposureId;
  }

  /**
   * Performs the type operation.
    *
   * @return the type
   */
  public Type type() {
    return type;
  }

  /** Performs the closesExposure operation. */
  public boolean closesExposure() {
    return type == Type.SWIPE
        || type == Type.RECOMMEND_LESS
        || type == Type.LIKE
        || type == Type.DISLIKE
        || type == Type.CLOSE;
  }

  /**
   * Performs the same delivery operation.
    *
   * @param other the other
   * @return the same delivery
   */
  boolean sameDelivery(FeedbackEvent other) {
    return exposureId.equals(other.exposureId)
        && type == other.type
        && sequence == other.sequence
        && cumulativeMillis == other.cumulativeMillis
        && shown.equals(other.shown)
        && Objects.equals(target, other.target);
  }
}
