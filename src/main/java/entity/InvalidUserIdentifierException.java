package entity;

/** Represents InvalidUserIdentifierException. */
public class InvalidUserIdentifierException extends RuntimeException {
  public InvalidUserIdentifierException() {
    super("Invalid or Occupied UserID");
  }
}
