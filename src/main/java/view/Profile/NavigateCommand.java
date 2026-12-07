package view.profile;

/** Runs a navigation action. */
public final class NavigateCommand implements ProfileCommand {
  private final Runnable navigation;
  /**
   * Handles navigate command behavior.
   *
   * @param navigation the navigation value
   */

  public NavigateCommand(Runnable navigation) {
    this.navigation = navigation;
  }
  /**
   * Verifies execute.
   */

  @Override
  public void execute() {
    navigation.run();
  }
}
