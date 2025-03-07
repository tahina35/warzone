package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.GameMap.Pair;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayException;
import java.util.*;

/**
 * Service class for managing gameplay-related operations. This service provides functionality for
 * adding and removing players, retrieving players, and assigning countries to players.
 */
public class GameplayService {

  /** The abstraction for managing player storage in a gameplay session */
  private final GameplayStorage d_gameplayStorage;

  /**
   * Constructs a {@code GameplayService} instance using the singleton instance of {@code
   * GameplayContext}.
   */
  public GameplayService() {
    this(GameplayContext.getInstance());
  }

  /**
   * Constructs a new GameplayService with the provided gameplay storage.
   *
   * @param p_gameplayStorage the storage mechanism for managing players.
   */
  public GameplayService(GameplayStorage p_gameplayStorage) {
    this.d_gameplayStorage = p_gameplayStorage;
  }

  /**
   * Adds a new player to the game.
   *
   * @param p_playerName the player name to be added.
   * @throws GameplayException if the player is already added.
   */
  public void addPlayer(String p_playerName) throws GameplayException {
    if (d_gameplayStorage.containsPlayer(p_playerName))
      throw new GameplayException("Player '" + p_playerName + "' has already been created.");

    int l_totalCountryCount =
        d_gameplayStorage.getGameMap().getContinents().stream()
            .mapToInt(continent -> continent.getCountries().size())
            .sum();

    if (d_gameplayStorage.getPlayers().size() >= l_totalCountryCount)
      throw new GameplayException(
          "You cannot create more players than there are countries on the active map.");

    d_gameplayStorage.addPlayer(new Player(p_playerName));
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

      l_playerIndex = (l_playerIndex + 1) % l_numPlayers;
    }

    return Collections.unmodifiableCollection(l_players);
  }

  /**
   * String representation of the gameMap
   *
   * @return string
   */
  public String showMap() {
    GameMap l_gamemap = d_gameplayStorage.getGameMap();
    StringBuilder l_builder = new StringBuilder();
    Set<Pair> l_crossEdge = new HashSet<>();
    List<Continent> l_sortedContinents = new ArrayList<>(l_gamemap.getContinents());
    Collections.sort(
        l_sortedContinents, Comparator.comparing(l_continent -> l_continent.getContinentName()));
    for (Continent l_continent : l_sortedContinents) { // go through all continent
      Set<Pair> l_contEdge = new HashSet<>();
      l_builder.append("<" + l_continent.getContinentName() + ">:\n");
      for (Country l_country :
          l_continent.getCountries()) { // go through all country part of continent
        for (Country l_neighbor :
            l_country.getNeighbors()) { // for all neighbors, create a pair of country
          Pair l_currentEdge = new Pair(l_country, l_neighbor);
          if (!l_country
              .getContinent()
              .equals(
                  l_neighbor.getContinent())) { // if continent is different, add it to set of cross
            // continent edge
            l_crossEdge.add(l_currentEdge);
          } else {
            l_contEdge.add(l_currentEdge); // else add it to set of continental edge
          }
        }
      }
      List<Pair> l_sortedContEdge = new ArrayList<>(l_contEdge);
      Collections.sort(l_sortedContEdge, Comparator.comparing(Pair -> Pair.toString()));
      for (Pair l_pair : l_sortedContEdge) {
        l_builder.append(
            l_pair.getEdge()); // after sorting lexicographically the edges append it to the string
      }
      l_builder.append("\n");
    }
    if (!l_crossEdge.isEmpty()) { // if cross continent edge not empty append it to the string
      List<Pair> l_sortedCrossEdge = new ArrayList<>(l_crossEdge);
      Collections.sort(l_sortedCrossEdge, Comparator.comparing(l_pair -> l_pair.toString()));
      l_builder.append("Cross-Continent:\n");
      for (Pair l_pair : l_sortedCrossEdge) {
        String l_xOwner =
            l_pair.getx().getOwner() == null ? "None" : l_pair.getx().getOwner().getName();
        String l_yOwner =
            l_pair.gety().getOwner() == null ? "None" : l_pair.gety().getOwner().getName();
        l_builder.append(
            "["
                + l_pair.getx().getName()
                + "] <"
                + l_pair.getx().getContinent().getName()
                + "> ("
                + l_xOwner
                + ", "
                + l_pair.getx().getNumArmies()
                + ") -- ["
                + l_pair.gety().getName()
                + "] <"
                + l_pair.gety().getContinent().getName()
                + "> ("
                + l_yOwner
                + ", "
                + l_pair.gety().getNumArmies()
                + ")\n");
      }
    }

    // Remove the trailing newline if present.
    if (!l_builder.isEmpty() && l_builder.charAt(l_builder.length() - 1) == '\n') {
      l_builder.setLength(l_builder.length() - 1);
    }

    return l_builder.toString();
  }
}
