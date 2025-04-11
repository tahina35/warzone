package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import java.io.Serializable;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service responsible for validating the integrity of a {@link GameMap}.
 *
 * <p>This service performs a series of checks to ensure that the game map is valid. Specifically,
 * it verifies that:
 *
 * <ul>
 *   <li>All countries form a connected graph.
 *   <li>The map contains at least a minimum number of countries.
 *   <li>No continent is empty (i.e., every continent contains at least one country).
 * </ul>
 *
 * <p>If any validation rules are violated, an {@link InvalidMapException} is thrown.
 */
public class ValidateMapService implements Serializable {

  /** The minimum required number of countries in a valid game map. */
  private static final int MIN_COUNTRY_COUNT = 2;

  /** Default constructor for {@code ValidateMapService}. */
  public ValidateMapService() {}

  /**
   * Validates the given game map by performing multiple integrity checks.
   *
   * <p>If any validation issues are detected, this method throws an {@link InvalidMapException}
   * containing a detailed error message describing the problem.
   *
   * @param p_gameMap The {@link GameMap} to validate.
   * @throws InvalidMapException If the game map is found to be invalid.
   */
  public void validate(GameMap p_gameMap) throws InvalidMapException {
    if (!isGraphConnected(p_gameMap)) {
      throw new InvalidMapException("Not all countries are reachable in the map.");
    }

    int countryCount = getAllCountries(p_gameMap).size();
    if (countryCount < MIN_COUNTRY_COUNT) {
      throw new InvalidMapException(
          "Map has too few countries. Current number: "
              + countryCount
              + ". Minimum required: "
              + MIN_COUNTRY_COUNT);
    }

    String l_emptyContinents = getEmptyContinents(p_gameMap);
    if (!l_emptyContinents.isEmpty()) {
      throw new InvalidMapException("Map contains empty continents: " + l_emptyContinents);
    }

    String l_disconnectedContinents = getDisconnectedContinents(p_gameMap);
    if (!l_disconnectedContinents.isEmpty()) {
      throw new InvalidMapException(
          "Some continents are not internally connected: " + l_disconnectedContinents);
    }
  }

  /**
   * Checks if each continent forms a connected subgraph.
   *
   * <p>This method performs a breadth-first traversal (BFS) for each continent and ensures that all
   * countries within the continent are reachable from any other country in the same continent.
   *
   * @param p_gameMap The {@link GameMap} to check.
   * @return A comma-separated list of disconnected continents, or an empty string if all continents
   *     are connected.
   */
  private String getDisconnectedContinents(GameMap p_gameMap) {
    return p_gameMap.getContinents().stream()
        .filter(l_continent -> !isContinentConnected(l_continent))
        .map(Continent::getName)
        .collect(Collectors.joining(", "));
  }

  /**
   * Checks whether a continent forms a connected subgraph.
   *
   * <p>Uses a breadth-first traversal (BFS) starting from any country in the continent. If all
   * countries in the continent are visited, it is considered connected.
   *
   * @param p_continent The {@link Continent} to check.
   * @return {@code true} if the continent is connected; {@code false} otherwise.
   */
  private boolean isContinentConnected(Continent p_continent) {
    Set<Country> l_countries = new HashSet<>(p_continent.getCountries());
    if (l_countries.isEmpty()) {
      return true;
    }

    Set<Country> l_visited = new HashSet<>();
    Queue<Country> l_queue = new LinkedList<>();

    Country l_start = l_countries.iterator().next(); // Select an arbitrary country to start BFS
    l_queue.add(l_start); // Add the starting country to the queue

    while (!l_queue.isEmpty()) {
      Country l_current = l_queue.poll(); // Dequeue the next country to visit
      if (!l_visited.contains(l_current)) {
        l_visited.add(l_current); // Mark the country as visited

        l_queue.addAll(
            l_current.getNeighbors().stream()
                .filter(l_countries::contains) // Only add neighbors within the same continent
                .collect(Collectors.toList()));
      }
    }

    return l_visited.size()
        == l_countries.size(); // Continent is connected if all countries are visited
  }

  /**
   * Checks if the game map is connected, i.e., all countries are reachable from one another.
   *
   * <p>This method performs a breadth-first traversal (BFS) starting from an arbitrary country. If
   * all countries are visited during this traversal, the map is considered connected.
   *
   * @param p_gameMap The {@link GameMap} to check.
   * @return {@code true} if the map is connected, {@code false} otherwise.
   */
  private boolean isGraphConnected(GameMap p_gameMap) {
    Set<Country> l_countries = getAllCountries(p_gameMap);
    if (l_countries.isEmpty()) {
      return true;
    }

    Set<Country> l_visited = new HashSet<>();
    Queue<Country> l_queue = new LinkedList<>();

    Country l_start = l_countries.iterator().next(); // Select an arbitrary country to start BFS
    l_queue.add(l_start); // Add the starting country to the queue

    while (!l_queue.isEmpty()) {
      Country l_current = l_queue.poll(); // Dequeue the next country to visit
      if (!l_visited.contains(l_current)) {
        l_visited.add(l_current); // Mark the country as visited

        l_queue.addAll(l_current.getNeighbors()); // Add all neighboring countries to the queue
      }
    }

    return l_visited.size()
        == l_countries.size(); // The map is connected if all countries are visited
  }

  /**
   * Identifies continents that do not contain any countries.
   *
   * <p>Each continent in the game map must have at least one country assigned to it. If a continent
   * has no countries, it is considered empty.
   *
   * @param p_gameMap The {@link GameMap} to check.
   * @return A comma-separated list of empty continents, or an empty string if all contain
   *     countries.
   */
  private String getEmptyContinents(GameMap p_gameMap) {
    return p_gameMap.getContinents().stream()
        .filter(l_continent -> l_continent.getCountries().isEmpty())
        .map(Continent::getName)
        .collect(Collectors.joining(", "));
  }

  /**
   * Retrieves all countries present in the given game map.
   *
   * <p>This method iterates through all continents and collects the countries associated with them.
   *
   * @param p_gameMap The {@link GameMap} from which to extract countries.
   * @return A set containing all countries in the game map.
   */
  private Set<Country> getAllCountries(GameMap p_gameMap) {
    Set<Country> l_allCountries = new HashSet<>();
    for (Continent l_continent : p_gameMap.getContinents()) {
      l_allCountries.addAll(l_continent.getCountries());
    }
    return l_allCountries;
  }
}
