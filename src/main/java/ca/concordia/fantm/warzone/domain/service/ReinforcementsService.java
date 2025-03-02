package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service responsible for managing the assignment of reinforcements to players based on the number
 * of owned countries and continents.
 */
public class ReinforcementsService {
  /** The abstraction for managing player storage in a gameplay session */
  private final GameplayStorage d_gameplayStorage;

  /** Default constructor that initializes the service using the default gameplay context. */
  public ReinforcementsService() {
    this(GameplayContext.getInstance());
  }

  /**
   * Constructs a new AssignReinforcementsService with the provided gameplay storage.
   *
   * @param p_gameplayStorage the storage mechanism for managing players.
   */
  public ReinforcementsService(GameplayStorage p_gameplayStorage) {
    this.d_gameplayStorage = p_gameplayStorage;
  }

  /**
   * Assigns reinforcements to each player
   *
   * @return An unmodifiable set of messages to be displayed
   */
  public Collection<String> assignReinforcements() {

    List<String> l_reinforcementMessage = new ArrayList<String>();

    Collection<Player> l_players = d_gameplayStorage.getPlayers();

    for (Player l_player : l_players) {

      int l_countriesReinforcements = calculateReinforcementByCountries(l_player);

      l_player.addReinforcements(l_countriesReinforcements);

      Set<Continent> l_ownedContinents = getOwnedContinents(l_player);

      for (Continent l_ownedContinent : l_ownedContinents) {

        int l_continentBonus = l_ownedContinent.getReinforcementValue();

        l_player.addReinforcements(l_continentBonus);
      }

      l_reinforcementMessage.add(
          formatReinforcementMessage(l_player, l_countriesReinforcements, l_ownedContinents));
    }

    return Collections.unmodifiableCollection(l_reinforcementMessage);
  }

  /**
   * Calculates the number of reinforcements a player receives based on the number of owned
   * countries.
   *
   * @param l_player The player whose reinforcements are being calculated.
   * @return The number of reinforcements awarded.
   */
  private static int calculateReinforcementByCountries(Player l_player) {
    Set<Country> l_playerCountries = l_player.getCountries();

    return Math.max(l_playerCountries.size() / 3, 3);
  }

  /**
   * Determines the set of continents fully owned by a given player.
   *
   * @param p_player The player whose owned continents are being determined.
   * @return An unmodifiable set of continents owned entirely by the player.
   */
  private Set<Continent> getOwnedContinents(Player p_player) {

    HashSet<Continent> l_ownedContinents = new HashSet<Continent>();

    Set<Country> l_playerCountries = p_player.getCountries();
    Set<Continent> l_continents =
        l_playerCountries.stream().map(Country::getContinent).collect(Collectors.toSet());

    for (Continent l_continent : l_continents) {
      Set<Country> l_continentCountries = l_continent.getCountries();

      if (l_playerCountries.containsAll(l_continentCountries)) {
        l_ownedContinents.add(l_continent);
      }
    }

    return Collections.unmodifiableSet(l_ownedContinents);
  }

  /**
   * Formats a message detailing the reinforcements awarded to a player.
   *
   * @param l_player The player receiving the reinforcements.
   * @param l_countriesReinforcements The reinforcements received from owned countries.
   * @param l_ownedContinents The continents fully owned by the player.
   * @return A formatted string describing the awarded reinforcements.
   */
  private String formatReinforcementMessage(
      Player l_player, int l_countriesReinforcements, Collection<Continent> l_ownedContinents) {
    StringBuilder l_playerMessage = new StringBuilder();

    l_playerMessage.append(
        String.format(
            "%s was awarded %d reinforcements for owning %d countries",
            l_player.getName(), l_countriesReinforcements, l_player.getCountries().size()));

    for (Continent l_ownedContinent : l_ownedContinents) {
      int l_continentBonus = l_ownedContinent.getReinforcementValue();
      l_playerMessage.append(
          String.format(
              ", and %d bonus reinforcements for owning %s",
              l_continentBonus, l_ownedContinent.getName()));
    }

    l_playerMessage.append(".");
    return l_playerMessage.toString();
  }
}
