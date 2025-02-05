package ca.concordia.fantm.warzone.domain;

import java.util.*;

/** Placeholder class */
public class Player {

  /**
   * the name of the player
   */
  private String d_name;

  /**
   * Queue to store player orders
   */
  private final Queue<Order> d_orders;

  /**
   * List to store player countries
   */
  private List<String> d_countries;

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

}
