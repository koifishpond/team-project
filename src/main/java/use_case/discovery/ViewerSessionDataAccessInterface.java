package usecase.discovery;

/** Defines the ViewerSessionDataAccessInterface contract. */
public interface ViewerSessionDataAccessInterface {
  SessionReadResult resolve(java.util.UUID sessionToken);
}
