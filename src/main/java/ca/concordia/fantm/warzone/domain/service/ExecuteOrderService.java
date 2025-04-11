package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Service responsible for executing various game orders, such as deploying and advancing armies.
 */
public class ExecuteOrderService implements Serializable {

  /** A random number */
  private final Random d_attackRandom;

  /** A random number */
  private final Random d_defendRandom;

  /** Service responsible for managing game rounds. */
  private final RoundService d_roundService;

  /**
   * Default constructor initializing the service with new random generators and the singleton
   * RoundService instance.
   */
  public ExecuteOrderService() {
    this(new Random(), new Random(), ServiceFactory.getRoundService());
  }

  /**
   * Constructs the service with specified random generators and round service instance.
   *
   * @param p_attackRandom Random generator for attack calculations.
   * @param p_defendRandom Random generator for defense calculations.
   * @param p_roundService Instance of the round service.
   */
  public ExecuteOrderService(
      Random p_attackRandom, Random p_defendRandom, RoundService p_roundService) {
    this.d_attackRandom = p_attackRandom;
    this.d_defendRandom = p_defendRandom;
    this.d_roundService = p_roundService;
  }

  /**
   * Executes a deploy order.
   *
   * @param p_player the player issuing the deploy
   * @param p_country the target country
   * @param p_numReinforcements number of reinforcements to deploy
   * @throws OrderException if the player does not own the country or lacks reinforcements
   */
  public void executeDeploy(Player p_player, Country p_country, int p_numReinforcements)
      throws OrderException {

    String l_reinforcementWord = (p_numReinforcements == 1) ? "reinforcement" : "reinforcements";

    if (!p_country.getOwner().equals(p_player)) {
      throw new OrderException(
          String.format(
              "%s failed to deploy %d %s to [%s]: Player does not own the country.",
              p_player.getName(), p_numReinforcements, l_reinforcementWord, p_country.getName()));
    }

    if (p_numReinforcements > p_player.getReinforcements()) {
      throw new OrderException(
          String.format(
              "%s failed to deploy %d %s to [%s]: Insufficient reinforcements (requested: %d, available: %d).",
              p_player.getName(),
              p_numReinforcements,
              l_reinforcementWord,
              p_country.getName(),
              p_numReinforcements,
              p_player.getReinforcements()));
    }

    p_country.modifyArmies(p_numReinforcements);
    p_player.removeReinforcements(p_numReinforcements);
  }

  /**
   * Executes an advance order, transferring armies between two countries.
   *
   * @param p_player The player executing the order.
   * @param p_sourceCountry The country from which armies are moved.
   * @param p_destinationCountry The country to which armies are moved.
   * @param p_numArmies The number of armies to move.
   * @return A list of outcomes from the order execution.
   * @throws OrderException If the order is invalid.
   */
  public List<String> executeAdvance(
      Player p_player, Country p_sourceCountry, Country p_destinationCountry, int p_numArmies)
      throws OrderException {

    String l_armyWord = (p_numArmies == 1) ? "army" : "armies";

    if (!p_sourceCountry.getOwner().equals(p_player)) {
      throw new OrderException(
          String.format(
              "%s failed to advance %d %s from [%s] to [%s]: Player does not own the source country.",
              p_player.getName(),
              p_numArmies,
              l_armyWord,
              p_sourceCountry.getName(),
              p_destinationCountry.getName()));
    }

    if (d_roundService.existsCeasefire(p_player, p_destinationCountry.getOwner())) {
      throw new OrderException(
          String.format(
              "%s failed to advance %d %s from [%s] to [%s]: A ceasefire is in effect between %s and %s.",
              p_player.getName(),
              p_numArmies,
              l_armyWord,
              p_sourceCountry.getName(),
              p_destinationCountry.getName(),
              p_player.getName(),
              p_destinationCountry.getOwner().getName()));
    }

    int l_availableArmies = p_sourceCountry.getNumArmies();

    if (p_numArmies > l_availableArmies) {
      throw new OrderException(
          String.format(
              "%s failed to advance %d %s from [%s] to [%s]: Insufficient armies (requested: %d, available: %d).",
              p_player.getName(),
              p_numArmies,
              l_armyWord,
              p_sourceCountry.getName(),
              p_destinationCountry.getName(),
              p_numArmies,
              l_availableArmies));
    }

    p_sourceCountry.modifyArmies(-p_numArmies);

    List<String> l_outcomes = new ArrayList<>();
    l_outcomes.add(
        String.format(
            "%s advanced %d %s from [%s] to [%s].",
            p_player.getName(),
            p_numArmies,
            l_armyWord,
            p_sourceCountry.getName(),
            p_destinationCountry.getName()));

    if (Objects.equals(p_destinationCountry.getOwner(), p_player)) {
      p_destinationCountry.modifyArmies(p_numArmies);
      return l_outcomes;
    } else {
      l_outcomes.addAll(executeSkirmish(p_player, p_destinationCountry, p_numArmies));
    }
    return l_outcomes;
  }

  /**
   * Executes an airlift order, transferring armies between any two owned countries.
   *
   * @param p_player The player executing the order.
   * @param p_sourceCountry The country from which armies are airlifted.
   * @param p_destinationCountry The country to which armies are airlifted.
   * @param p_numArmies The number of armies to airlift.
   * @return A list of outcomes from the order execution.
   * @throws OrderException If the order is invalid.
   */
  public List<String> executeAirlift(
      Player p_player, Country p_sourceCountry, Country p_destinationCountry, int p_numArmies)
      throws OrderException {

    String l_armyWord = (p_numArmies == 1) ? "army" : "armies";

    if (!p_player.hasAvailableCard(CardType.AIRLIFT)) {
      throw new OrderException(
          String.format(
              "Airlift order failed: Player '%s' is missing the required airlift card.",
              p_player.getName()));
    }

    if (p_numArmies <= 0) {
      throw new OrderException(
          String.format(
              "Airlift order failed: Number of armies must be greater than zero. (Attempted: %d)",
              p_numArmies));
    }

    if (p_sourceCountry.getNumArmies() < p_numArmies) {
      throw new OrderException(
          String.format(
              "Airlift order failed: Source country '%s' does not have enough armies. (Available: %d, Required: %d)",
              p_sourceCountry.getName(), p_sourceCountry.getNumArmies(), p_numArmies));
    }

    if (!p_sourceCountry.getOwner().equals(p_player)) {
      throw new OrderException(
          String.format(
              "Airlift order failed: Player '%s' does not own the source country '%s'.",
              p_player.getName(), p_sourceCountry.getName()));
    }
    if (d_roundService.existsCeasefire(p_player, p_destinationCountry.getOwner())) {
      throw new OrderException(
          String.format(
              "%s failed to airlift %d %s from [%s] to [%s]: A ceasefire is in effect between %s and %s.",
              p_player.getName(),
              p_numArmies,
              l_armyWord,
              p_sourceCountry.getName(),
              p_destinationCountry.getName(),
              p_player.getName(),
              p_destinationCountry.getOwner().getName()));
    }

    List<String> l_outcomes = new ArrayList<>();

    l_outcomes.add(
        String.format(
            "%s airlifted %d %s from [%s] to [%s].",
            p_player.getName(),
            p_numArmies,
            l_armyWord,
            p_sourceCountry.getName(),
            p_destinationCountry.getName()));

    p_sourceCountry.modifyArmies(-p_numArmies);

    if (Objects.equals(p_destinationCountry.getOwner(), p_player)) {
      p_destinationCountry.modifyArmies(p_numArmies);
    } else {
      l_outcomes.addAll(executeSkirmish(p_player, p_destinationCountry, p_numArmies));
    }

    p_player.removeCard(CardType.AIRLIFT);
    return l_outcomes;
  }

  /**
   * Executes a skirmish between attacking and defending armies.
   *
   * @param p_player The attacking player.
   * @param p_destinationCountry The country being attacked.
   * @param p_attackingArmies The number of attacking armies.
   * @return A list of battle outcomes.
   */
  private List<String> executeSkirmish(
      Player p_player, Country p_destinationCountry, int p_attackingArmies) {
    List<String> l_outcomes = new ArrayList<>();
    int l_attackingArmies = p_attackingArmies;
    int l_defendingArmies = p_destinationCountry.getNumArmies();

    String l_defenderName =
        p_destinationCountry.getOwner() != null
            ? p_destinationCountry.getOwner().getName()
            : "neutral forces";

    while (l_attackingArmies > 0 && l_defendingArmies > 0) {
      int l_attackerKills = 0;
      for (int i = 0; i < l_attackingArmies; i++) {
        if (l_attackerKills < l_defendingArmies && d_attackRandom.nextDouble() < 0.6) {
          l_attackerKills++;
        }
      }

      int l_defenderKills = 0;
      for (int i = 0; i < l_defendingArmies; i++) {
        if (l_defenderKills < l_attackingArmies && d_defendRandom.nextDouble() < 0.7) {
          l_defenderKills++;
        }
      }

      l_defendingArmies -= l_attackerKills;
      l_attackingArmies -= l_defenderKills;

      String casualtyWord = (l_attackerKills == 1) ? "enemy casualty" : "enemy casualties";
      String lostArmyWord = (l_defenderKills == 1) ? "army" : "armies";
      String attackerWord = (l_attackingArmies == 1) ? "attacker" : "attackers";
      String defenderWord = (l_defendingArmies == 1) ? "defender" : "defenders";
      String attackerRemainVerb = (l_attackingArmies == 1) ? "remains" : "remain";
      String defenderRemainVerb = (l_defendingArmies == 1) ? "remains" : "remain";

      l_outcomes.add(
          String.format(
              "Skirmish at [%s]: %s's forces inflicted %d %s on %s while losing %d %s. (%d %s %s, %d %s %s.)",
              p_destinationCountry.getName(),
              p_player.getName(),
              l_attackerKills,
              casualtyWord,
              l_defenderName,
              l_defenderKills,
              lostArmyWord,
              l_attackingArmies,
              attackerWord,
              attackerRemainVerb,
              l_defendingArmies,
              defenderWord,
              defenderRemainVerb));
    }

    if (l_attackingArmies > 0) {
      p_destinationCountry.setArmies(l_attackingArmies);
      p_destinationCountry.setOwner(p_player);
      p_player.setAsRoundConqueror();

      String remainingArmyWord = (l_attackingArmies == 1) ? "army" : "armies";
      l_outcomes.add(
          String.format(
              "%s's forces have conquered [%s], with %d %s remaining.",
              p_player.getName(),
              p_destinationCountry.getName(),
              l_attackingArmies,
              remainingArmyWord));
    } else if (l_defendingArmies > 0) {
      p_destinationCountry.setArmies(l_defendingArmies);
      String remainingArmyWord = (l_defendingArmies == 1) ? "army" : "armies";
      l_outcomes.add(
          String.format(
              "%s's assault was repelled; %s hold [%s] with %d %s remaining.",
              p_player.getName(),
              l_defenderName,
              p_destinationCountry.getName(),
              l_defendingArmies,
              remainingArmyWord));
    } else {
      p_destinationCountry.setArmies(l_defendingArmies);
      l_outcomes.add(
          String.format(
              "Mutual destruction at [%s]. Both %s's attacking forces and %s were annihilated.",
              p_destinationCountry.getName(), p_player.getName(), l_defenderName));
    }

    return l_outcomes;
  }

  /**
   * Executes a diplomacy action by negotiating a ceasefire between two players.
   *
   * @param p_player the player initiating the diplomacy action
   * @param p_targetPlayer the player to negotiate with
   * @return a list containing a message confirming the negotiation
   * @throws OrderException if the initiating player lacks a diplomacy card
   */
  public List<String> executeDiplomacy(Player p_player, Player p_targetPlayer)
      throws OrderException {
    if (!p_player.hasAvailableCard(CardType.DIPLOMACY)) {
      throw new OrderException(
          String.format(
              "%s failed to negotiate with %s: Missing the required diplomacy card.",
              p_player.getName(), p_targetPlayer.getName()));
    }

    p_player.removeCard(CardType.DIPLOMACY);
    d_roundService.registerCeasefire(p_player, p_targetPlayer);

    return List.of(
        String.format(
            "%s has negotiated a ceasefire with %s.",
            p_player.getName(), p_targetPlayer.getName()));
  }

  /**
   * Execute bomb order
   *
   * @param p_player player initiating the bomb order
   * @param p_targetCountry target country
   * @return a list containing a confirmation message
   * @throws OrderException if the order cannot be executed
   */
  public List<String> executeBomb(Player p_player, Country p_targetCountry) throws OrderException {
    if (p_player.equals(p_targetCountry.getOwner())) {
      throw new OrderException("Can't bomb owned Country!");
    }
    Set<Country> l_neighbors = p_targetCountry.getNeighbors();
    Boolean l_adjacent = false;
    for (Country l_neighbor : l_neighbors) {
      if (l_neighbor.getOwner() == p_player) {
        l_adjacent = true;
        break;
      }
    }
    if (!l_adjacent) {
      throw new OrderException(
          "Bomb failed! "
              + p_player.getName()
              + " don't have an adjacent country to "
              + p_targetCountry.getName());
    }

    if (d_roundService.existsCeasefire(p_player, p_targetCountry.getOwner())) {
      throw new OrderException(
          String.format(
              "%s failed to bomb %s: A ceasefire is in effect between %s and target owner %s",
              p_player.getName(),
              p_targetCountry.getName(),
              p_player.getName(),
              p_targetCountry.getOwner().getName()));
    }
    p_player.removeCard(CardType.BOMB);
    p_targetCountry.modifyArmies(-p_targetCountry.getNumArmies() / 2);
    return List.of(
        String.format("%s has bombed country %s", p_player.getName(), p_targetCountry.getName()));
  }

  /**
   * Executes a blockade order on the specified country.
   *
   * <p>This method checks if the player has the required blockade card and owns the target country.
   * If valid, the blockade is applied by tripling the army count in the country and turning it into
   * a neutral territory. The blockade card is then consumed, and the country is removed from the
   * player's ownership.
   *
   * @param p_player The player issuing the blockade order.
   * @param p_country The country to be blockaded.
   * @return A list containing a single message describing the result of the blockade.
   * @throws OrderException If the player does not have a blockade card or does not own the country.
   */
  public List<String> executeBlockade(Player p_player, Country p_country) throws OrderException {
    if (!p_player.hasAvailableCard(CardType.BLOCKADE)) {
      throw new OrderException(
          String.format(
              "%s failed to block %s: Missing the required blockade card.",
              p_player.getName(), p_country.getName()));
    }

    if (!p_country.getOwner().equals(p_player)) {
      throw new OrderException(
          String.format(
              "%s failed to block %s: Player does not own the country.",
              p_player.getName(), p_country.getName()));
    }

    p_player.removeCard(CardType.BLOCKADE);
    p_country.setArmies(p_country.getNumArmies() * 3);
    p_player.removeCountry(p_country);

    return List.of(
        String.format(
            "%s has blocked %s, turning it into a neutral country with %d forces.",
            p_player.getName(), p_country.getName(), p_country.getNumArmies()));
  }
}
