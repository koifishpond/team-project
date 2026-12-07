package interfaceadapter.discovery;

import entity.matchmaking.InterestTag;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import usecase.discovery.OpenProfileOutputBoundary;
import usecase.discovery.OpenProfileOutputData;
import usecase.discovery.PublicProfileDetailData;

/** Represents DetailPresenter. */
public final class DetailPresenter implements OpenProfileOutputBoundary {
  private final Consumer<DetailViewModel> view;

  /**
   * Creates a new DetailPresenter.
    *
   * @param view the view
   */
  public DetailPresenter(Consumer<DetailViewModel> view) {
    this.view = view;
  }

  /**
   * Performs the present operation.
    *
   * @param result the result
   */
  @Override
  public void present(OpenProfileOutputData result) {
    if (result.getDetail().isEmpty()) {
      view.accept(
          new DetailViewModel(
              result.getRequestId(),
              result.getExposureId(),
              result.getStatus(),
              "",
              List.of(),
              Set.of()));
      return;
    }
    PublicProfileDetailData detail = result.getDetail().orElseThrow();
    List<String> lines = new ArrayList<>();
    detail.getAreaLabel().ifPresent(area -> lines.add("Area: " + area));
    detail
        .getDistanceMetres()
        .ifPresent(metres -> lines.add(DiscoveryPresenter.distanceLabel(metres)));
    if (!detail.getInterestTags().isEmpty()) {
      lines.add(
          "Interests: "
              + detail.getInterestTags().stream()
                  .map(InterestTag::getLabel)
                  .collect(Collectors.joining(", ")));
    }
    detail.getPublicGender().ifPresent(value -> lines.add("Gender: " + value.getLabel()));
    detail
        .getRelationshipIntent()
        .ifPresent(value -> lines.add("Relationship intent: " + value.getLabel()));
    detail.getSmoking().ifPresent(value -> lines.add("Smoking: " + value.getLabel()));
    detail.getDrinking().ifPresent(value -> lines.add("Drinking: " + value.getLabel()));
    detail.getBio().ifPresent(lines::add);
    view.accept(
        new DetailViewModel(
            result.getRequestId(),
            result.getExposureId(),
            result.getStatus(),
            detail.getDisplayName() + ", " + detail.getAgeYears(),
            lines,
            detail.getExposureKeys()));
  }
}
