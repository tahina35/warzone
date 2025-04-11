package ca.concordia.fantm.warzone.domain.order;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.ExecuteOrderService;
import java.io.Serializable;
import java.util.List;

/** Represents an order to airlift armies from one country to another. */
public class AirliftOrder extends AbstractOrder implements RequiresCard {

  /** Source country */
  private final Country d_sourceCountry;

  /** Destination country */
  private final Country d_destinationCountry;

  /** Number of armies */
  private final int d_numArmies;

  /** An instance of a Player. */
  private final Player d_player;

  /**
   * Service responsible for executing various game orders, such as deploying and advancing armies.
   */
  private final ExecuteOrderService d_executeOrderService;

  /**
   * Constructs an AirliftOrder with a default ExecuteOrderService.
   *
   * @param p_player the player issuing the order
   * @param p_sourceCountry the country from which armies will be airlifted
   * @param p_destinationCountry the target country where armies will be deployed
   * @param p_numArmies the number of armies to airlift
   */
  public AirliftOrder(
      Player p_player, Country p_sourceCountry, Country p_destinationCountry, int p_numArmies) {
    this(p_player, p_sourceCountry, p_destinationCountry, p_numArmies, new ExecuteOrderService());
  }

  /**
   * Constructs an AirliftOrder with the specified ExecuteOrderService.
   *
   * @param p_player the player issuing the order
   * @param p_sourceCountry the country from which armies will be airlifted
   * @param p_destinationCountry the target country where armies will be deployed
   * @param p_numArmies the number of armies to airlift
   * @param p_executeOrderService the service used to execute the order
   */
  public AirliftOrder(
      Player p_player,
      Country p_sourceCountry,
      Country p_destinationCountry,
      int p_numArmies,
      ExecuteOrderService p_executeOrderService) {

    super();

    if (p_sourceCountry == null
        || p_destinationCountry == null
        || p_player == null
        || p_executeOrderService == null) {
      throw new IllegalArgumentException(
          "Player, source country, destination country, and execute order service cannot be null.");
    }

    if (p_numArmies <= 0) {
      throw new IllegalArgumentException("Number of armies must be greater than zero.");
    }

    this.d_sourceCountry = p_sourceCountry;
    this.d_destinationCountry = p_destinationCountry;
    this.d_numArmies = p_numArmies;
    this.d_player = p_player;
    this.d_executeOrderService = p_executeOrderService;
  }

  /**
   * Provides a summary of the airlift order.
   *
   * @return a string summarizing the order details
   */
  @Override
  public String getSummary() {
    return "Airlift "
        + d_numArmies
        + (d_numArmies == 1 ? " army" : " armies")
        + " from ["
        + d_sourceCountry.getName()
        + "] to ["
        + d_destinationCountry.getName()
        + "]";
  }

  /**
   * Executes the airlift order.
   *
   * @return the outcomes of the order
   * @throws OrderException if the order cannot be executed
   */
  public List<String> execute() throws OrderException {
    return d_executeOrderService.executeAirlift(
        this.d_player, this.d_sourceCountry, this.d_destinationCountry, this.d_numArmies);
  }

  /**
   * Returns the card type required to execute this order.
   *
   * @return the required CardType
   */
  @Override
  public CardType getRequiredCardType() {
    return CardType.AIRLIFT;
  }
}
