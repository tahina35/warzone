package ca.concordia.fantm.warzone.domain;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/** Class representing a Continent */
public class Continent implements Serializable {
  /** Name of the continent */
  private final String d_name;

  /** Bonus point of owning the continent */
  private final int d_reinforcementBonus;

  /** Set of countries of the continent */
  private final Set<Country> d_countries;

  /**
   * Custom constructor for Continent Class
   *
   * @param p_name continent p_name
   * @param p_value continent army p_value
   */
  public Continent(String p_name, int p_value) {
    d_name = p_name;
    d_reinforcementBonus = p_value;
    d_countries = new LinkedHashSet<>();
  }

  /**
   * Getter for continent name
   *
   * @return continent name
   */
  public String getContinentName() {
    return d_name;
  }

  /**
   * Getter for continent reinforcement bonus value
   *
   * @return continent army reinforcement bonus value
   */
  public int getReinforcementValue() {
    return d_reinforcementBonus;
  }

  /**
   * Getter for the list of countries part of the continent
   *
   * @return set of countries
   */
  public Set<Country> getCountries() {
    return Collections.unmodifiableSet(d_countries);
  }

  /**
   * Adds a country to this continent while maintaining bidirectional consistency.
   *
   * @param p_country The country to be added.
   * @return true if the country was successfully added, false if it was already present.
   */
  public boolean addCountry(Country p_country) {
    if (d_countries.contains(p_country)) {
      return false;
    }

    d_countries.add(p_country);
    p_country.setContinent(this);
    return true;
  }

  /**
   * Removes a country from this continent while maintaining bidirectional consistency.
   *
   * @param p_country The country to be removed.
   * @return true if the country was successfully removed, false if it was not present.
   */
  public boolean removeCountry(Country p_country) {
    if (!d_countries.contains(p_country)) {
      return false;
    }

    d_countries.remove(p_country);
    p_country.setContinent(null); // Clear reference
    return true;
  }

  /**
   * Checks if a given country belongs to this continent.
   *
   * @param p_country The country to check.
   * @return true if the country is part of this continent, false otherwise.
   */
  public boolean containsCountry(Country p_country) {
    return d_countries.contains(p_country);
  }

  /**
   * Returns a shallow representation of the continent
   *
   * @return string
   */
  @Override
  public String toString() {
    StringBuilder l_countryNames = new StringBuilder();

    for (Country l_country : d_countries) {
      l_countryNames.append(l_country.getName()).append(", ");
    }

    if (!d_countries.isEmpty()) {
      l_countryNames.setLength(l_countryNames.length() - 2); // Remove trailing comma and space
    }

    return "Continent{name='"
        + d_name
        + "', reinforcementBonus="
        + d_reinforcementBonus
        + ", countries=["
        + l_countryNames
        + "]}";
  }

  /**
   * Returns the name of the continent
   *
   * @return string
   */
  public String getName() {
    return d_name;
  }

  /**
   * Indicate if some other continent is 'equal to ' this continent
   *
   * @return true if both have the same name, false otherwise
   */
  public boolean equals(Object p_other) {
    if (p_other == this) {
      return true;
    }
    if (p_other == null
        || !(p_other instanceof Continent)
        || getContinentName() == null
        || ((Continent) p_other).getContinentName() == null) {
      return false;
    }
    Continent l_continent = (Continent) p_other;
    return this.getContinentName().equals(l_continent.getContinentName());
  }

  /**
   * Override of hashCode, based on Continent name ie continents with the same name will return the
   * same hashcode
   *
   * @return hash code of the Continent object
   */
  @Override
  public int hashCode() {
    return Objects.hash(d_name);
  }
}
