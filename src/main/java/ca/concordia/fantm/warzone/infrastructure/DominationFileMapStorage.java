package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.domain.GameMap;

/**
 * Implementation of {@link MapStorage} that loads a game map from a file in the Domination format.
 */
public class DominationFileMapStorage implements MapStorage {

  /** Constructs an instance of {@link DominationFileMapStorage} */
  public DominationFileMapStorage() {}

  /**
   * Loads a game map from the specified file.
   *
   * @param p_filename The name of the file containing the map data.
   * @return The loaded {@link GameMap}.
   * @throws MapStorageException If an error occurs while loading the map.
   */
  @Override
  public GameMap load(String p_filename) throws MapStorageException {
    return new GameMap(); // TODO: Implement file loading logic
  }

  /**
   * Saves the game map to the specified file.
   *
   * @param p_filename The name of the file to save the map data to.
   * @throws MapStorageException If an error occurs while saving the map.
   */
  @Override
  public void save(String p_filename) throws MapStorageException {
    // TODO: Implement file saving logic
  }
}
