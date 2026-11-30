package use_case.discovery;

import java.util.Objects;
import java.util.UUID;

/** An opaque session-bound token and the public selection it authorizes. */
public final class PreviewOffer {
  private final UUID token;
  private final SelectedCandidateData selection;

  public PreviewOffer(UUID token, SelectedCandidateData selection) {
    this.token = Objects.requireNonNull(token);
    this.selection = Objects.requireNonNull(selection);
  }

  public UUID getToken() {
    return token;
  }

  public SelectedCandidateData getSelection() {
    return selection;
  }
}
