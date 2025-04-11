package ca.concordia.fantm.warzone.domain.service.mapSerializer;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.MapSerializationException;
import java.util.List;
import java.util.Scanner;

/**
 * Implementation of {@link MapSerializer} that deserialize a game map from a file in the Conquest
 * format.
 */
public class ConquestMapSerializer implements MapSerializer {

    /** Constructs an instance of {@link ConquestMapSerializer} */
    public ConquestMapSerializer(){}

    /**
     * Serializes a GameMap object into a string representation.
     *
     * @param p_gameMap the GameMap object to serialize.
     * @return a string representation of the GameMap.
     */
    @Override
    public String serialize(GameMap p_gameMap) {
        StringBuilder l_mapContent = new StringBuilder();

        //add metadata
        l_mapContent.append("[Map]")
                .append("\n");

        // add continents
        l_mapContent.append("\n").append("[Continents]");
        for (Continent l_continent : p_gameMap.getContinents()) {
            l_mapContent
                    .append("\n")
                    .append(l_continent.getName())
                    .append("=")
                    .append(l_continent.getReinforcementValue());
        }

        // add territories
        l_mapContent.append("\n\n").append("[Territories]");
        for (Continent l_continent : p_gameMap.getContinents()) {
            for (Country l_country : l_continent.getCountries()) {
                l_mapContent
                        .append("\n")
                        .append(l_country.getName())
                        .append(",,,")
                        .append(l_continent.getContinentName());
                for(Country l_neighbor : l_country.getNeighbors()) {
                    l_mapContent
                            .append(",")
                            .append(l_neighbor.getName());
                }
            }
        }

        return l_mapContent.toString();
    }

    /**
     * Deserializes a string representation of a domination map into a GameMap object.
     *
     * @param p_mapContent the string content of the map file.
     * @return a GameMap object representing the map.
     * @throws MapSerializationException if the string representing the map content is invalid.
     */
    @Override
    public GameMap deserialize(String p_mapContent) throws MapSerializationException {
        GameMap l_map = new GameMap();
        Scanner l_scanner = new Scanner(p_mapContent);
        String l_currentSection = "";
        int l_lineIndex = 1;

        while (l_scanner.hasNextLine()) {
            String l_line = l_scanner.nextLine().trim();

            if (l_line.startsWith(";")) {
                l_lineIndex++;
                continue; // ignore comments
            }

            if (l_line.startsWith("[") && l_line.endsWith("]")) {
                l_currentSection = l_line; // Identify section header
                l_lineIndex++;
                continue;
            }

            if (l_currentSection.isEmpty() && l_line.isBlank()) {
                l_lineIndex++;
                continue;
            }

            if (!l_currentSection.isEmpty() && l_line.isBlank()) {
                l_currentSection = "";
                l_lineIndex++;
                continue;
            }

            switch (l_currentSection) {

                case "[Map]":
                    parseMetadata(l_lineIndex, l_line);
                    l_lineIndex++;
                    break;

                case "[Continents]":
                    parseContinents(l_map, l_lineIndex, l_line);
                    l_lineIndex++;
                    break;

                case "[Territories]":
                    parseCountry(l_map, l_lineIndex, l_line);
                    l_lineIndex++;
                    break;

                default:
                    String l_unexpectedCharacters =
                            (l_line.length() > 10) ? l_line.substring(0, 10) + "..." : l_line;
                    throw constructMapSerializationException(
                            l_lineIndex, "Unexpected characters '" + l_unexpectedCharacters + "'");
            }
        }

        return l_map;
    }

    /**
     * Parse metadata lines.
     *
     * @param p_lineIndex current line index where the scanner is reading.
     * @param p_line string representing the current line.
     * @throws MapSerializationException if the string format is not valid for a Map entry.
     */
    private void parseMetadata(int p_lineIndex, String p_line) throws MapSerializationException {
        List<String> l_validFileAttributes = List.of("image", "wrap", "scroll", "author", "warn");
        String[] l_values = p_line.split("=");

        if(!l_validFileAttributes.contains(l_values[0])) {
            String l_unexpectedCharacters =
                    (l_values[0].length() > 10) ? l_values[0].substring(0, 10) + "..." : l_values[0];
            throw constructMapSerializationException(
                    p_lineIndex, "Unexpected characters '" + l_unexpectedCharacters + "'");
        }
    }

    /**
     * Parses a continent entry and adds it to the map.
     *
     * @param p_map the game map.
     * @param p_lineIndex current line index where the scanner is reading.
     * @param p_line string representing the current line.
     * @throws MapSerializationException if the string format is not valid for a continent entry.
     */
    private void parseContinents(GameMap p_map, int p_lineIndex, String p_line) throws MapSerializationException {
        String[] l_values = p_line.split("=");

        try {
            String l_continentName = l_values[0];
            int l_bonusValue = Integer.parseInt(l_values[1]);
            Continent l_continent = new Continent(l_continentName, l_bonusValue);
            p_map.addContinent(l_continent);
        } catch (ArrayIndexOutOfBoundsException p_arrayIndexOutOfBoundsException) {
            throw constructMapSerializationException(p_lineIndex, "Missing value(s)");
        }

        if (l_values.length > 3) {
            String l_unexpectedCharacters =
                    (l_values[3].length() > 10) ? l_values[3].substring(0, 10) + "..." : l_values[3];
            throw constructMapSerializationException(
                    p_lineIndex, "Unexpected value '" + l_unexpectedCharacters + "'");
        }
    }

    /**
     * Parses a territory entry. Adds a country and all its neighbors to the game map.
     *
     * @param p_map the game map.
     * @param p_lineIndex current line index where the scanner is reading.
     * @param p_line string representing the current line.
     */
    private void parseCountry(GameMap p_map, int p_lineIndex, String p_line) throws MapSerializationException {
        String[] l_values = p_line.split(",");

        if(l_values.length < 4) {
            throw constructMapSerializationException(p_lineIndex, "Missing value(s)");
        }

        String l_countryName = l_values[0];
        String l_continentName = l_values[3];
        Country l_country = new Country(l_countryName);
        Continent l_continent = p_map.getContinent(l_continentName);

        if(l_continent == null) {
            throw constructMapSerializationException(p_lineIndex, "Continent '" + l_continentName + "' does not exist");
        }

        l_country.setContinent(l_continent);
        l_continent.addCountry(l_country);

        //adding neighbors
        for(int i = 4; i < l_values.length; i++) {
            String l_neighborName = l_values[i];
            Country l_neighbor = p_map.getCountry(l_neighborName);

            if(l_neighbor == null) {
                l_neighbor = new Country(l_neighborName);
            }

            l_country.addNeighbor(l_neighbor);
        }

    }

    /**
     * Creates a {@link MapSerializationException} with the given error cause.
     *
     * @param p_lineIndex current line index where the scanner is reading.
     * @param p_errorCause a message that explains the cause of the error.
     * @return an instance of {@link MapSerializationException}.
     */
    private MapSerializationException constructMapSerializationException(
            int p_lineIndex, String p_errorCause) {

        return new MapSerializationException(p_errorCause + " at line " + p_lineIndex + ".");
    }
}
