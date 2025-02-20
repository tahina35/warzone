package ca.concordia.fantm.warzone.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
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
    StringBuilder l_builder = new StringBuilder();
    Set<Pair> l_crossEdge = new HashSet<>();
    List<Continent> l_sortedContinents = new ArrayList<>(d_continents);
    Collections.sort(
        l_sortedContinents, Comparator.comparing(Continent -> Continent.getContinentName()));
    for (Continent l_continent : l_sortedContinents) { // go through all continent
      Set<Pair> l_contEdge = new HashSet<>();
      l_builder.append("<" + l_continent.getContinentName() + ">:\n");
      for (Country l_country :
          l_continent.getCountries()) { // go through all country part of continent
        for (Country l_neighbor :
            l_country.getNeighbors()) { // for all neighbors, create a pair of country
          Pair l_currentEdge = new Pair(l_country, l_neighbor);
          if (!l_country
              .getContinent()
              .equals(
                  l_neighbor.getContinent())) { // if continent is different, add it to set of cross
            // continent edge
            l_crossEdge.add(l_currentEdge);
          } else {
            l_contEdge.add(l_currentEdge); // else add it to set of continental edge
          }
        }
      }
      List<Pair> l_sortedContEdge = new ArrayList<>(l_contEdge);
      Collections.sort(l_sortedContEdge, Comparator.comparing(Pair -> Pair.toString()));
      for (Pair l_pair : l_sortedContEdge) {
        l_builder.append(
            l_pair.toString()); // after sorting lexicographically the edges append it to the string
      }
      l_builder.append("\n");
    }
    if (!l_crossEdge.isEmpty()) { // if cross continent edge not empty append it to the string
      List<Pair> l_sortedCrossEdge = new ArrayList<>(l_crossEdge);
      Collections.sort(l_sortedCrossEdge, Comparator.comparing(Pair -> Pair.toString()));
      l_builder.append("Cross-Continent:\n");
      for (Pair l_pair : l_sortedCrossEdge) {
        l_builder.append(
            "["
                + l_pair.x.getName()
                + "] <"
                + l_pair.x.getContinent().getName()
                + "> -- ["
                + l_pair.y.getName()
                + "] <"
                + l_pair.y.getContinent().getName()
                + ">\n");
      }
    }
    return l_builder.toString();
  }

  /** Private class pair representing a pair of country (x,y) */
  private class Pair {
    private Country x;
    private Country y;

    /**
     * custom constructor, ensure that the country with the 'smaller' name is first
     *
     * @param x country
     * @param y country
     */
    public Pair(Country x, Country y) {
      if (x.getName().compareTo(y.getName()) < 0) {
        this.x = x;
        this.y = y;
      } else {
        this.x = y;
        this.y = x;
      }
    }

    /**
     * Indicate if another pair is equal to this pair
     *
     * @return true if both country are the same
     */
    @Override
    public boolean equals(Object d_other) {
      if (d_other == this) {
        return true;
      }
      if (d_other == null || !(d_other instanceof Pair)) {
        return false;
      }
      Pair l_other = (Pair) d_other;
      return this.x.equals(l_other.x) && this.y.equals(l_other.y);
    }

    /**
     * Override of hashcode
     *
     * @return return hashcode of pair object
     */
    @Override
    public int hashCode() {
      return Objects.hash(x.hashCode() * y.hashCode());
    }

    /**
     * String representation of a pair of country
     *
     * @return String
     */
    public String toString() {
      return "[" + x.getName() + "]" + " -- [" + y.getName() + "]\n";
    }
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
   * Returns an unmodifiable view of the set of continents. This ensures that external code cannot
   * modify the internal set.
   *
   * @return an unmodifiable {@code Set<Continent>} containing all continents.
   * @see Collections#unmodifiableSet(Set)
   */
  public Set<Continent> getContinents() {
    return Collections.unmodifiableSet(d_continents);
  }

  /**
   * Calculates and returns the total number of countries across all continents in the game map.
   *
   * @return the total number of countries in the map; returns 0 if there are no continents.
   */
  public int getCountryCount() {
    return getContinents()
            .stream()
            .mapToInt(Continent::getCountryCount)
            .sum();
  }
}
