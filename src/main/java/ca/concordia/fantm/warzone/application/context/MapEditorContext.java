package ca.concordia.fantm.warzone.application.context;

import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.contract.MapEditorStorage;

/**
 * Singleton class representing the map editor context which manages map editor state throughout the
 * game session.
 */
public class MapEditorContext implements MapEditorStorage {

  /** Singleton instance of the MapEditorContext. */
  private static final MapEditorContext INSTANCE = new MapEditorContext();

  /**
   * Retrieves the singleton instance of MapEditorContext.
   *
   * @return the singleton instance of MapEditorContext
   */
  public static MapEditorContext getInstance() {
    return INSTANCE;
  }

  private GameMap d_map;

  /** Private constructor to prevent external instantiation. */
  private MapEditorContext() {
    super();
    this.d_map = new GameMap();
  }

  /**
   * Returns the map
   *
   * @return map
   */
  public GameMap getMap() {
    return d_map;
  }

  /**
   * Sets the map
   *
   * @param p_map map
   */
  public void setMap(GameMap p_map) {
    this.d_map = p_map;
  }
}
