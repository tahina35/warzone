package ca.concordia.fantm.warzone.application.context;

import ca.concordia.fantm.warzone.domain.GameMap;

/** Singleton class representing the gameplay context, which holds the current game map state. */
public class GameplayContext {

  /** The single instance of {@code GameplayContext}. */
  private static final GameplayContext INSTANCE = new GameplayContext();

  /** The current game map. */
  private GameMap d_map;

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
}
