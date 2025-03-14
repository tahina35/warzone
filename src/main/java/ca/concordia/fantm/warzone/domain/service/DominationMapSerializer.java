package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.MapSerializationException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Implementation of {@link MapSerializer} that deserialize a game map from a file in the Domination
 * format.
 */
public class DominationMapSerializer implements MapSerializer {

  /** Constructs an instance of {@link DominationMapSerializer} */
  public DominationMapSerializer() {}

  /**
   * Serializes a GameMap object into a string representation.
   *
   * @param p_gameMap the GameMap object to serialize.
   * @return a string representation of the GameMap.
   */
  @Override
  public String serialize(GameMap p_gameMap) {
    StringBuilder l_mapContent = new StringBuilder();
    Map<Integer, Continent> l_continents = new LinkedHashMap<>();
    Map<Integer, Country> l_countries = new LinkedHashMap<>();
    int l_continentIndex = 1;
    int l_countryIndex = 1;

    // add continents
    l_mapContent.append("[continents]");
    for (Continent l_continent : p_gameMap.getContinents()) {
      l_continents.put(l_continentIndex, l_continent);
      l_mapContent
          .append("\n")
          .append(l_continent.getName())
          .append(" ")
          .append(l_continent.getReinforcementValue());
      l_continentIndex++;
    }

    // add countries
    l_mapContent.append("\n\n").append("[countries]");
    for (Map.Entry<Integer, Continent> l_continent : l_continents.entrySet()) {
      for (Country l_country : l_continent.getValue().getCountries()) {
        l_countries.put(l_countryIndex, l_country);
        l_mapContent
            .append("\n")
            .append(l_countryIndex)
            .append(" ")
            .append(l_country.getName())
            .append(" ")
            .append(l_continent.getKey());
        l_countryIndex++;
      }
    }

    // add borders
    l_mapContent.append("\n\n").append("[borders]");
    for (Map.Entry<Integer, Country> l_country : l_countries.entrySet()) {
      l_mapContent.append("\n").append(l_country.getKey());
      for (Country l_neighbor : l_country.getValue().getNeighbors()) {
        for (Map.Entry<Integer, Country> l_searchCountry : l_countries.entrySet()) {
          if (l_searchCountry.getValue().equals(l_neighbor)) {
            l_mapContent.append(" ").append(l_searchCountry.getKey());
            break;
          }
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
    Map<Integer, Continent> l_continents = new LinkedHashMap<>();
    Map<Integer, Country> l_countries = new LinkedHashMap<>();
    int l_continentIndex = 1;
    int l_countryIndex = 1;

    String l_currentSection = "[metadata]";
    int l_lineIndex = 1; // current line index in the string

    while (l_scanner.hasNextLine()) {
      String l_line = l_scanner.nextLine().trim();

      if (l_line.startsWith(";")) {
        l_lineIndex++;
        continue; // ignore comments
      }

      if (l_currentSection.isEmpty() && l_line.isBlank()
          || l_currentSection.equals("[metadata]") && l_line.isBlank()) {
        l_lineIndex++;
        continue;
      }

      if (l_line.startsWith("[") && l_line.endsWith("]")) {
        l_currentSection = l_line; // Identify section header
        l_lineIndex++;
        continue;
      }

      // we are in one of the sections [continents], [countries], [borders], or [files] but l_line
      // is blank
      if (!l_currentSection.equals("[metadata]") && l_line.isBlank()) {
        l_currentSection = "";
        l_lineIndex++;
        continue;
      }

      String[] l_values = l_line.split("\\s+");

      try {
        switch (l_currentSection) {
          case "[continents]":
            parseContinents(l_map, l_continents, l_continentIndex, l_lineIndex, l_values);
            l_continentIndex++;
            l_lineIndex++;
            break;

          case "[countries]":
            parseCountry(l_continents, l_countries, l_countryIndex, l_lineIndex, l_values);
            l_countryIndex++;
            l_lineIndex++;
            break;

          case "[borders]":
            parseBorders(l_countries, l_lineIndex, l_values);
            l_lineIndex++;
            break;

          case "[files]":
            parseFilesEntry(l_lineIndex, l_values);
            l_lineIndex++;
            break;

          case "[metadata]":
            parseMetadata(l_lineIndex, l_line, l_values);
            l_lineIndex++;
            break;

          default:
            String l_unexpectedCharacters =
                (l_line.length() > 10) ? l_line.substring(0, 10) + "..." : l_line;
            throw constructMapSerializationException(
                l_lineIndex, "Unexpected characters '" + l_unexpectedCharacters + "'");
        }
      } catch (NumberFormatException p_numberFormatException) {
        throw constructMapSerializationException(l_lineIndex, "Unexpected characters");
      }
    }

    l_scanner.close();
    return l_map;
  }

  /**
   * Parses a continent entry and adds it to the map.
   *
   * @param p_map the game map.
   * @param p_continents map of continents.
   * @param p_continentIndex ID of the continent.
   * @param p_currentLineIndex current line index where the scanner is reading.
   * @param p_values array of strings containing the attribute values of a continent.
   * @throws MapSerializationException if the string format is not valid for a continent entry.
   */
  private void parseContinents(
      GameMap p_map,
      Map<Integer, Continent> p_continents,
      int p_continentIndex,
      int p_currentLineIndex,
      String[] p_values)
      throws MapSerializationException, NumberFormatException {

    try {
      String l_name = p_values[0];
      int l_value = Integer.parseInt(p_values[1]);
      String l_color = (p_values.length > 2) ? p_values[2] : "";
      Continent l_continent = new Continent(l_name, l_value);
      p_continents.put(p_continentIndex, l_continent);
      p_map.addContinent(l_continent);
    } catch (ArrayIndexOutOfBoundsException p_arrayIndexOutOfBoundsException) {
      throw constructMapSerializationException(p_currentLineIndex, "Missing value(s)");
    }

    if (p_values.length > 3) {
      String l_unexpectedCharacters =
          (p_values[3].length() > 10) ? p_values[3].substring(0, 10) + "..." : p_values[3];
      throw constructMapSerializationException(
          p_currentLineIndex, "Unexpected value '" + l_unexpectedCharacters + "'");
    }
  }

  /**
   * Parses a country entry and adds it to the map.
   *
   * @param p_continents map of continents.
   * @param p_countries map of countries.
   * @param p_countryIndex ID of the country.
   * @param p_currentLineIndex current line index where the scanner is reading.
   * @param p_values array of strings containing the attribute values of a country.
   * @throws MapSerializationException if the string format is not valid for a country entry.
   * @throws NumberFormatException if a number value is expected but a string is given.
   */
  private void parseCountry(
      Map<Integer, Continent> p_continents,
      Map<Integer, Country> p_countries,
      int p_countryIndex,
      int p_currentLineIndex,
      String[] p_values)
      throws MapSerializationException, NumberFormatException {

    try {
      int l_id = Integer.parseInt(p_values[0]);
      if (p_countryIndex != l_id) { // country ID is not in numerical order
        throw constructMapSerializationException(p_currentLineIndex, "Invalid country index");
      }

      String l_name = p_values[1];
      int l_continentId = Integer.parseInt(p_values[2]);
      int l_XCoord = (p_values.length > 3) ? Integer.parseInt(p_values[3]) : -1;
      int l_YCoord = (p_values.length > 4) ? Integer.parseInt(p_values[4]) : -1;
      Country l_country = new Country(l_name);
      p_countries.put(l_id, l_country);
      Continent l_continent = p_continents.get(l_continentId);

      if (l_continent == null) {
        throw constructMapSerializationException(
            p_currentLineIndex, "Continent with ID " + l_continentId + " does not exist");
      }
      l_country.setContinent(l_continent);
      l_continent.addCountry(l_country);
    } catch (ArrayIndexOutOfBoundsException p_arrayIndexOutOfBoundsException) {
      throw constructMapSerializationException(p_currentLineIndex, "Missing value(s)");
    }

    if (p_values.length > 5) {
      String l_unexpectedCharacters =
          (p_values[5].length() > 10) ? p_values[5].substring(0, 10) + "..." : p_values[5];
      throw constructMapSerializationException(
          p_currentLineIndex, "Unexpected value '" + l_unexpectedCharacters + "'");
    }
  }

  /**
   * Parses a country neighbors entry and adds it to the map.
   *
   * @param p_currentLineIndex current line index where the scanner is reading.
   * @param p_values array of strings representing the borders of a country.
   * @throws MapSerializationException if the string format is not valid for a border entry.
   */
  private void parseBorders(
      Map<Integer, Country> p_countries, int p_currentLineIndex, String[] p_values)
      throws MapSerializationException, NumberFormatException {

    if (p_values.length >= 2) {
      int l_countryId = Integer.parseInt(p_values[0]);
      Country l_country = p_countries.get(l_countryId);
      if (l_country == null) {
        throw constructMapSerializationException(
            p_currentLineIndex, "Country with ID '" + l_countryId + "' does not exist");
      }
      for (int i = 1; i < p_values.length; i++) { // add neighbors
        int l_neighborID = Integer.parseInt(p_values[i]);
        Country l_neighbor = p_countries.get(l_neighborID);
        if (l_neighbor == null) {
          throw constructMapSerializationException(
              p_currentLineIndex, "Country with ID '" + l_neighborID + "' does not exist");
        }
        try {
          l_country.addNeighbor(l_neighbor);
        } catch (IllegalArgumentException p_illegalArgumentException) {
          throw constructMapSerializationException(
              p_currentLineIndex,
              "Illegal value '" + l_neighborID + "'. " + p_illegalArgumentException.getMessage());
        }
      }
    } else {
      throw constructMapSerializationException(
          p_currentLineIndex, "Expected 2 or more values but found " + p_values.length);
    }
  }

  /**
   * Parses a file entry.
   *
   * @param p_currentLineIndex current line index where the scanner is reading.
   * @param p_values array of strings representing a file values.
   * @throws MapSerializationException if the string format is not valid for a file entry.
   */
  private void parseFilesEntry(int p_currentLineIndex, String[] p_values)
      throws MapSerializationException {

    String l_picture = "", l_mapImageName = "", l_card = "", l_preview = "";
    if (p_values.length == 2) {
      switch (p_values[0]) {
        case "pic":
          l_picture = p_values[1];
          break;
        case "map":
          l_mapImageName = p_values[1];
          break;
        case "crd":
          l_card = p_values[1];
          break;
        case "prv":
          l_preview = p_values[1];
          break;
        default:
          String l_unexpectedCharacters =
              (p_values[0].length() > 10) ? p_values[0].substring(0, 10) + "..." : p_values[0];
          throw constructMapSerializationException(
              p_currentLineIndex, "Unexpected characters '" + l_unexpectedCharacters + "'");
      }

    } else {
      throw constructMapSerializationException(
          p_currentLineIndex, "Expected 2 values but found " + p_values.length);
    }
  }

  /**
   * Parse metadata lines.
   *
   * @param p_currentLineIndex current line index where the scanner is reading.
   * @param p_line string representing the current line.
   * @param p_values array of strings representing a file values.
   * @throws MapSerializationException if the string format is not valid for a file entry.
   */
  private void parseMetadata(int p_currentLineIndex, String p_line, String[] p_values)
      throws MapSerializationException, NumberFormatException {

    if (p_line.equals("test")) return; // ignoring line 'test'

    if (p_values.length == 1) {
      if (p_values[0].equals("name")
          || p_values[0].equals("ver")
          || p_values[0].equals("circle")) // valid attribute but no assigned value
      return;
      else { // invalid attribute, unexpected characters
        String l_unexpectedCharacters =
            (p_values[0].length() > 10) ? p_values[0].substring(0, 10) + "..." : p_values[0];
        throw constructMapSerializationException(
            p_currentLineIndex, "Unexpected characters '" + l_unexpectedCharacters + "'");
      }
    } else if (p_values.length != 2) {
      throw constructMapSerializationException(
          p_currentLineIndex, "Expected 2 values but found " + p_values.length);
    }

    switch (p_values[0]) {
      case "name":
        String l_name = p_values[1];
        break;
      case "ver":
        String l_version = p_values[1];
        break;
      case "circle":
        int l_circle = Integer.parseInt(p_values[1]);
        break;
      default:
        String l_unexpectedCharacters =
            (p_line.length() > 10) ? p_line.substring(0, 10) + "..." : p_line;
        throw constructMapSerializationException(
            p_currentLineIndex, "Unexpected characters '" + l_unexpectedCharacters + "'");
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
