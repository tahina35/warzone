package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import java.util.Random;

/**
 * Service class for executing orders in the game, such as deploying reinforcements to countries.
 */
public class ExecuteOrderService {

  private final GameplayStorage d_gameplayStorage;
  private final Random d_random;

  /**
   * Constructs a new ExecuteOrderService using the default gameplay context and a default random
   * instance.
   */
  public ExecuteOrderService() {
    this(GameplayContext.getInstance(), new Random());
  }

  /**
   * Constructs a new ExecuteOrderService with a specified gameplay storage and a default random
   * instance.
   *
   * @param p_gameplayStorage the gameplay storage to use for retrieving game data
   */
  public ExecuteOrderService(GameplayStorage p_gameplayStorage) {
    this(p_gameplayStorage, new Random());
  }

  /**
   * Constructs a new OrderService with a specified gameplay storage and a provided random instance.
   *
   * @param p_gameplayStorage the gameplay storage to use for retrieving game data
   * @param p_random the random number generator to use for random events
   */
  public ExecuteOrderService(GameplayStorage p_gameplayStorage, Random p_random) {
    this.d_gameplayStorage = p_gameplayStorage;
    this.d_random = p_random;
  }

  /**
   * Deploys reinforcements from a player to a specified country.
   *
   * @param p_player the player executing the deploy
   * @param p_countryName the name of the target country
   * @param p_numReinforcements the number of reinforcements to deploy
   * @throws OrderException if the country doesn't exist, the player doesn't own it, or if
   *     reinforcements are insufficient
   */
  public void executeDeploy(Player p_player, String p_countryName, int p_numReinforcements)
      throws OrderException {
    Country l_country = d_gameplayStorage.getGameMap().getCountry(p_countryName);

    // Determine singular vs. plural.
    String l_reinforcementWord = (p_numReinforcements == 1) ? "reinforcement" : "reinforcements";

    if (l_country == null) {
      throw new OrderException(
          String.format(
              "%s failed to deploy %d %s to [%s]: Country not found.",
              p_player.getName(), p_numReinforcements, l_reinforcementWord, p_countryName));
    }

    if (!l_country.getOwner().equals(p_player)) {
      throw new OrderException(
          String.format(
              "%s failed to deploy %d %s to [%s]: Player does not own the country.",
              p_player.getName(), p_numReinforcements, l_reinforcementWord, p_countryName));
    }

    if (p_numReinforcements > p_player.getReinforcements()) {
      throw new OrderException(
          String.format(
              "%s failed to deploy %d %s to [%s]: Insufficient reinforcements (requested: %d, available: %d).",
              p_player.getName(),
              p_numReinforcements,
              l_reinforcementWord,
              p_countryName,
              p_numReinforcements,
              p_player.getReinforcements()));
    }

    // Introduce a random failure event with a 20% chance.
    if (d_random.nextDouble() < 0.2) {
      String[] l_randomReasons = {
        "A rogue diplomat accidentally spilled tea on the deployment plans",
        "An eccentric envoy got hopelessly lost in the palace corridors",
        "The troops were delayed by an impromptu dance-off at the barracks",
        "A mischievous squirrel commandeered the rally point",
        "An overzealous chef delayed orders with an unexpected feast",
        "Bureaucratic red tape ensnared the deployment orders",
        "A confused parrot repeated the wrong orders at the last minute",
        "A bizarre miscommunication left everyone in stitches",
        "A quirky messenger delivered the orders in an overly roundabout fashion",
        "The fair maidens of the realm insisted on a serenade, stalling the deployment",
        "The enemy's counterintelligence pulled off a hilarious prank",
        "A band of singing bards distracted the troops"
      };
      int idx = (int) (Math.random() * l_randomReasons.length);
      throw new OrderException(
          String.format(
              "%s failed to deploy %d %s to [%s]: %s.",
              p_player.getName(),
              p_numReinforcements,
              l_reinforcementWord,
              p_countryName,
              l_randomReasons[idx]));
    }

    l_country.addArmies(p_numReinforcements);
    p_player.removeReinforcements(p_numReinforcements);
  }
}
