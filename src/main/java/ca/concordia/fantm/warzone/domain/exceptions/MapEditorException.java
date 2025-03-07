package ca.concordia.fantm.warzone.domain.exceptions;

/** Exception thrown when an error occurs while editing the game map. */
public class MapEditorException extends Exception {
  /**
   * Constructs a new MapEditorException with the specified detail message.
   *
   * @param p_message The error message.
   */
  public MapEditorException(String p_message) {
    super(p_message);
  }
}
