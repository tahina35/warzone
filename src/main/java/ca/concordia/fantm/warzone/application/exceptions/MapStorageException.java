package ca.concordia.fantm.warzone.application.exceptions;

/** Exception thrown when an error occurs while loading a map in the application. */
public class MapStorageException extends Exception {

  /**
   * Constructs a new {@code MapLoadingException} with the specified detail message.
   *
   * @param p_message The detail message explaining the reason for the exception.
   */
  public MapStorageException(String p_message) {
    super(p_message);
  }
}
