package ca.concordia.fantm.warzone.application.context;

import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Singleton class representing the gameplay context, which holds the current game map state. */
public class GameplayContext implements GameplayStorage {

  /** The single instance of {@code GameplayContext}. */
  private static final GameplayContext INSTANCE = new GameplayContext();

  /** The current game map. */
  private GameMap d_map;

  /** List to store players. */
  private final Map<String, Player> d_players = new LinkedHashMap<>();

  /** Private constructor to enforce the singleton pattern. */
  private GameplayContext() {
    super();
    this.d_map = new GameMap();
  }

  /**
   * Retrieves the singleton instance of {@code GameplayContext}.
   *
   * @return The singleton instance of {@code GameplayContext}.
   */
  public static GameplayContext getInstance() {
    return INSTANCE;
  }

  /**
   * Gets the current game map.
   *
   * @return The current {@link GameMap}.
   */
  public GameMap getMap() {
    return d_map;
  }

  /**
   * Sets the current game map.
   *
   * @param p_map The new {@link GameMap} to set.
   */
  public void setMap(GameMap p_map) {
    this.d_map = p_map;
  }

  /**
   * Adds a player to the players list.
   *
   * @param p_player the player to add
   */
  public void addPlayer(Player p_player) {
    d_players.put(p_player.getName(), p_player);
  }

  /**
   * Removes a player from the players list.
   *
   * @param p_playerName the player name to remove
   */
  public void removePlayer(String p_playerName) {
    d_players.get(p_playerName).clearCountries(); // release ownership of country
    d_players.remove(p_playerName);
  }

  /**
   * Returns an iterator of players
   *
   * @return an iterator of players in the order they were added.
   */
  public Collection<Player> getPlayers() {
    return Collections.unmodifiableCollection(d_players.values());
  }

  /**
   * Checks if a player with the given name has already been added.
   *
   * @param p_playerName the name of the player to check.
   * @return {@code true} if the player is already added, {@code false} otherwise.
   */
  @Override
  public boolean containsPlayer(String p_playerName) {
    return d_players.containsKey(p_playerName);
  }

  /**
   * returns the current map of the game
   *
   * @return the current map of the game
   */
  @Override
  public GameMap getGameMap() {
    return d_map;
  }
}
