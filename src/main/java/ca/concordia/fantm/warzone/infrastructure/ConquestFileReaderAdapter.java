package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.exceptions.MapStorageException;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.domain.GameMap;

/** Represents an Adapter class for a Conquest File Map Reader */
public class ConquestFileReaderAdapter implements MapStorage {

  /** ConquestFileMapReader instance */
  private final ConquestFileMapReader d_conquestFileMapReader;

  /** Constructs an instance of {@link ConquestFileReaderAdapter} */
  public ConquestFileReaderAdapter() {
    this(new ConquestFileMapReader());
  }

  /**
   * Constructs an instance of {@link ConquestFileReaderAdapter} with a ConquestFileMapReader
   * instance
   *
   * @param p_ConquestFileMapReader an instance of {@link ConquestFileMapReader}
   */
  public ConquestFileReaderAdapter(ConquestFileMapReader p_ConquestFileMapReader) {
    d_conquestFileMapReader = p_ConquestFileMapReader;
  }

  /**
   * Loads a game map from a file in the Conquest format.
   *
   * @param p_filename The name of the file containing the map data.
   * @return The a {@link GameMap} object representing the loaded map.
   * @throws MapStorageException if there is an error loading the map data.
   */
  @Override
  public GameMap load(String p_filename) throws MapStorageException {
    return d_conquestFileMapReader.loadMap(p_filename);
  }

  /**
   * Saves a game map to a file in the Conquest format.
   *
   * @param p_filename The name of the file to save the map data to.
   * @throws MapStorageException if there is an error saving the map data.
   */
  @Override
  public void save(String p_filename) throws MapStorageException {
    d_conquestFileMapReader.saveMap(p_filename);
  }
}
