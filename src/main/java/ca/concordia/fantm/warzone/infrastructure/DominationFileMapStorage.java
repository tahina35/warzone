package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.application.storage.NoSuchMapException;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import ca.concordia.fantm.warzone.domain.exceptions.MapSerializationException;
import ca.concordia.fantm.warzone.domain.service.DominationMapSerializer;
import ca.concordia.fantm.warzone.domain.service.MapSerializer;
import ca.concordia.fantm.warzone.domain.service.ValidateMapService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
  private final ValidateMapService d_validateMapService;

  /** Constructs an instance of {@link DominationFileMapStorage} */
  public DominationFileMapStorage() {
    this(new DominationMapSerializer(), MapEditorContext.getInstance(), new ValidateMapService());
  }

  /**
   * Constructs an instance of {@link DominationFileMapStorage}
   *
   * @param p_mapSerializer an instance of {@link MapSerializer}
   * @param p_mapEditorContext an instance of {@link MapEditorContext}
   * @param p_validateMapService an instance of {@link ValidateMapService}
   */
  public DominationFileMapStorage(
      MapSerializer p_mapSerializer,
      MapEditorContext p_mapEditorContext,
      ValidateMapService p_validateMapService) {
    d_mapSerializer = p_mapSerializer;
    d_mapEditorContext = p_mapEditorContext;
    d_validateMapService = p_validateMapService;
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
    try {
      Path l_filePath = Paths.get(System.getProperty("user.home"), MAPS_BASE_FOLDER, p_fileName);
      // Ensure the directory exists before attempting to read the file.
      Files.createDirectories(l_filePath.getParent());

      String l_mapContent = Files.readString(l_filePath, StandardCharsets.UTF_8);
      GameMap l_map = d_mapSerializer.deserialize(l_mapContent);
      d_validateMapService.validate(l_map);

      return l_map;
    } catch (MapSerializationException l_exception) {
      throw new MapStorageException(
          "Map file '"
              + p_fileName
              + "' appears to be corrupted or in an invalid format. "
              + "Error details: "
              + l_exception.getMessage());
    } catch (NoSuchFileException l_exception) {
      throw new NoSuchMapException("Map file '" + p_fileName + "' not found.");
    } catch (InvalidMapException l_exception) {
      throw new MapStorageException(l_exception.getMessage());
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
    try {
      GameMap l_map = d_mapEditorContext.getMap();
      d_validateMapService.validate(l_map);
      String l_mapContent = "";

      Path l_filePath = Paths.get(System.getProperty("user.home"), MAPS_BASE_FOLDER, p_fileName);
      l_mapContent = d_mapSerializer.serialize(l_map);
      // Ensure the directory exists before attempting to read/write the file.
      Files.createDirectories(l_filePath.getParent());

      if (Files.exists(l_filePath)) {
        List<String> l_originalMap = Files.readAllLines(l_filePath);
        List<String> l_editedMap = Arrays.asList(l_mapContent.split("\n"));
        l_mapContent = updateMap(l_originalMap, l_editedMap);
      } else {
        Files.createFile(l_filePath);
      }

      Files.writeString(l_filePath, l_mapContent, StandardCharsets.UTF_8);

    } catch (InvalidMapException l_exception) {
      throw new MapStorageException(l_exception.getMessage());
    } catch (IOException l_exception) {
      throw new MapStorageException(
          "An error occurred while saving the map '"
              + p_fileName
              + "'. "
              + "Error details: "
              + l_exception.getMessage());
    }
  }

  /**
   * Updates the map by merging the content of the old map and the edited map.
   *
   * @param l_oldMap a list of strings representing the old map.
   * @param l_editedMap a list of strings representing the edited map.
   * @return a string representing the updated map content.
   */
  private String updateMap(List<String> l_oldMap, List<String> l_editedMap) {
    String l_currentSection = "";
    Map<String, List<String>> l_mapElements = groupMapElementsBySections(l_editedMap);
    int l_index = 0;
    while (l_index < l_oldMap.size()) {
      if (l_mapElements.containsKey(l_oldMap.get(l_index))) {
        l_currentSection = l_oldMap.get(l_index);
        l_index++;
        while (l_index < l_oldMap.size()
            && !l_oldMap.get(l_index).isBlank()
            && !l_oldMap
                .get(l_index)
                .startsWith(
                    ";")) { // remove old elements for each section header (continents, countries,
          // borders)
          l_oldMap.remove(l_index);
        }
        l_oldMap.addAll(l_index, l_mapElements.get(l_currentSection)); // add updated map elements
        l_index += l_mapElements.get(l_currentSection).size();
      }
      l_index++;
    }
    return String.join("\n", l_oldMap);
  }

  /**
   * Categorizes map file items into their respective sections. Takes a list of strings representing
   * lines from a map file and organizes them into a map where keys are section headers (continents,
   * countries, borders) and values are lists of the lines belonging to each section.
   *
   * @param l_MapContent the list of strings representing individual lines from the map file.
   * @return a {@link Map} where keys are section headers and values are lists of lines in each
   *     section
   */
  private Map<String, List<String>> groupMapElementsBySections(List<String> l_MapContent) {
    Map<String, List<String>> l_parsedMap = new HashMap<>();
    String l_currentSection = "";

    int index = 0;
    while (l_MapContent.size() > index) {
      if (l_MapContent.get(index).startsWith("[") && l_MapContent.get(index).endsWith("]")) {
        l_currentSection = l_MapContent.get(index);
        List<String> l_mapItems = new ArrayList<>();
        l_parsedMap.put(l_currentSection, l_mapItems);
        index++;
        while (l_MapContent.size() > index
            && !l_MapContent.get(index).isBlank()
            && !l_MapContent.get(index).startsWith(";")) {
          l_mapItems.add(l_MapContent.get(index));
          index++;
        }
      } else if (l_MapContent.get(index).isBlank()) {
        index++;
      }
    }

    return l_parsedMap;
  }
}
