package ca.concordia.fantm.warzone.domain.exceptions;

/** Exception thrown when an error occurs while serializing a map . */
public class MapSerializationException extends Exception {

  /**
   * Constructs a new {@code MapSerializationException} with the specified detail message.
   *
   * @param p_message The detail message explaining the reason for the exception.
   */
  public MapSerializationException(String p_message) {
    super(p_message);
  }
}
