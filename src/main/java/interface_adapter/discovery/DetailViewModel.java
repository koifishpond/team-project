package interface_adapter.discovery;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import use_case.discovery.OpenProfileResult;

/** Formatted public fields and exactly the evidence represented by those fields. */
public final class DetailViewModel {
  private final UUID requestId;
  private final UUID previewToken;
  private final OpenProfileResult.Status status;
  private final String heading;
  private final List<String> lines;
  private final Set<String> renderedKeys;

  DetailViewModel(
      UUID requestId,
      UUID previewToken,
      OpenProfileResult.Status status,
      String heading,
      List<String> lines,
      Set<String> renderedKeys) {
    this.requestId = requestId;
    this.previewToken = previewToken;
    this.status = status;
    this.heading = heading;
    this.lines = List.copyOf(lines);
    this.renderedKeys = Set.copyOf(renderedKeys);
  }

  public UUID getRequestId() {
    return requestId;
  }

  public UUID getPreviewToken() {
    return previewToken;
  }

  public OpenProfileResult.Status getStatus() {
    return status;
  }

  public String getHeading() {
    return heading;
  }

  public List<String> getLines() {
    return lines;
  }

  public Set<String> getRenderedKeys() {
    return renderedKeys;
  }
}
