package ca.concordia.fantm.warzone.domain.playerbehavior;

import ca.concordia.fantm.warzone.domain.Player;
import java.util.List;

/** Defines the behavior for a player when issuing orders. */
public interface PlayerBehavior {

  /**
   * Issues an order for the specified player.
   *
   * @param p_player the player issuing the order
   * @return a list of strings representing the outcomes or messages of the issued order
   */
  List<String> issueOrder(Player p_player);
}
