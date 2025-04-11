package ca.concordia.fantm.warzone.domain.order;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.ExecuteOrderService;
import java.io.Serializable;
import java.util.List;

/** Represents an order to block a territory. */
public class BlockadeOrder  extends AbstractOrder implements RequiresCard {

  /** The player issuing the blockade order. */
  private final Player d_player;

  /** The target country for blockade. */
  private final Country d_country;

  /** Service to execute the blockage order. */
  private final ExecuteOrderService d_executeOrderService;

  /**
   * Constructs a BlockadeOrder with a new ExecuteOrderService.
   *
   * @param p_player the player issuing the order
   * @param p_country the target country for blockade
   */
  public BlockadeOrder(Player p_player, Country p_country) {
    this(p_player, p_country, new ExecuteOrderService());
  }

  /**
   * Constructs a BlockadeOrder with the specified ExecuteOrderService.
   *
   * @param p_player the player issuing the order
   * @param p_country the target country for blockade
   * @param p_executeOrderService service to execute the order
   * @throws IllegalArgumentException if p_player or p_executeOrderService is null
   */
  public BlockadeOrder(
      Player p_player, Country p_country, ExecuteOrderService p_executeOrderService) {
    super();

    if (p_player == null || p_executeOrderService == null) {
      throw new IllegalArgumentException("Player and target country cannot be null.");
    }
    this.d_player = p_player;
    this.d_country = p_country;
    this.d_executeOrderService = p_executeOrderService;
  }

  @Override
  public CardType getRequiredCardType() {
    return CardType.BLOCKADE;
  }

  @Override
  public String getSummary() {
    return String.format("'%s' blocking '%s'", d_player.getName(), d_country.getName());
  }

  @Override
  public List<String> execute() throws OrderException {
    return d_executeOrderService.executeBlockade(this.d_player, this.d_country);
  }
}
