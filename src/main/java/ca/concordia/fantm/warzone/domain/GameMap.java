package ca.concordia.fantm.warzone.domain;

import java.util.*;

/** Class representing the game map. It contains continents which themselves contain countries. */
public class GameMap {

  /**
   * A set containing the continents in the system. Uses a {@link LinkedHashSet} to maintain
   * insertion order.
   */
  private final Set<Continent> d_continents = new LinkedHashSet<>();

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
   * Override of the toString method, representing the map in a string
   *
   * @return string form of the game map
   */
  @Override
  public String toString() {
    StringBuilder l_continentNames = new StringBuilder();

    for (Continent l_continent : d_continents) {
      l_continentNames.append(l_continent.getName()).append(", ");
    }

    if (!d_continents.isEmpty()) {
      l_continentNames.setLength(l_continentNames.length() - 2); // Remove trailing comma and space
    }

    return "GameMap{continents=[" + l_continentNames + "]}";
  }

  /**
   * Removes a continent from the game map. If the continent exists, all countries within it are
   * also removed.
   *
   * @param p_name The name of the continent to be removed.
   * @return {@code true} if the continent was successfully removed, {@code false} if the continent
   *     was not found.
   */
  public boolean removeContinent(String p_name) {
    Iterator<Continent> l_iterator = d_continents.iterator();
    while (l_iterator.hasNext()) {
      Continent l_continent = l_iterator.next();
      if (l_continent.getName().equals(p_name)) {
        // Make a copy of the countries list before iterating
        Set<Country> l_countriesCopy = new HashSet<>(l_continent.getCountries());

        // Remove all countries safely
        for (Country country : l_countriesCopy) {
          removeCountry(country.getName());
        }

        l_iterator.remove(); // Now it's safe to remove the continent itself
        return true;
      }
    }
    return false;
  }

  /**
   * Removes a country from the game map. The country is removed from its continent and also from
   * the neighbors of all other countries.
   *
   * @param p_name The name of the country to be removed.
   * @return {@code true} if the country was successfully removed, {@code false} if the country was
   *     not found.
   */
  public boolean removeCountry(String p_name) {
    for (Continent l_continent : d_continents) {
      Country l_countryToRemove = null;

      // Find the country to remove
      for (Country l_country : l_continent.getCountries()) {
        if (l_country.getName().equals(p_name)) {
          l_countryToRemove = l_country;
          break;
        }
      }

      if (l_countryToRemove != null) {
        // Remove this country from its continent
        l_continent.removeCountry(l_countryToRemove);

        // Remove from neighbors using the new method
        for (Country neighbor :
            new HashSet<>(
                l_countryToRemove.getNeighbors())) { // Copy to avoid concurrent modification
          neighbor.removeNeighbor(l_countryToRemove);
        }

        return true; // Successfully removed
      }
    }
    return false; // Country not found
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
      Set<Country> l_singleCont = new HashSet<>();
      l_builder.append("<" + l_continent.getContinentName() + ">:\n");
      for (Country l_country :
          l_continent.getCountries()) { // go through all country part of continent
        if (l_country.getNeighbors().size() == 0) {
          l_singleCont.add(l_country);
        } else {
          for (Country l_neighbor :
              l_country.getNeighbors()) { // for all neighbors, create a pair of country
            Pair l_currentEdge = new Pair(l_country, l_neighbor);
            if (!l_country
                .getContinent()
                .equals(
                    l_neighbor
                        .getContinent())) { // if continent is different, add it to set of cross
              // continent edge
              l_crossEdge.add(l_currentEdge);
            } else {
              l_contEdge.add(l_currentEdge); // else add it to set of continental edge
            }
          }
        }
      }
      List<Pair> l_sortedContEdge = new ArrayList<>(l_contEdge);
      Collections.sort(l_sortedContEdge, Comparator.comparing(Pair -> Pair.toString()));
      for (Pair l_pair : l_sortedContEdge) {
        l_builder.append(
            l_pair.toString()); // after sorting lexicographically the edges append it to the string
      }
      List<Country> l_sortedSingleCont = new ArrayList<>(l_singleCont);
      Collections.sort(l_sortedSingleCont, Comparator.comparing(Country -> Country.getName()));
      for (Country l_cont : l_sortedSingleCont) {
        l_builder.append("[" + l_cont.getName() + "]" + "\n");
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
                + l_pair.d_x.getName()
                + "] <"
                + l_pair.d_x.getContinent().getName()
                + "> -- ["
                + l_pair.d_y.getName()
                + "] <"
                + l_pair.d_y.getContinent().getName()
                + ">\n");
      }
    }

    if (!l_builder.isEmpty() && l_builder.charAt(l_builder.length() - 1) == '\n') {
      l_builder.setLength(l_builder.length() - 1);
    }

    return l_builder.toString();
  }

  /** class pair representing a pair of country (x,y) */
  public static class Pair {
    private Country d_x;
    private Country d_y;

    /**
     * custom constructor, ensure that the country with the 'smaller' name is first
     *
     * @param p_x country
     * @param p_y country
     */
    public Pair(Country p_x, Country p_y) {
      if (p_x.getName().compareTo(p_y.getName()) < 0) {
        this.d_x = p_x;
        this.d_y = p_y;
      } else {
        this.d_x = p_y;
        this.d_y = p_x;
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
      return this.d_x.equals(l_other.d_x) && this.d_y.equals(l_other.d_y);
    }

    /**
     * Override of hashcode
     *
     * @return return hashcode of pair object
     */
    @Override
    public int hashCode() {
      return Objects.hash(d_x.hashCode() * d_y.hashCode());
    }

    /**
     * String representation of a pair of country
     *
     * @return String
     */
    public String toString() {
      return "[" + d_x.getName() + "]" + " -- [" + d_y.getName() + "]\n";
    }

    /**
     * String representation of a edge of country
     *
     * @return string
     */
    public String getEdge() {
      String l_xOwner = d_x.getOwner() == null ? "None" : d_x.getOwner().getName();
      String l_yOwner = d_y.getOwner() == null ? "None" : d_y.getOwner().getName();
      return "["
          + d_x.getName()
          + "] ("
          + l_xOwner
          + ", "
          + d_x.getNumArmies()
          + ") -- ["
          + d_y.getName()
          + "] ("
          + l_yOwner
          + ", "
          + d_y.getNumArmies()
          + ")\n";
    }

    /**
     * return first country in pair
     *
     * @return first country
     */
    public Country getx() {
      return this.d_x;
    }

    /**
     * return second country in pair
     *
     * @return second country
     */
    public Country gety() {
      return this.d_y;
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
   * Return a continent in the map, if one exists.
   *
   * @param p_name name of the continent
   * @return Continent if found, otherwise null
   */
  public Continent getContinent(String p_name) {
    for (Continent l_continent : d_continents) {
      if (l_continent.getName().equals(p_name)) {
        return l_continent;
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
}
