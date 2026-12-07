package usecase.discovery;

import java.util.Objects;
import java.util.UUID;

/** An opaque session-bound token and the public selection it authorizes. */
public final class PreviewOffer {
  private final UUID token;
  private final SelectedCandidateData selection;

  /**
   * Creates a new PreviewOffer.
    *
   * @param token the token
   * @param selection the selection
   */
  public PreviewOffer(UUID token, SelectedCandidateData selection) {
    this.token = Objects.requireNonNull(token);
    this.selection = Objects.requireNonNull(selection);
  }

  /**
   * Returns the token.
    *
   * @return the token
   */
  public UUID getToken() {
    return token;
  }

  /**
   * Returns the selection.
    *
   * @return the selection
   */
  public SelectedCandidateData getSelection() {
    return selection;
  }
}
