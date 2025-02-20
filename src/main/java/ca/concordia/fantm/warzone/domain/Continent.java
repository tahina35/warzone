package ca.concordia.fantm.warzone.domain;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Class representing Continent */
public class Continent {
  private final String d_name;
  private final int d_bonusReinforcements;
  private final Set<Country> d_countries;

  /**
   * Custom constructor for Contient Class
   *
   * @param p_name continent p_name
   * @param p_value continent army p_value
   */
  public Continent(String p_name, int p_value) {
    d_name = p_name;
    d_bonusReinforcements = p_value;
    d_countries = new HashSet<>();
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
   * Getter for continent army value
   *
   * @return continent army value
   */
  public int getValue() {
    return d_bonusReinforcements;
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
   * @param country The country to be added.
   * @return true if the country was successfully added, false if it was already present.
   */
  public boolean addCountry(Country country) {
    if (d_countries.contains(country)) {
      return false;
    }

    d_countries.add(country);
    country.setContinent(this);
    return true;
  }

  /**
   * Removes a country from this continent while maintaining bidirectional consistency.
   *
   * @param country The country to be removed.
   * @return true if the country was successfully removed, false if it was not present.
   */
  public boolean removeCountry(Country country) {
    if (!d_countries.contains(country)) {
      return false;
    }

    d_countries.remove(country);
    country.setContinent(null); // Clear reference
    return true;
  }

  /**
   * Checks if a given country belongs to this continent.
   *
   * @param country The country to check.
   * @return true if the country is part of this continent, false otherwise.
   */
  public boolean containsCountry(Country country) {
    return d_countries.contains(country);
  }

  /**
   * Returns a shallow representation of the continent
   *
   * @return string
   */
  @Override
  public String toString() {
    StringBuilder countryNames = new StringBuilder();

    for (Country country : d_countries) {
      countryNames.append(country.getName()).append(", ");
    }

    if (!d_countries.isEmpty()) {
      countryNames.setLength(countryNames.length() - 2); // Remove trailing comma and space
    }

    return "Continent{name='"
        + d_name
        + "', bonusReinforcements="
        + d_bonusReinforcements
        + ", countries=["
        + countryNames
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
    if (p_other == null || !(p_other instanceof Continent)) {
      return false;
    }
    Continent l_continent = (Continent) p_other;
    return this.getContinentName().equals(l_continent.getContinentName());
  }

  /**
   * returns the number of countries in a continent
   *
   * @return the number of countries in a continent
   */
  public int getCountryCount() {
    return d_countries.size();
  }
}
