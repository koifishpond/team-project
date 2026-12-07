package usecase.discovery;

/** An expected storage failure; programming errors are deliberately not swallowed. */
public final class DataAccessException extends RuntimeException {
  /**
   * Creates a new DataAccessException.
    *
   * @param message the message
   */
  public DataAccessException(String message) {
    super(message);
  }
}
