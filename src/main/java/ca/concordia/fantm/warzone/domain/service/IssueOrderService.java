package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.order.DeployOrder;

/**
 * Service class for processing game orders.
 *
 * <p>This service is responsible for validating and issuing deploy orders. It interacts with the
 * gameplay storage to retrieve game map information and ensures that orders are valid before
 * delegating order creation to the domain.
 */
public class IssueOrderService {

  /** The abstraction for managing player storage in a gameplay session */
  private final GameplayStorage d_gameplayStorage;

  /**
   * Constructs a new OrderService using the default gameplay context and a default random instance.
   */
  public IssueOrderService() {
    this(GameplayContext.getInstance());
  }

  /**
   * Constructs a new OrderService with a specified gameplay storage and a default random instance.
   *
   * @param p_gameplayStorage the gameplay storage to use for retrieving game data
   */
  public IssueOrderService(GameplayStorage p_gameplayStorage) {
    this.d_gameplayStorage = p_gameplayStorage;
  }

  /**
   * Issues a deploy order for the specified player.
   *
   * <p>This method validates that the target country exists, that it is owned by the player, and
   * that the player has sufficient available reinforcements. If any validation fails, an {@link
   * OrderException} is thrown.
   *
   * @param p_player the player issuing the deploy order
   * @param p_countryName the name of the country where reinforcements are to be deployed
   * @param p_numReinforcements the number of reinforcements to deploy
   * @return no reinforcements left after deploy
   * @throws OrderException if the country does not exist, the country is not owned by the player,
   *     or if the player has insufficient available reinforcements.
   */
  public boolean issueDeploy(Player p_player, String p_countryName, int p_numReinforcements)
      throws OrderException {

    Country l_country = d_gameplayStorage.getGameMap().getCountry(p_countryName);
    if (l_country == null) {
      throw new OrderException(
          "Deployment failed: Country '" + p_countryName + "' does not exist.");
    }

    if (!l_country.getOwner().equals(p_player)) {
      throw new OrderException(
          "Deployment failed: [" + p_countryName + "] is not owned by " + p_player.getName() + ".");
    }

    int l_availableReinforcements = p_player.getAvailableReinforcements();

    if (l_availableReinforcements < p_numReinforcements) {
      throw new OrderException(
          "Deployment failed: Insufficient reinforcements. Requested: "
              + p_numReinforcements
              + ", available: "
              + l_availableReinforcements
              + ".");
    }

    p_player.issueOrder(new DeployOrder(p_player, l_country, p_numReinforcements));

    return l_availableReinforcements
        == p_numReinforcements; // Temporary for build 1. No reinforcements left. Signal done.
  }
}
