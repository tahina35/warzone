package ca.concordia.fantm.warzone.domain.order;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.ExecuteOrderService;
import java.io.Serializable;
import java.util.List;

/** Represents a order to bomb another country */
public class BombOrder  extends AbstractOrder implements RequiresCard {

  /** player issuing the order */
  private final Player d_player;

  /** target country for bombing */
  private final Country d_targetCountry;

  /** service to execute the order */
  private final ExecuteOrderService d_executeOrderService;

  /**
   * Constructs a BombOrder with a new ExecuteOrderService
   *
   * @param p_player player issuing the order
   * @param p_targetCountry target country for bombing
   */
  public BombOrder(Player p_player, Country p_targetCountry) {
    this(p_player, p_targetCountry, new ExecuteOrderService());
  }

  /**
   * Construct a BombOrder with the specified ExecuteOrderService.
   *
   * @param p_player player issuing the order
   * @param p_targetCountry target country for bombing
   * @param p_executeOrderService service to execute the order
   */
  public BombOrder(
      Player p_player, Country p_targetCountry, ExecuteOrderService p_executeOrderService) {
    super();

    if (p_player == null || p_targetCountry == null) {
      throw new IllegalArgumentException("Player or target country cannot be null");
    }
    this.d_player = p_player;
    this.d_targetCountry = p_targetCountry;
    this.d_executeOrderService = p_executeOrderService;
  }

  /**
   * Summary of the order
   *
   * @return String summary of the order
   */
  @Override
  public String getSummary() {
    return "Bomb target country: " + d_targetCountry.getName() + ".";
  }

  /**
   * Executes the bomb order
   *
   * @return the outcome of the order
   * @throws OrderException if the order cannot be executed
   */
  @Override
  public List<String> execute() throws OrderException {
    return d_executeOrderService.executeBomb(d_player, d_targetCountry);
  }

  /**
   * Returns the card type required to execute this order
   *
   * @return the required CardType
   */
  @Override
  public CardType getRequiredCardType() {
    return CardType.BOMB;
  }
}
