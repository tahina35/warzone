package ca.concordia.fantm.warzone.domain.contract;

import ca.concordia.fantm.warzone.domain.GameMap;

/**
 * An interface for managing the storage of a game map in the map editor. It provides methods to
 * retrieve and update the current game map.
 */
public interface MapEditorStorage {

  /**
   * Returns the current game map.
   *
   * @return the current game map
   */
  GameMap getMap();

  /**
   * Sets the game map.
   *
   * @param p_map the map to set
   */
  void setMap(GameMap p_map);
}
