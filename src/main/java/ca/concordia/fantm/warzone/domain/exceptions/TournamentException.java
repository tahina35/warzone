package ca.concordia.fantm.warzone.domain.exceptions;

/** A generic exception type for tournament functionality in the domain layer */
public class TournamentException extends Exception {

  /**
   * Constructs a {@link TournamentException} with the specified detail message.
   *
   * @param p_message the detail message explaining the cause of the exception
   */
  public TournamentException(String p_message) {
    super(p_message);
  }
}
