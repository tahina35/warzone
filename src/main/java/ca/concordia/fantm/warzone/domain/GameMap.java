package ca.concordia.fantm.warzone.domain;

import java.io.Serializable;
import java.util.*;

/** Class representing the game map. It contains continents which themselves contain countries. */
public class GameMap implements Serializable {

  /**
   * A set containing the continents in the system. Uses a {@link LinkedHashSet} to maintain
   * insertion order.
   */
  private final Set<Continent> d_continents = new LinkedHashSet<>();

  /** The map name */
  private String d_name;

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
        for (Country l_country : l_countriesCopy) {
          removeCountry(l_country.getName());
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
        for (Country l_neighbor :
            new HashSet<>(
                l_countryToRemove.getNeighbors())) { // Copy to avoid concurrent modification
          l_neighbor.removeNeighbor(l_countryToRemove);
        }

        return true; // Successfully removed
      }
    }
    return false; // Country not found
  }

  /**
   * Return a country in the map, if one exists.
   *
   * @param p_name name of country
   * @return country
   */
  public Country getCountry(String p_name) {
    for (Continent l_continent : d_continents) {
      for (Country l_country : l_continent.getCountries()) {
        if (l_country.getName().equals(p_name)) {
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

  /**
   * Sets the name of the map.
   *
   * @param p_name the name to set for the map
   */
  public void setName(String p_name) {
    this.d_name = p_name;
  }

  /**
   * Returns the name of the map.
   *
   * @return the map name
   */
  public String getName() {
    return this.d_name;
  }
}
