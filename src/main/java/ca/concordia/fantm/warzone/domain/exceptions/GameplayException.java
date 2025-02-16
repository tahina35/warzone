package ca.concordia.fantm.warzone.domain.exceptions;

public class GameplayException extends Exception {

  /**
   * Constructs a GameplayException with the specified detail message.
   *
   * @param p_message the detail message explaining the cause of the exception
   */
  public GameplayException(String p_message) {
    super(p_message);
  }
}
