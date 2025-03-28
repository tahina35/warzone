package ca.concordia.fantm.warzone.application.storage;

import ca.concordia.fantm.warzone.application.exceptions.MapStorageException;
import ca.concordia.fantm.warzone.application.exceptions.NoSuchMapException;
import ca.concordia.fantm.warzone.domain.GameMap;

/** Interface for loading and saving game maps. */
public interface MapStorage {

  /**
   * Loads a game map from the specified file.
   *
   * @param p_filename The name of the file containing the map data.
   * @return The loaded {@link GameMap}.
   * @throws MapStorageException If an error occurs while loading the map.
   * @throws NoSuchMapException If the specified map was not found.
   */
  GameMap load(String p_filename) throws MapStorageException, NoSuchMapException;

  /**
   * Saves the current game map to the specified file.
   *
   * @param p_filename The name of the file to save the map data to.
   * @throws MapStorageException If an error occurs while saving the map.
   */
  void save(String p_filename) throws MapStorageException;
}
