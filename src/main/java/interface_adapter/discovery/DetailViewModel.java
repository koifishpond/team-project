package interfaceadapter.discovery;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import usecase.discovery.OpenProfileResult;

/** Formatted public fields and exactly the evidence represented by those fields. */
public final class DetailViewModel {
  private final UUID requestId;
  private final UUID previewToken;
  private final OpenProfileResult.Status status;
  private final String heading;
  private final List<String> lines;
  private final Set<String> renderedKeys;

  /**
   * Creates a new DetailViewModel.
    *
   * @param requestId the request id
   * @param previewToken the preview token
   * @param status the status
   * @param heading the heading
   * @param lines the lines
   * @param renderedKeys the rendered keys
   */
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

  /**
   * Returns the request id.
    *
   * @return the request id
   */
  public UUID getRequestId() {
    return requestId;
  }

  /**
   * Returns the preview token.
    *
   * @return the preview token
   */
  public UUID getPreviewToken() {
    return previewToken;
  }

  public OpenProfileResult.Status getStatus() {
    return status;
  }

  /**
   * Returns the heading.
    *
   * @return the heading
   */
  public String getHeading() {
    return heading;
  }

  /**
   * Returns the lines.
    *
   * @return the lines
   */
  public List<String> getLines() {
    return lines;
  }

  /**
   * Returns the rendered keys.
    *
   * @return the rendered keys
   */
  public Set<String> getRenderedKeys() {
    return renderedKeys;
  }
}
