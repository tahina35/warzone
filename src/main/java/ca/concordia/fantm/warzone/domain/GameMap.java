package ca.concordia.fantm.warzone.domain;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Class representing the game map. It contains continents which themselves contain countries. */
public class GameMap {

  private final Set<Continent> d_continents = new HashSet<>();

  /** Instantiates a new GameMap */
  public GameMap() {
    super();
  }

  /**
   * Add a continent to the game map
   *
   * @param p_continent Continent to be added
   * @return false if the continent is already present, true otherwise
   */
  public boolean addContinent(Continent p_continent) {
    return d_continents.add(p_continent);
  }

  /**
   * Override of the toString method, reprensenting the map in a string
   *
   * @return string form of the game map
   */
  @Override
  public String toString() {
    StringBuilder continentNames = new StringBuilder();

    for (Continent l_continent : d_continents) {
      continentNames.append(l_continent.getName()).append(", ");
    }

    if (!d_continents.isEmpty()) {
      continentNames.setLength(continentNames.length() - 2); // Remove trailing comma and space
    }

    return "GameMap{continents=[" + continentNames + "]}";
  }

  /**
   * Returns and edge list representation of the map in a way that enables efficient gameplay.
   *
   * @return string edge list representation
   */
  public String getEdgeList() {
    return ""; // TODO
    //    StringBuilder l_build = new StringBuilder();
    //    for (Continent continent : d_continents.values()) {
    //      Set<String> l_uniqueEdge = new HashSet<>();
    //      l_build.append("[" + continent.getContinentName() + "]\n");
    //      for (Country country : continent.getCountries()) {
    //        for (Country neighbor : country.getNeighbors()) {
    //          String edge =
    //                  country.toString().compareTo(neighbor.toString()) < 0
    //                          ? country.toString() + "--" + neighbor.toString()
    //                          : neighbor.toString() + "--" + country.toString();
    //          l_uniqueEdge.add(edge);
    //        }
    //      }
    //      List<String> l_listEdge = new ArrayList<>(l_uniqueEdge);
    //      Collections.sort(l_listEdge);
    //      for (String edge : l_listEdge) {
    //        l_build.append(edge + "\n");
    //      }
    //    }
    //    return l_build.toString();
  }

  /**
   * Return a country in the map, if one exists.
   *
   * @param name name of country
   * @return country
   */
  public Country getCountry(String name) {
    for (Continent l_continent : d_continents) {
      for (Country l_country : l_continent.getCountries()) {
        if (l_country.getName().equals(name)) {
          return l_country;
        }
      }
    }
    return null;
  }

  /**
   * Returns an unmodifiable view of the set of continents.
   * This ensures that external code cannot modify the internal set.
   *
   * @return an unmodifiable {@code Set<Continent>} containing all continents.
   * @see Collections#unmodifiableSet(Set)
   */
  public Set<Continent> getContinents() {
    return Collections.unmodifiableSet(d_continents);
  }
}
