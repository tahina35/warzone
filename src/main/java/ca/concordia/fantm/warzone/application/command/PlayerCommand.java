package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.domain.Player;

/**
 * Represents a command interface that is associated with a specific player.
 *
 * <p>Implementations of this interface provide a mechanism to set the player context for commands
 * that require player-specific information.
 */
public interface PlayerCommand {

  /**
   * Sets the player associated with this command.
   *
   * @param p_player the player to be associated with the command
   */
  void setPlayer(Player p_player);
}
