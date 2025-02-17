package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.application.utils.Resources;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.service.DominationMapSerializer;
import ca.concordia.fantm.warzone.domain.service.MapSerializationException;
import ca.concordia.fantm.warzone.domain.service.MapSerializer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Implementation of {@link MapStorage} that loads a game map from a file in the Domination format.
 */
public class DominationFileMapStorage implements MapStorage {

  private final MapSerializer d_mapSerializer;

  /** Constructs an instance of {@link DominationFileMapStorage} */
  public DominationFileMapStorage() {
    this(new DominationMapSerializer());
  }

  /**
   * Constructs an instance of {@link DominationFileMapStorage}
   *
   * @param l_mapSerializer an instance of {@link MapSerializer}
   */
  public DominationFileMapStorage(MapSerializer l_mapSerializer) {
    d_mapSerializer = l_mapSerializer;
  }

  /**
   * Loads a game map from the specified file.
   *
   * @param p_fileName the name of the map to load.
   * @return The loaded {@link GameMap}.
   * @throws MapStorageException If an error occurs while loading the map.
   */
  @Override
  public GameMap load(String p_fileName) throws MapStorageException {
    try {
      Path l_filePath =
          Paths.get(
              System.getProperty("user.home"),
              Resources.MAPS_BASE_FOLDER,
              p_fileName + Resources.MAP_FILE_EXTENSION);
      Files.createDirectories(
          l_filePath.getParent()); // Ensure the directory exists before attempting to read the file
      String l_mapContent = Files.readString(l_filePath, StandardCharsets.UTF_8);
      return d_mapSerializer.deserialize(l_mapContent);
    } catch (MapSerializationException mapSerializationException) {
      throw new MapStorageException(
          "Invalid map file: '"
              + p_fileName
              + Resources.MAP_FILE_EXTENSION
              + "'. "
              + mapSerializationException.getMessage());
    } catch (NoSuchFileException p_exception) {
      return new GameMap();
    } catch (IOException p_exception) {
      throw new MapStorageException(
          "The map '"
              + p_fileName
              + Resources.MAP_FILE_EXTENSION
              + "' is invalid. cause : "
              + p_exception.getMessage());
    }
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
