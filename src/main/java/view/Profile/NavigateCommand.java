package view.profile;

/** Runs a navigation action. */
public final class NavigateCommand implements ProfileCommand {
  private final Runnable navigation;

  public NavigateCommand(Runnable navigation) {
    this.navigation = navigation;
  }

  @Override
  public void execute() {
    navigation.run();
  }
}
