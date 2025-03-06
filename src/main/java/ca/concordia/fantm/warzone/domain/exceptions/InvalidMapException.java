package ca.concordia.fantm.warzone.domain.exceptions;

/** Exception thrown when the game map is found to be invalid during validation. */
public class InvalidMapException extends Exception {

  /**
   * Constructs a new InvalidMapException with the specified detail message.
   *
   * @param p_message The error message describing the validation failure.
   */
  public InvalidMapException(String p_message) {
    super(p_message);
  }
}
