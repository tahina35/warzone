package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.MapEditorException;

/**
 * Service class for editing the game map, including adding and removing continents, countries, and
 * neighbors.
 */
public class MapEditorService {

  /** The map editor context containing the current game map. */
  private final MapEditorContext d_mapEditorContext;

  /** Constructs a new MapEditorService instance using the singleton MapEditorContext. */
  public MapEditorService() {
    this.d_mapEditorContext = MapEditorContext.getInstance(); // Always use the singleton instance
  }

  /**
   * Constructs a new {@code MapEditorService} instance with the specified {@code MapEditorContext}.
   * This allows for dependency injection, making it easier to test and manage different map
   * contexts.
   *
   * @param p_mapEditorContext the {@code MapEditorContext} instance to be used by this service.
   */
  public MapEditorService(MapEditorContext p_mapEditorContext) {
    this.d_mapEditorContext = p_mapEditorContext;
  }

  /**
   * Adds a continent to the game map.
   *
   * @param p_name The name of the continent.
   * @param p_reinforcementBonus The reinforcement bonus value of the continent.
   * @throws MapEditorException if the continent already exists.
   */
  public void addContinent(String p_name, int p_reinforcementBonus) throws MapEditorException {
    GameMap l_gameMap = d_mapEditorContext.getMap();

    if (l_gameMap.getContinent(p_name) != null) {
      throw new MapEditorException(
          "A continent with the name '"
              + p_name
              + "' already exists. Please choose a unique name for the new continent.");
    }

    Continent l_continent = new Continent(p_name, p_reinforcementBonus);
    l_gameMap.addContinent(l_continent);
  }

  /**
   * Removes a continent and all its associated countries from the game map.
   *
   * @param p_name The name of the continent to be removed.
   * @throws MapEditorException if the continent does not exist.
   */
  public void removeContinent(String p_name) throws MapEditorException {
    GameMap l_gameMap = d_mapEditorContext.getMap();

    if (!l_gameMap.removeContinent(p_name)) {
      throw new MapEditorException(
          "No continent found with the name '"
              + p_name
              + "'. Please check the name and try again.");
    }
  }

  /**
   * Adds a country to a specified continent.
   *
   * @param p_countryName The name of the country to add.
   * @param p_continentName The name of the continent to which the country belongs.
   * @throws MapEditorException if the continent does not exist or if the country already exists in
   *     another continent.
   */
  public void addCountry(String p_countryName, String p_continentName) throws MapEditorException {
    GameMap l_gameMap = d_mapEditorContext.getMap();
    Continent l_targetContinent = l_gameMap.getContinent(p_continentName);

    if (l_targetContinent == null) {
      throw new MapEditorException(
          "No continent found with the name '"
              + p_continentName
              + "'. Please check the name and try again.");
    }

    for (Continent l_continent : l_gameMap.getContinents()) {
      if (l_continent.getCountries().stream().anyMatch(c -> c.getName().equals(p_countryName))) {
        throw new MapEditorException(
            "The country ["
                + p_countryName
                + "] already exists in the continent <"
                + l_continent.getName()
                + ">. Please verify the country name or remove the duplicate entry.");
      }
    }

    Country l_country = new Country(p_countryName); // Create a new country object
    l_targetContinent.addCountry(l_country); // Add the country to the target continent
  }

  /**
   * Removes a country from the game map.
   *
   * @param p_name The name of the country to be removed.
   * @throws MapEditorException if the country does not exist.
   */
  public void removeCountry(String p_name) throws MapEditorException {
    GameMap l_gameMap = d_mapEditorContext.getMap();

    if (!l_gameMap.removeCountry(p_name)) {
      throw new MapEditorException(
          "No country found with the name '"
              + p_name
              + "'. Please verify the name and ensure the country exists.");
    }
  }

  /**
   * Adds a neighboring relationship between two countries.
   *
   * @param p_countryName The name of the primary country.
   * @param p_neighborName The name of the neighboring country.
   * @throws MapEditorException if one or both countries are not found or the neighbor already
   *     exists.
   */
  public void addNeighbor(String p_countryName, String p_neighborName) throws MapEditorException {
    GameMap l_gameMap = d_mapEditorContext.getMap();
    Country l_country = l_gameMap.getCountry(p_countryName);
    Country l_neighbor = l_gameMap.getCountry(p_neighborName);

    if (l_country == null && l_neighbor == null) {
      throw new MapEditorException(
          "No countries found with the names '"
              + p_countryName
              + "' or '"
              + p_neighborName
              + "'. Please verify the names and try again.");
    }

    if (l_country == null) {
      throw new MapEditorException(
          "No country found with the name '"
              + p_countryName
              + "'. Please verify the name and try again.");
    }

    if (l_neighbor == null) {
      throw new MapEditorException(
          "No country found with the name '"
              + p_neighborName
              + "'. Please verify the name and try again.");
    }

    if (l_country.getNeighbors().contains(l_neighbor)) {
      throw new MapEditorException(
          "The countries ["
              + p_countryName
              + "] and ["
              + p_neighborName
              + "] are already neighbors.");
    }

    l_country.addNeighbor(l_neighbor); // Establish a neighboring relationship between the countries
  }

  /**
   * Removes a neighboring relationship between two countries.
   *
   * @param p_countryName The name of the primary country.
   * @param p_neighborName The name of the neighboring country.
   * @throws MapEditorException if one or both countries are not found or they are not neighbors.
   */
  public void removeNeighbor(String p_countryName, String p_neighborName)
      throws MapEditorException {
    GameMap l_gameMap = d_mapEditorContext.getMap();
    Country l_country = l_gameMap.getCountry(p_countryName);
    Country l_neighbor = l_gameMap.getCountry(p_neighborName);

    if (l_country == null && l_neighbor == null) {
      throw new MapEditorException(
          "No countries found with the names '"
              + p_countryName
              + "' or '"
              + p_neighborName
              + "'. Please verify the names and try again.");
    }

    if (l_country == null) {
      throw new MapEditorException(
          "No country found with the name '"
              + p_countryName
              + "'. Please verify the name and try again.");
    }

    if (l_neighbor == null) {
      throw new MapEditorException(
          "No country found with the name '"
              + p_neighborName
              + "'. Please verify the name and try again.");
    }

    if (!l_country.getNeighbors().contains(l_neighbor)) {
      throw new MapEditorException(
          "The countries [" + p_countryName + "] and [" + p_neighborName + "] are not neighbors.");
    }

    l_country.removeNeighbor(
        l_neighbor); // Remove the neighboring relationship between the countries
  }
}
