package ca.concordia.fantm.warzone.application.command;

/** Exception thrown when an invalid command is encountered. */
public class InvalidCommandException extends Exception {

  /**
   * Constructs an InvalidCommandException with the specified detail message.
   *
   * @param p_message the detail message explaining the cause of the exception
   */
  public InvalidCommandException(String p_message) {
    super(p_message);
  }
}
