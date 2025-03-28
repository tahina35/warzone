package ca.concordia.fantm.warzone.application.exceptions;

/** Exception thrown when a requested map cannot be found. */
public class NoSuchMapException extends MapStorageException {

  /**
   * Constructs a new NoSuchMapException with the specified detail message.
   *
   * @param p_message the detail message.
   */
  public NoSuchMapException(String p_message) {
    super(p_message);
  }
}
