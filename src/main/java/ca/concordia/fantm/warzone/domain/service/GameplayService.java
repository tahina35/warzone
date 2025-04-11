package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayException;
import ca.concordia.fantm.warzone.domain.playerbehavior.PlayerBehaviorFactory;
import java.io.Serializable;
import java.util.*;

/**
 * Service class for managing gameplay-related operations. This service provides functionality for
 * adding and removing players, retrieving players, and assigning countries to players.
 */
public class GameplayService implements Serializable {

  /** The abstraction for managing player storage in a gameplay session */
  private final GameplayStorage d_gameplayStorage;

  /** Factory for player behaviors */
  private final PlayerBehaviorFactory d_behaviorFactory;

  /**
   * Constructs a GameplayService with the provided gameplay storage. A default
   * PlayerBehaviorFactory is instantiated using the same gameplay storage.
   *
   * @param p_gameplayStorage the gameplay storage instance for persistence operations
   */
  public GameplayService(GameplayStorage p_gameplayStorage) {
    this(p_gameplayStorage, new PlayerBehaviorFactory(p_gameplayStorage));
  }

  /**
   * Constructs a GameplayService with the provided gameplay storage and player behavior factory.
   *
   * @param p_gameplayStorage the gameplay storage instance for persistence operations
   * @param p_behaviorFactory the factory used to create player behavior instances
   */
  public GameplayService(
      GameplayStorage p_gameplayStorage, PlayerBehaviorFactory p_behaviorFactory) {
    this.d_gameplayStorage = p_gameplayStorage;
    this.d_behaviorFactory = p_behaviorFactory;
  }

  /**
   * Adds a new human player to the game.
   *
   * @param p_playerName the player name to be added.
   * @throws GameplayException if the player is already added.
   */
  public void addPlayer(String p_playerName) throws GameplayException {
    addPlayer(p_playerName, null);
  }

  /**
   * Adds a new player to the game.
   *
   * @param p_playerName the player name to be added.
   * @param p_behavior the player's behavior, null if human player
   * @throws GameplayException if the player is already added.
   */
  public void addPlayer(String p_playerName, String p_behavior) throws GameplayException {
    if (d_gameplayStorage.containsPlayer(p_playerName))
      throw new GameplayException("Player '" + p_playerName + "' has already been created.");

    int l_totalCountryCount =
        d_gameplayStorage.getGameMap().getContinents().stream()
            .mapToInt(continent -> continent.getCountries().size())
            .sum();

    if (d_gameplayStorage.getPlayers().size() >= l_totalCountryCount)
      throw new GameplayException(
          "You cannot create more players than there are countries on the active map.");

    if (p_behavior == null) {
      d_gameplayStorage.addPlayer(new Player(p_playerName));
      return;
    }

    try {
      d_gameplayStorage.addPlayer(new Player(p_playerName, d_behaviorFactory.create(p_behavior)));
    } catch (IllegalArgumentException e) {
      throw new GameplayException(String.format("Invalid player behavior '%s'.", p_behavior));
    }
  }

  /**
   * Removes a player from the game.
   *
   * @param p_playerName the name of the player to be removed.
   * @throws GameplayException if the player does not exist.
   */
  public void removePlayer(String p_playerName) throws GameplayException {
    if (d_gameplayStorage.containsPlayer(p_playerName)) {
      d_gameplayStorage.removePlayer(p_playerName);
      return;
    }

    throw new GameplayException("Player '" + p_playerName + "' didn't exist.");
  }

  /**
   * Retrieves all players currently in the game.
   *
   * @return a collection of players.
   */
  public Collection<Player> getPlayers() {
    return d_gameplayStorage.getPlayers();
  }

  /**
   * Assigns countries to players in a round-robin manner. Each country from the maps continents is
   * distributed evenly among players.
   *
   * @throws GameplayException if there are fewer than two players.
   * @return a collection of players
   */
  public Collection<Player> assignCountries() throws GameplayException {
    d_gameplayStorage.shufflePlayers();
    ArrayList<Player> l_players = new ArrayList<>(d_gameplayStorage.getPlayers());
    if (l_players.size() < 2)
      throw new GameplayException("We should at least have two players in the game.");

    for (Player l_player : l_players) l_player.clearCountries();

    List<Country> l_allCountries = new ArrayList<>();

    Set<Continent> l_continents = d_gameplayStorage.getGameMap().getContinents();

    for (Continent l_continent : l_continents) {
      l_allCountries.addAll(l_continent.getCountries());
    }

    Collections.shuffle(l_allCountries, new Random());

    int l_playerIndex = 0;
    int l_numPlayers = l_players.size();

    // assign countries to players
    for (Country l_country : l_allCountries) {
      Player l_player = l_players.get(l_playerIndex);
      l_player.addCountry(l_country);
      if (Boolean.getBoolean("demo")) {
        l_country.setArmies(10);
      }

      l_playerIndex = (l_playerIndex + 1) % l_numPlayers;
    }

    return Collections.unmodifiableCollection(l_players);
  }

  /**
   * Implements a "cheat" mechanism where the specified player captures all adjacent enemy
   * countries. For each captured country, the number of armies is doubled, and the ownership is
   * transferred to the cheating player.
   *
   * @param p_player The player initiating the cheat.
   * @return An unmodifiable collection of the countries captured by the player through cheating.
   */
  public Collection<Country> cheat(Player p_player) {

    Set<Country> l_ownedCountries = p_player.getCountries();
    List<Country> l_capturedCountries = new ArrayList<>();
    GameMap l_gameMap = d_gameplayStorage.getGameMap();
    Set<Continent> l_continents = l_gameMap.getContinents();

    // Identify countries to capture
    for (Continent l_continent : l_continents) {
      for (Country l_country : l_continent.getCountries()) {
        if (!l_ownedCountries.contains(l_country)) { // Not owned by the player
          Set<Country> l_neighbors = l_country.getNeighbors();
          for (Country l_neighbor : l_neighbors) {
            if (l_ownedCountries.contains(l_neighbor)) {
              l_capturedCountries.add(l_country);
              break; // Found a neighbor, add and move to next country
            }
          }
        }
      }
    }

    // Update ownership and armies
    for (Country l_country : l_capturedCountries) {
      int l_currentArmies = l_country.getNumArmies();
      l_country.modifyArmies(l_currentArmies); // double the armies
      l_country.setOwner(p_player);
    }

    return Collections.unmodifiableList(l_capturedCountries);
  }

  /** Resets the game map and players */
  public void reset() {
    d_gameplayStorage.reset();
  }
}
