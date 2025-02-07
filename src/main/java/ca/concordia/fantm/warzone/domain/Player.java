package ca.concordia.fantm.warzone.domain;

import java.util.*;

/** Placeholder class */
public class Player {

  /**
   * the name of the player
   */
  private final String d_name;

  /**
   * Queue to store player orders
   */
  private final Queue<Order> d_orders;

  /**
   * List to store player countries
   */
  private final List<String> d_countries;

  /** Creates a player */
  public Player(String p_name) {

    super();

    d_name = p_name;
    d_orders = new ArrayDeque<>();
    d_countries = new ArrayList<>();
  }

  /**
   * Retrieves the player name
   * 
   * @return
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
   * Compares two players for equality
   * @param p_obj Object for equality comparison
   * @return Returns true if they are the same player
   */
  @Override
  public boolean equals(Object p_obj) {
    if(p_obj == null || p_obj.getClass() != this.getClass())
      return false;

    Player player = (Player)p_obj;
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
