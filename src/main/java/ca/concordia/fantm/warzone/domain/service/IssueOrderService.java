package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.order.AdvanceOrder;
import ca.concordia.fantm.warzone.domain.order.AirliftOrder;
import ca.concordia.fantm.warzone.domain.order.BombOrder;
import ca.concordia.fantm.warzone.domain.order.BlockadeOrder;
import ca.concordia.fantm.warzone.domain.order.BombOrder;
import ca.concordia.fantm.warzone.domain.order.DeployOrder;
import ca.concordia.fantm.warzone.domain.order.DiplomacyOrder;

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
   * @throws OrderException if the country does not exist, the country is not owned by the player,
   *     or if the player has insufficient available reinforcements.
   */
  public void issueDeploy(Player p_player, String p_countryName, int p_numReinforcements)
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
  }

  /**
   * Issues an advance order for the specified player.
   *
   * <p>This method validates that both the source and destination countries exist, that the source
   * country is owned by the player, and that the source country has a sufficient number of armies
   * to advance. If any validation fails, an {@link OrderException} is thrown.
   *
   * @param p_player the player issuing the advance order
   * @param p_sourceCountryName the name of the source country from which armies will be advanced
   * @param p_destinationCountryName the name of the destination country to which armies will be
   *     advanced
   * @param p_numArmies the number of armies to advance
   * @throws OrderException if any validation fails (e.g., country not found, not owned by player,
   *     or insufficient armies)
   */
  public void issueAdvance(
      Player p_player, String p_sourceCountryName, String p_destinationCountryName, int p_numArmies)
      throws OrderException {
    GameMap l_map = d_gameplayStorage.getGameMap();

    Country l_sourceCountry = l_map.getCountry(p_sourceCountryName);

    if (l_sourceCountry == null) {
      throw new OrderException(
          "Advancement failed: Country '" + p_sourceCountryName + "' does not exist.");
    }

    if (!l_sourceCountry.getOwner().equals(p_player)) {
      throw new OrderException(
          "Advancement failed: ["
              + p_sourceCountryName
              + "] is not owned by "
              + p_player.getName()
              + ".");
    }

    Country l_destinationCountry = l_map.getCountry(p_destinationCountryName);

    if (l_destinationCountry == null) {
      throw new OrderException(
          "Advancement failed: Country '" + p_destinationCountryName + "' does not exist.");
    }

    if (!l_sourceCountry.getNeighbors().contains(l_destinationCountry)) {
      throw new OrderException(
          "Advancement failed: ["
              + p_destinationCountryName
              + "] is not a neighboring country of ["
              + l_sourceCountry.getName()
              + "].");
    }

    if (p_numArmies <= 0) {
      throw new OrderException("Advancement failed: Must advance at least 1 army.");
    }

    int l_availableArmies = l_sourceCountry.getNumArmies();
    if (p_numArmies > l_availableArmies) {
      throw new OrderException(
          "Advancement failed: Insufficient armies. Requested: "
              + p_numArmies
              + ", available: "
              + l_availableArmies
              + ".");
    }

    p_player.issueOrder(
        new AdvanceOrder(p_player, l_sourceCountry, l_destinationCountry, p_numArmies));
  }

  /**
   * Issues an airlift order for the specified player.
   *
   * <p>This method validates that both the source and destination countries exist, that the source
   * country is owned by the player, and that the source country has a sufficient number of armies
   * to airlift. If any validation fails, an {@link OrderException} is thrown.
   *
   * @param p_player the player issuing the airlift order
   * @param p_sourceCountryName the name of the source country from which armies will be airlifted
   * @param p_destinationCountryName the name of the destination country to which armies will be
   *     airlifted
   * @param p_numArmies the number of armies to airlift
   * @throws OrderException if any validation fails (e.g., country not found, not owned by player,
   *     or insufficient armies)
   */
  public void issueAirlift(
      Player p_player, String p_sourceCountryName, String p_destinationCountryName, int p_numArmies)
      throws OrderException {

    GameMap l_map = d_gameplayStorage.getGameMap();

    Country l_sourceCountry = l_map.getCountry(p_sourceCountryName);

    // Check Airlift card usage
    long l_airliftOrdersCount =
        p_player.getOrders().stream().filter(order -> order instanceof AirliftOrder).count();
    long l_airliftCardsCount =
        p_player.getCards().stream().filter(card -> card.getType() == CardType.AIRLIFT).count();

    if (l_airliftOrdersCount >= l_airliftCardsCount) {
      throw new OrderException(
          "Airlift failed: Player "
              + p_player.getName()
              + " has exceeded available Airlift cards.");
    }

    if (l_sourceCountry == null) {
      throw new OrderException(
          "Airlift failed: Source country '" + p_sourceCountryName + "' does not exist.");
    }

    if (!l_sourceCountry.getOwner().equals(p_player)) {
      throw new OrderException(
          "Airlift failed: Source country '"
              + p_sourceCountryName
              + "' is not owned by "
              + p_player.getName()
              + ".");
    }

    Country l_destinationCountry = l_map.getCountry(p_destinationCountryName);
    if (l_destinationCountry == null) {
      throw new OrderException(
          "Airlift failed: Destination country '" + p_destinationCountryName + "' does not exist.");
    }

    if (p_numArmies <= 0) {
      throw new OrderException("Airlift failed: Must airlift at least 1 army.");
    }

    int l_availableArmies = l_sourceCountry.getNumArmies();
    if (p_numArmies > l_availableArmies) {
      throw new OrderException(
          "Airlift failed: Insufficient armies. Requested: "
              + p_numArmies
              + ", available: "
              + l_availableArmies
              + ".");
    }

    p_player.issueOrder(
        new AirliftOrder(p_player, l_sourceCountry, l_destinationCountry, p_numArmies));
  }

  /**
   * Issues a diplomacy order to the target player.
   *
   * @param p_player the player issuing the order
   * @param p_targetPlayerName the target player's name
   * @throws OrderException if the target player is not found
   */
  public void issueDiplomacy(Player p_player, String p_targetPlayerName) throws OrderException {
    Player l_targetPlayer =
        d_gameplayStorage.getPlayers().stream()
            .filter(p -> p.getName().equals(p_targetPlayerName))
            .findFirst()
            .orElse(null);
    if (l_targetPlayer == null) {
      throw new OrderException(
          "Negotiation failed: Player '" + p_targetPlayerName + "' does not exist.");
    }

    if (l_targetPlayer == p_player) {
      throw new OrderException("Negotiation failed: A player cannot negotiate with themselves.");
    }

    if (!p_player.hasAvailableCard(CardType.DIPLOMACY)) {
      throw new OrderException("Negotiation failed: No available diplomacy card.");
    }

    p_player.issueOrder(new DiplomacyOrder(p_player, l_targetPlayer));
  }

  /**

   * Issue a Bomb order
   *
   * @param p_player the player issuing the order
   * @param p_targetCountryName the target country for bombing
   * @throws OrderException if the order cannot be issue
   */
  public void issueBomb(Player p_player, String p_targetCountryName) throws OrderException {
    GameMap l_gameMap = d_gameplayStorage.getGameMap();
    Country l_targetCountry = l_gameMap.getCountry(p_targetCountryName);
    if (l_targetCountry == null) {
      throw new OrderException("Bomb failed: Country: " + p_targetCountryName + " does not exist.");
    }
    Player l_targetPlayer = l_targetCountry.getOwner();
    if (p_player == l_targetPlayer) {
      throw new OrderException("Bomb failed! Cannot bomb himself!");
    }
    if (!p_player.hasAvailableCard(CardType.BOMB)) {
      throw new OrderException("Bomb failed: No available bomb card");
    }

    p_player.issueOrder(new BombOrder(p_player, l_targetCountry));
  }  
   * Issues a blockade order to a country.
   *
   * @param p_player the player issuing the order
   * @param p_targetCountryName the target country's name
   * @throws OrderException if the country is now owned by the player or the player doesn't have the
   *     blockade card
   */
  public void issueBlockade(Player p_player, String p_targetCountryName) throws OrderException {

    if (d_gameplayStorage.getGameMap().getCountry(p_targetCountryName) == null)
      throw new OrderException(
          String.format("Blockade failed: Country '%s' doesn't exist.", p_targetCountryName));

    Country l_targetCountry =
        p_player.getCountries().stream()
            .filter(p -> p.getName().equals(p_targetCountryName))
            .findFirst()
            .orElse(null);
    if (l_targetCountry == null) {
      throw new OrderException(
          String.format("Blockade failed: Player does not own '%s'.", p_targetCountryName));
    }

    if (!p_player.hasAvailableCard(CardType.BLOCKADE)) {
      throw new OrderException("Blockade failed: No available blockade card.");
    }

    p_player.issueOrder(new BlockadeOrder(p_player, l_targetCountry));
  }  
  /**
   * Issue a Bomb order
   *
   * @param p_player the player issuing the order
   * @param p_targetCountryName the target country for bombing
   * @throws OrderException if the order cannot be issue
   */
  public void issueBomb(Player p_player, String p_targetCountryName) throws OrderException {
    GameMap l_gameMap = d_gameplayStorage.getGameMap();
    Country l_targetCountry = l_gameMap.getCountry(p_targetCountryName);
    if (l_targetCountry == null) {
      throw new OrderException("Bomb failed: Country: " + p_targetCountryName + " does not exist.");
    }
    Player l_targetPlayer = l_targetCountry.getOwner();
    if (p_player == l_targetPlayer) {
      throw new OrderException("Bomb failed! Cannot bomb himself!");
    }
    if (!p_player.hasAvailableCard(CardType.BOMB)) {
      throw new OrderException("Bomb failed: No available bomb card");
    }

    p_player.issueOrder(new BombOrder(p_player, l_targetCountry));
  }
}
