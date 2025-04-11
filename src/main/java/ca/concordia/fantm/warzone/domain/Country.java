package ca.concordia.fantm.warzone.domain;

import java.io.Serializable;
import java.util.*;

/** Class representing a Country */
public class Country implements Serializable {
  /** Name of the country */
  private final String d_name;

  /** Set of neighbor countries */
  private final Set<Country> d_neighbors = new LinkedHashSet<>();

  /** An instance of a Continent class */
  private Continent d_continent;

  /** Number of armies */
  private int d_numArmies;

  /** The player */
  private Player d_owner;

  /**
   * Custom constructor for class Country
   *
   * @param p_name, country name
   */
  public Country(String p_name) {
    d_name = p_name;
    this.d_continent = null;
    this.d_numArmies = 0;
    this.d_owner = null;
  }

  /**
   * Getter for country name
   *
   * @return country name
   */
  public String getName() {
    return this.d_name;
  }

  /**
   * Returns unmodifiable set of the country's neighbors
   *
   * @return set of neighbors
   */
  public Set<Country> getNeighbors() {
    return Collections.unmodifiableSet(d_neighbors);
  }

  /**
   * Add a neighbor to the set of neighbors of the calling country and also add the calling country
   * to the neighbor's set of neighbors to establish a bidirectional relationship.
   *
   * @param p_country the country to be added as a neighbor
   * @return false if the calling country's neighbors set already contains the country, true
   *     otherwise
   */
  public boolean addNeighbor(Country p_country) {
    if (this.equals(p_country)) {
      throw new IllegalArgumentException("Country cannot be it's own neighbor.");
    }

    if (!d_neighbors.add(p_country)) {
      return false;
    }

    if (!p_country.getNeighbors().contains(this)) { // Prevent infinite recursion
      p_country.addNeighbor(this);
    }

    return true;
  }

  /**
   * Removes a neighbor from the set of neighbors of the calling country and also removes the
   * calling country from the neighbor's set of neighbors to maintain bidirectional consistency.
   *
   * @param p_country the country to be removed as a neighbor
   * @return false if the calling country's neighbors set does not contain the country, true
   *     otherwise
   */
  public boolean removeNeighbor(Country p_country) {
    if (p_country == null || !d_neighbors.contains(p_country)) {
      return false;
    }

    d_neighbors.remove(p_country);

    if (p_country.getNeighbors().contains(this)) { // Prevent unnecessary calls
      p_country.d_neighbors.remove(this);
    }

    return true;
  }

  /**
   * Sets the continent for this country while maintaining bidirectional consistency. If the country
   * already belongs to another continent, it is removed from the old one first.
   *
   * @param p_continent The new continent to associate this country with. Can be null to remove the
   *     association.
   */
  public void setContinent(Continent p_continent) {
    if (this.d_continent == p_continent) {
      return; // Avoid unnecessary updates
    }

    // Remove from previous continent if necessary
    if (this.d_continent != null) {
      this.d_continent.removeCountry(this);
    }

    this.d_continent = p_continent;

    // Add to new continent if not already present
    if (p_continent != null && !p_continent.containsCountry(this)) {
      p_continent.addCountry(this);
    }
  }

  /**
   * Returns the country's continent
   *
   * @return continent
   */
  public Continent getContinent() {
    return this.d_continent;
  }

  /**
   * Override of equals
   *
   * @param p_other accept only a Country object
   * @return true if both country have the same name
   */
  @Override
  public boolean equals(Object p_other) {
    if (p_other == this) {
      return true;
    }
    if (p_other == null || getClass() != p_other.getClass() || ((Country) p_other).d_name == null) {
      return false;
    }
    Country l_country = (Country) p_other;
    return d_name != null && d_name.equals(l_country.getName());
  }

  /**
   * Override of hashCode, base on Country name ie countries with the same name will return the same
   * hashcode
   *
   * @return hash code of the Country object
   */
  @Override
  public int hashCode() {
    return Objects.hash(d_name);
  }

  /**
   * Override of toString() method
   *
   * @return a string representation of the country
   */
  @Override
  public String toString() {
    StringBuilder l_neighborsNames = new StringBuilder();

    for (Country l_neighbor : d_neighbors) {
      l_neighborsNames.append(l_neighbor.getName()).append(", ");
    }

    if (!l_neighborsNames.isEmpty()) {
      l_neighborsNames.setLength(l_neighborsNames.length() - 2); // Remove trailing comma and space
    }

    return "Country{name='" + d_name + "', neighbors=[" + l_neighborsNames + "]}";
  }

  /**
   * Returns the number of armies in the country
   *
   * @return Number or armies
   */
  public int getNumArmies() {
    return d_numArmies;
  }

  /**
   * Modify the number of armies in the country.
   *
   * @param p_units number of armies to add (can be negative to subtract)
   * @throws IllegalArgumentException if the operation results in negative armies
   */
  public void modifyArmies(int p_units) {
    if (d_numArmies + p_units < 0) {
      throw new IllegalArgumentException("Cannot have negative armies.");
    }
    d_numArmies += p_units;
  }

  /**
   * Sets the number of armies in the country.
   *
   * @param p_units the new total number of armies; must be non-negative
   * @throws IllegalArgumentException if p_armies is negative
   */
  public void setArmies(int p_units) {
    if (p_units < 0) {
      throw new IllegalArgumentException("Cannot have negative armies.");
    }
    d_numArmies = p_units;
  }

  /**
   * Generates a summary string for the country.
   *
   * <p>The summary includes the country's name and the number of armies it contains. For example, a
   * country named "Atlantis" with 3 armies would be summarized as: [Atlantis] (3 armies).
   *
   * @return a string summarizing the country's name and army count
   */
  public String getSummary() {
    return "["
        + this.d_name
        + "]"
        + " ("
        + d_numArmies
        + (d_numArmies == 1 ? " army)" : " armies)");
  }

  /**
   * Retrieves the current owner of the country.
   *
   * @return the {@code Player} who owns this country, or {@code null} if no owner is set
   */
  public Player getOwner() {
    return this.d_owner;
  }

  /**
   * Set the country owner
   *
   * @param p_player new owner
   */
  public void setOwner(Player p_player) {
    if (d_owner == p_player) {
      return;
    }
    if (d_owner != null) {
      d_owner.removeCountry(this);
    }
    d_owner = p_player;
    if (p_player != null && !p_player.getCountries().contains(this)) {
      p_player.addCountry(this);
    }
  }
}
