package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.application.storage.NoSuchMapException;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.service.DominationMapSerializer;
import ca.concordia.fantm.warzone.domain.service.MapSerializationException;
import ca.concordia.fantm.warzone.domain.service.MapSerializer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.Scanner;

/**
 * Implementation of {@link MapStorage} that loads a game map from a file in the Domination format.
 */
public class DominationFileMapStorage implements MapStorage {

  /**
   * String representing the path to access the maps in the game. This is a relative path from the
   * user's home directory.
   */
  public static final String MAPS_BASE_FOLDER = "FANTM/Warzone/";

  private final MapSerializer d_mapSerializer;
  private final MapEditorContext d_mapEditorContext;

  /** Constructs an instance of {@link DominationFileMapStorage} */
  public DominationFileMapStorage() {
    this(new DominationMapSerializer(), MapEditorContext.getInstance());
  }

  /**
   * Constructs an instance of {@link DominationFileMapStorage}
   *
   * @param p_mapSerializer an instance of {@link MapSerializer}
   * @param p_mapEditorContext an instance of {@link MapEditorContext}
   */
  public DominationFileMapStorage(MapSerializer p_mapSerializer, MapEditorContext p_mapEditorContext) {
    d_mapSerializer = p_mapSerializer;
    d_mapEditorContext = p_mapEditorContext;
  }

  /**
   * Loads a game map from the specified file.
   *
   * @param p_fileName the name of the map to load.
   * @return The loaded {@link GameMap}.
   * @throws MapStorageException If an error occurs while loading the map.
   * @throws NoSuchMapException If the specified map was not found.
   */
  @Override
  public GameMap load(String p_fileName) throws MapStorageException, NoSuchMapException {
    Path l_filePath = Paths.get(System.getProperty("user.home"), MAPS_BASE_FOLDER, p_fileName);

    try {
      // Ensure the directory exists before attempting to read the file.
      Files.createDirectories(l_filePath.getParent());

      String l_mapContent = Files.readString(l_filePath, StandardCharsets.UTF_8);
      return d_mapSerializer.deserialize(l_mapContent);
    } catch (MapSerializationException l_exception) {
      throw new MapStorageException(
          "Map file '"
              + p_fileName
              + "' appears to be corrupted or in an invalid format. "
              + "Error details: "
              + l_exception.getMessage());
    } catch (NoSuchFileException l_exception) {
      throw new NoSuchMapException("Map file '" + p_fileName + "' not found.");
    } catch (IOException l_exception) {
      throw new MapStorageException(
          "An error occurred while loading the map '"
              + p_fileName
              + "'. "
              + "Error details: "
              + l_exception.getMessage());
    }
  }

  /**
   * Saves the game map to the specified file.
   *
   * @param p_fileName The name of the file to save the map data to.
   * @throws MapStorageException If an error occurs while saving the map.
   */
  @Override
  public void save(String p_fileName) throws MapStorageException {
    Path l_filePath = Paths.get(System.getProperty("user.home"), MAPS_BASE_FOLDER, p_fileName);
    String l_mapContent = d_mapSerializer.serialize(d_mapEditorContext.getMap());
    try {
      // Ensure the directory exists before attempting to read/write the file.
      Files.createDirectories(l_filePath.getParent());

      if (Files.exists(l_filePath)) {
        StringBuilder l_stringBuilder = new StringBuilder();
        Scanner scanner = new Scanner(l_filePath);
        while (scanner.hasNextLine()) {
          String l_line = scanner.nextLine().trim();
          if(l_line.startsWith("[")  && l_line.endsWith("]")) {
            break;
          }

          l_stringBuilder.append(l_line)
                  .append("\n");
        }
        scanner.close();

        String l_metadata = l_stringBuilder.toString();
        l_mapContent = l_metadata.concat(l_mapContent);
      } else {
        Files.createFile(l_filePath);
      }

      Files.writeString(l_filePath, l_mapContent, StandardCharsets.UTF_8);

    } catch (IOException l_exception) {
      throw new MapStorageException(
              "An error occurred while saving the map '"
                      + p_fileName
                      + "'. "
                      + "Error details: "
                      + l_exception.getMessage());
    }
  }
}
