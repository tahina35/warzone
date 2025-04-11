package ca.concordia.fantm.warzone.domain.order;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.ExecuteOrderService;
import java.io.Serializable;
import java.util.List;

/** Represents an order to advance armies from one country to another. */
public class AdvanceOrder extends AbstractOrder {

  /** Source country. */
  private final Country d_sourceCountry;

  /** Destination country */
  private final Country d_destinationCountry;

  /** Number of armies. */
  private final int d_numArmies;

  /** As instance of Player. */
  private final Player d_player;

  /**
   * Service responsible for executing various game orders, such as deploying and advancing armies.
   */
  private final ExecuteOrderService d_executeOrderService;

  /**
   * Constructs an AdvanceOrder with a default ExecuteOrderService.
   *
   * @param p_player the player issuing the order
   * @param p_sourceCountry the country from which armies will advance
   * @param p_destinationCountry the target country to advance armies to
   * @param p_numArmies the number of armies to advance
   */
  public AdvanceOrder(
      Player p_player, Country p_sourceCountry, Country p_destinationCountry, int p_numArmies) {
    this(p_player, p_sourceCountry, p_destinationCountry, p_numArmies, new ExecuteOrderService());
  }

  /**
   * Constructs an AdvanceOrder with the specified ExecuteOrderService.
   *
   * @param p_player the player issuing the order
   * @param p_sourceCountry the country from which armies will advance
   * @param p_destinationCountry the target country to advance armies to
   * @param p_numArmies the number of armies to advance
   * @param p_executeOrderService the service used to execute the order
   */
  public AdvanceOrder(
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
   * Provides a summary of the advance order.
   *
   * @return a string summarizing the order details
   */
  @Override
  public String getSummary() {
    return "Advance "
        + d_numArmies
        + (d_numArmies == 1 ? " army" : " armies")
        + " from ["
        + d_sourceCountry.getName()
        + "] to ["
        + d_destinationCountry.getName()
        + "]";
  }

  /**
   * Executes the advance order.
   *
   * @return the outcomes of the order
   * @throws OrderException if the order cannot be executed
   */
  public List<String> execute() throws OrderException {
    return d_executeOrderService.executeAdvance(
        this.d_player, this.d_sourceCountry, this.d_destinationCountry, this.d_numArmies);
  }
}
