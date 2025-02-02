package ca.concordia.fantm.warzone.application.engine;

/** Represents the input mechanism for the game, providing commands entered by the player. */
public interface GameInput {

  /**
   * Retrieves the command entered by the player.
   *
   * @return the command as a string
   */
  String getCommand();
}
