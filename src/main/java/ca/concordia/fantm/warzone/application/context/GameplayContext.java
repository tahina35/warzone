package ca.concordia.fantm.warzone.application.context;

import ca.concordia.fantm.warzone.application.engine.GameMemento;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import java.io.Serializable;
import java.util.*;

/** Singleton class representing the gameplay context, which holds the current game map state. */
public class GameplayContext implements GameplayStorage, Serializable {

  /** The single instance of {@code GameplayContext}. */
  private static final GameplayContext INSTANCE = new GameplayContext();

  /** The current game map. */
  private GameMap d_map;

  /** List to store players. */
  private final List<Player> d_players = new ArrayList<>();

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
  @Override
  public void setMap(GameMap p_map) {
    this.d_map = p_map;
  }

  /**
   * Adds a player to the players list.
   *
   * @param p_player the player to add
   */
  public void addPlayer(Player p_player) {
    d_players.add(p_player);
  }

  /** Shuffles the player list. */
  public void shufflePlayers() {
    Collections.shuffle(d_players);
  }

  /**
   * Removes a player from the players list by name.
   *
   * @param p_playerName the name of the player to remove
   */
  public void removePlayer(String p_playerName) {
    d_players.removeIf(l_player -> l_player.getName().equals(p_playerName));
  }

  /**
   * Returns the list of players.
   *
   * @return an iterator of players in the order they were added.
   */
  public List<Player> getPlayers() {
    return Collections.unmodifiableList(d_players);
  }

  /**
   * Checks if a player with the given name has already been added.
   *
   * @param p_playerName the name of the player to check.
   * @return {@code true} if the player is already added, {@code false} otherwise.
   */
  @Override
  public boolean containsPlayer(String p_playerName) {
    return d_players.stream().anyMatch(l_player -> l_player.getName().equals(p_playerName));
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

  /** Resets the game map and players */
  @Override
  public void reset() {
    this.d_map = new GameMap();
    this.d_players.clear();
  }

  /**
   * Restores the game state from a given GameMemento.
   *
   * @param p_memento the GameMemento containing the saved state.
   */
  public void loadGame(GameMemento p_memento) {
    this.d_players.clear();

    // this.d_players.addAll(p_memento.getPlayers());
    for (Player player : p_memento.getPlayers()) {
      Set<Country> tempCountries = player.getCountries();
      player.resetCountries(tempCountries);

      this.d_players.add(player);
    }

    this.d_map = p_memento.getMap();
  }
}
