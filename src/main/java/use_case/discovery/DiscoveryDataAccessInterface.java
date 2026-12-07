package usecase.discovery;

/** Defines the DiscoveryDataAccessInterface contract. */
public interface DiscoveryDataAccessInterface {
  DiscoveryReadResult load(ResolvedViewer viewer, java.time.LocalDate effectiveDate);
}
