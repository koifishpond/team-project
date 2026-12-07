package usecase.profile.createprofile;

/** Defines the ProfileInputBoundary contract. */
public interface ProfileInputBoundary {
  /**
   * Performs the execute operation.
    *
   * @param profileInputData the profile input data
   */
  void execute(ProfileInputData profileInputData);
}
