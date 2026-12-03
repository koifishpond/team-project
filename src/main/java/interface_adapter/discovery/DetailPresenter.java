package interface_adapter.discovery;

import entity.matchmaking.InterestTag;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import use_case.discovery.OpenProfileOutputBoundary;
import use_case.discovery.OpenProfileOutputData;
import use_case.discovery.PublicProfileDetailData;

public final class DetailPresenter implements OpenProfileOutputBoundary {
  private final Consumer<DetailViewModel> view;

  public DetailPresenter(Consumer<DetailViewModel> view) {
    this.view = view;
  }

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
