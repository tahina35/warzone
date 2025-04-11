package ca.concordia.fantm.warzone.application.engine;

import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import java.io.Serializable;
import java.util.List;

/**
 * The Memento class for storing the game state. This class captures and stores the current game
 * state, including the players and the game map.
 */
public class GameMemento implements Serializable {

  /** The current state of the game. */
  private final GameState d_currentState;

  /** The list of players in the game. */
  private final List<Player> d_players;

  /** The game map representing the current battlefield. */
  private GameMap d_map;

  /**
   * Constructs a GameMemento instance by capturing the current game state.
   *
   * @param p_currentState The current state of the game.
   * @param p_gamePlayStorage The gameplay storage containing the list of players and the game map.
   */
  public GameMemento(GameState p_currentState, GameplayStorage p_gamePlayStorage) {
    this.d_currentState = p_currentState;
    this.d_players = p_gamePlayStorage.getPlayers();
    this.d_map = p_gamePlayStorage.getGameMap();
  }

  /**
   * Retrieves the current game state.
   *
   * @return The current {@link GameState}.
   */
  public GameState getCurrentState() {
    return d_currentState;
  }

  /**
   * Retrieves the list of players in the game.
   *
   * @return A list of {@link Player} objects.
   */
  public List<Player> getPlayers() {
    return d_players;
  }

  /**
   * Retrieves the current game map.
   *
   * @return The current {@link GameMap}.
   */
  public GameMap getMap() {
    return d_map;
  }
}
