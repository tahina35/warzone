package ca.concordia.fantm.warzone.domain;

import java.util.*;

/** Class representing a player */
public class Player {

  /** the name of the player */
  private final String d_name;

  /** Queue to store player orders */
  private final Queue<Order> d_orders;

  /** List to store player countries */
  private final Set<Country> d_countries;

  /** The available number of reinforcements */
  private int d_reinforcements;

  /**
   * Creates a player
   *
   * @param p_name the player name
   */
  public Player(String p_name) {

    super();

    d_name = p_name;
    d_orders = new ArrayDeque<>();
    d_countries = new HashSet<>();
  }

  /**
   * Retrieves the player name
   *
   * @return the name of the player
   */
  public String getName() {
    return this.d_name;
  }

  /**
   * Adds an order to the player's list of orders
   *
   * @param description the name of the order
   */
  public void issueOrder(String description) {
    d_orders.add(new Order());
  }

  /**
   * Retrieves and removes the first order, or null if empty
   *
   * @return the first order, or null if empty
   */
  public Order nextOrder() {
    return d_orders.poll();
  }

  /**
   * Retrieves the player countries
   *
   * @return the players countries as an unmodifiable set
   */
  public Set<Country> getCountries() {

    return Collections.unmodifiableSet(d_countries);
  }

  /**
   * Assign a country to a player
   *
   * @param p_country the country to be assigned
   */
  public void addCountry(Country p_country) {
    if (d_countries.contains(p_country)) {
      return;
    }
    d_countries.add(p_country);
    p_country.setOwner(this);
  }

  /** Clears the player countries collection */
  public void clearCountries() {
    Object[] l_arrCont = d_countries.toArray();
    for (int i = 0; i < l_arrCont.length; i++) {
      Country l_country = (Country) l_arrCont[i];
      l_country.setOwner(null);
    }
    d_countries.clear();
  }

  /**
   * Adds to the player reinforcements
   *
   * @param p_reinforcements number of reinforcements to add
   */
  public void addReinforcements(int p_reinforcements) {
    d_reinforcements += p_reinforcements;
  }

  /**
   * Remove a country to a player set
   *
   * @param p_country the country to be remove
   */
  public void removeCountry(Country p_country) {
    if (!d_countries.contains(p_country)) {
      return;
    }
    d_countries.remove(p_country);
    p_country.setOwner(null);
  }

  /**
   * Retrieves the number of reinforcements of the player
   *
   * @return The number of reinforcements of the player
   */
  public int getReinforcements() {
    return d_reinforcements;
  }

  /**
   * Compares two players for equality
   *
   * @param p_obj Object for equality comparison
   * @return Returns true if they are the same player
   */
  @Override
  public boolean equals(Object p_obj) {
    if (p_obj == null || p_obj.getClass() != this.getClass()) {
      return false;
    }

    Player player = (Player) p_obj;
    return player.getName().equals(this.getName());
  }

  /**
   * Retrieves the string representation of the player
   *
   * @return The string representation of the player
   */
  @Override
  public String toString() {
    return "Player: " + this.getName();
  }
}
