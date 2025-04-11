package ca.concordia.fantm.warzone.domain.order;

import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.ExecuteOrderService;
import java.io.Serializable;
import java.util.List;

/** Represents an order to negotiate with another player. */
public class DiplomacyOrder  extends AbstractOrder implements RequiresCard {

  /** The player issuing the diplomacy order. */
  private final Player d_player;

  /** The target player for negotiation. */
  private final Player d_targetPlayer;

  /** Service to execute the diplomacy order. */
  private final ExecuteOrderService d_executeOrderService;

  /**
   * Constructs a DiplomacyOrder with a new ExecuteOrderService.
   *
   * @param p_player the player issuing the order
   * @param p_targetPlayer the target player for negotiation
   */
  public DiplomacyOrder(Player p_player, Player p_targetPlayer) {
    this(p_player, p_targetPlayer, new ExecuteOrderService());
  }

  /**
   * Constructs a DiplomacyOrder with the specified ExecuteOrderService.
   *
   * @param p_player the player issuing the order
   * @param p_targetPlayer the target player for negotiation
   * @param p_executeOrderService service to execute the order
   * @throws IllegalArgumentException if p_player or p_executeOrderService is null
   */
  public DiplomacyOrder(
      Player p_player, Player p_targetPlayer, ExecuteOrderService p_executeOrderService) {
    super();

    if (p_player == null || p_executeOrderService == null) {
      throw new IllegalArgumentException("Player and target player cannot be null.");
    }
    this.d_player = p_player;
    this.d_targetPlayer = p_targetPlayer;
    this.d_executeOrderService = p_executeOrderService;
  }

  @Override
  public String getSummary() {
    return "Negotiate with player '" + d_targetPlayer.getName() + "'";
  }

  /**
   * Executes the diplomacy order.
   *
   * @return the outcomes of the order
   * @throws OrderException if the order cannot be executed
   */
  public List<String> execute() throws OrderException {
    return d_executeOrderService.executeDiplomacy(this.d_player, this.d_targetPlayer);
  }

  /**
   * Returns the card type required to execute this order.
   *
   * @return the required CardType
   */
  @Override
  public CardType getRequiredCardType() {
    return CardType.DIPLOMACY;
  }
}
