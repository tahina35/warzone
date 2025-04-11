package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.exceptions.MapStorageException;
import ca.concordia.fantm.warzone.application.exceptions.NoSuchMapException;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.MapSerializationException;
import ca.concordia.fantm.warzone.domain.service.mapSerializer.ConquestMapSerializer;
import ca.concordia.fantm.warzone.domain.service.mapSerializer.MapSerializer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Represents a Map File reader class that saves/loads a game map from a file in the Conquest format.
 */
public class ConquestFileMapReader {

    /**
     * String representing the path to access the maps in the game. This is a relative path from the
     * user's home directory.
     */
    public static final String MAPS_BASE_FOLDER = "FANTM/Warzone/maps";

    private final MapSerializer d_mapSerializer;
    private final MapEditorContext d_mapEditorContext;

    /** Constructs an instance of {@link ConquestFileMapReader} */
    public ConquestFileMapReader() {
        this(new ConquestMapSerializer(), MapEditorContext.getInstance());
    }

    /**
     * Constructs an instance of {@link ConquestFileMapReader}
     *
     * @param p_mapSerializer an instance of {@link MapSerializer}
     * @param p_mapEditorContext an instance of {@link MapEditorContext}
     */
    public ConquestFileMapReader(
            MapSerializer p_mapSerializer, MapEditorContext p_mapEditorContext) {
        d_mapSerializer = p_mapSerializer;
        d_mapEditorContext = p_mapEditorContext;
    }

    /**
     * Loads a game map from the specified conquest map file.
     *
     * @param p_fileName the name of the map to load.
     * @return The loaded {@link GameMap}.
     * @throws MapStorageException If an error occurs while loading the map.
     * @throws NoSuchMapException If the specified map was not found.
     */
    public GameMap loadMap(String p_fileName) throws MapStorageException {
        try {
            Path l_filePath = Paths.get(System.getProperty("user.home"), MAPS_BASE_FOLDER, p_fileName);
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
     * Saves the game map to the specified Conquest Map file.
     *
     * @param p_fileName The name of the file to save the map data to.
     * @throws MapStorageException If an error occurs while saving the map.
     */
    public void saveMap(String p_fileName) throws MapStorageException {
        try {
            GameMap l_map = d_mapEditorContext.getMap();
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
