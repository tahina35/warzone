package ca.concordia.fantm.warzone.domain;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/** Placeholder class */
public class Player {

  /**
   * Queue to store player orders
   */
  private final Queue<Order> d_orders;

  /**
   * List to store player countries
   */
  private List<String> d_countries;

  /** Creates a player */
  public Player() {

    super();

    d_orders = new LinkedList<>();

    d_countries = new ArrayList<>();
  }

  /**
   * Adds an order to the player's list of orders
   * @param description the name of the order
   */
  public void issueOrder(String description) {
    d_orders.add(new Order());
  }

  /**
   * Retrieves and removes the first order, or null if empty
   * @return the first order, or null if empty
   */
  public Order nextOrder() {
    return d_orders.poll();
  }


}
