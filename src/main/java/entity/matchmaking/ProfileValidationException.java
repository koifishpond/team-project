package entity.matchmaking;

import java.util.Map;

/** Represents ProfileValidationException. */
public final class ProfileValidationException extends IllegalArgumentException {
  private final Map<String, FieldError> errors;

  /**
   * Creates a new ProfileValidationException instance.
   *
   * @param errors the errors value
   */
  public ProfileValidationException(Map<String, FieldError> errors) {
    super("Invalid profile fields: " + errors);
    this.errors = Map.copyOf(errors);
  }

  /**
   * Returns the errors.
   *
   * @return the requested value
   */
  public Map<String, FieldError> getErrors() {
    return errors;
  }
}
