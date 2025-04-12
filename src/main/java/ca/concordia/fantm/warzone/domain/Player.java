package ca.concordia.fantm.warzone.domain;

import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.order.DeployOrder;
import ca.concordia.fantm.warzone.domain.order.Order;
import ca.concordia.fantm.warzone.domain.order.RequiresCard;
import ca.concordia.fantm.warzone.domain.playerbehavior.PlayerBehavior;
import java.io.Serializable;
import java.util.*;

/** Class representing a Player. */
public class Player implements Serializable {

  /** The name of the player. */
  private final String d_name;

  /** Queue to store player orders. */
  private final Queue<Order> d_orders;

  /** Set to store player countries. */
  private Set<Country> d_countries;

  /** The available number of reinforcements */
  private int d_reinforcements;

  /** List to store player cards. */
  private final List<Card> d_cards = new ArrayList<>();

  /** The flag to show if the player has conquered any country on this turn. */
  private boolean d_conqueredThisRound;

  /** A computer player's behavior, null if human player */
  private final PlayerBehavior d_behavior;

  /**
   * Creates a new human player
   *
   * @param p_name the player name
   */
  public Player(String p_name) {
    this(p_name, null);
  }

  /**
   * Creates a new player with the specified behavior
   *
   * @param p_name the player name
   * @param p_behavior the player behavior, null if human player
   */
  public Player(String p_name, PlayerBehavior p_behavior) {
    super();
    d_name = p_name;
    d_orders = new ArrayDeque<>();
    d_countries = new HashSet<>();
    d_reinforcements = 0;
    d_conqueredThisRound = false;
    d_behavior = p_behavior;
    if (Boolean.getBoolean("demo")) {
      d_cards.add(new Card(CardType.DIPLOMACY));
      d_cards.add(new Card(CardType.BLOCKADE));
      d_cards.add(new Card(CardType.BOMB));
      d_cards.add(new Card(CardType.AIRLIFT));
    }
  }

  /**
   * Retrieves the player name.
   *
   * @return the name of the player
   */
  public String getName() {
    return this.d_name;
  }

  /**
   * Adds an order to the player's list of orders.
   *
   * @param p_order the order to be added
   */
  public void issueOrder(Order p_order) {
    d_orders.add(p_order);
  }

  /**
   * Retrieves and removes the first order from the player's order queue.
   *
   * @return the first order, or {@code null} if the queue is empty
   */
  public Order nextOrder() {
    return d_orders.poll();
  }

  /**
   * Retrieves all orders issued by the player.
   *
   * @return a list of orders
   */
  public List<Order> getOrders() {
    return d_orders.stream().toList();
  }

  /**
   * Retrieves the countries assigned to the player.
   *
   * @return an unmodifiable set of the player's countries
   */
  public Set<Country> getCountries() {
    return Collections.unmodifiableSet(d_countries);
  }

  /**
   * Assigns a country to the player.
   *
   * @param p_country the country to be assigned
   * @return {@code true} if the country was successfully added; {@code false} if the player already
   *     has the country
   */
  public boolean addCountry(Country p_country) {
    if (d_countries.contains(p_country)) {
      return false;
    }
    d_countries.add(p_country);
    p_country.setOwner(this);
    return true;
  }

  /** Clears all countries assigned to the player. */
  public void clearCountries() {
    for (Country l_country : new ArrayList<>(d_countries)) {
      l_country.setOwner(null);
    }
    d_countries.clear();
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
   * Calculates and returns the number of available reinforcements.
   *
   * <p>This method iterates through all orders and sums up the number of reinforcements deployed
   * via {@link DeployOrder} instances. The available reinforcements are computed by subtracting the
   * deployed reinforcements from the total reinforcements.
   *
   * @return the number of available reinforcements
   */
  public int getAvailableReinforcements() {
    int l_numDeployedReinforcements = 0;
    for (Order l_order : d_orders) {
      if (l_order instanceof DeployOrder l_deployOrder) {
        l_numDeployedReinforcements += l_deployOrder.getNumReinforcements();
      }
    }
    return this.d_reinforcements - l_numDeployedReinforcements;
  }

  /**
   * Adds the specified number of reinforcements to the player.
   *
   * <p>Validates that the number of reinforcements to add is not negative before adding it.
   *
   * @param p_numReinforcements the number of reinforcements to add
   * @throws IllegalArgumentException if {@code pNumReinforcements} is negative
   */
  public void addReinforcements(int p_numReinforcements) {
    if (p_numReinforcements < 0) {
      throw new IllegalArgumentException("The number of reinforcements to add cannot be negative.");
    }
    this.d_reinforcements += p_numReinforcements;
  }

  /**
   * Removes the specified number of reinforcements from the player.
   *
   * <p>Validates that the number of reinforcements to remove is not negative and does not exceed
   * the current number of reinforcements before removing it.
   *
   * @param p_numReinforcements the number of reinforcements to remove
   * @throws IllegalArgumentException if {@code pNumReinforcements} is negative or if removing it
   *     would result in a negative reinforcement count
   */
  public void removeReinforcements(int p_numReinforcements) {
    if (p_numReinforcements < 0) {
      throw new IllegalArgumentException(
          "The number of reinforcements to remove cannot be negative.");
    }
    if (p_numReinforcements > this.d_reinforcements) {
      throw new IllegalArgumentException("Cannot remove more reinforcements than available.");
    }
    this.d_reinforcements -= p_numReinforcements;
  }

  /**
   * Compares this player with the specified object for equality.
   *
   * @param p_obj the object to compare with
   * @return {@code true} if the specified object is a {@code Player} with the same name; {@code
   *     false} otherwise
   */
  @Override
  public boolean equals(Object p_obj) {
    if (p_obj == null || p_obj.getClass() != this.getClass()) {
      return false;
    }
    Player l_player = (Player) p_obj;
    return l_player.getName().equals(this.getName());
  }

  /**
   * Retrieves the player cards.
   *
   * @return an unmodifiable set of the player's cards
   */
  public List<Card> getCards() {
    return Collections.unmodifiableList(d_cards);
  }

  /**
   * Awards a random card to the player if they have conquered this round. After awarding the card,
   * the conquered status is reset.
   *
   * @return A randomly awarded {@code Card}, or {@code null} if no territory was conquered this
   *     round.
   */
  public Card grantCardIfConquered() {

    if (!d_conqueredThisRound) return null;

    Card l_randomCard = Card.random();
    d_cards.add(l_randomCard);
    d_conqueredThisRound = false;

    return l_randomCard;
  }

  /**
   * Marks the player as a conqueror for this round, allowing them to receive a card if eligible.
   */
  public void setAsRoundConqueror() {
    d_conqueredThisRound = true;
  }

  /**
   * Checks if the player has conquered at least one territory during this round.
   *
   * @return {@code true} if the player has conquered this round, {@code false} otherwise.
   */
  public boolean isRoundConqueror() {
    return d_conqueredThisRound;
  }

  /**
   * Returns a string representation of the player.
   *
   * @return a string representation of the player
   */
  @Override
  public String toString() {
    return "Player: " + this.getName();
  }

  /**
   * Checks if there is an available card of the specified type.
   *
   * @param p_cardType the card type to check
   * @return {@code true} if at least one card is available after subtracting reserved cards, {@code
   *     false} otherwise
   */
  public boolean hasAvailableCard(CardType p_cardType) {
    long d_availableCards =
        d_cards.stream().filter(l_card -> l_card.getType() == p_cardType).count();

    long d_reservedCards =
        d_orders.stream()
            .filter(
                l_order ->
                    l_order instanceof RequiresCard l_requiresCard
                        && l_requiresCard.getRequiredCardType() == p_cardType)
            .count();

    return d_availableCards > d_reservedCards;
  }

  /**
   * Removes one card of the specified type from the available cards.
   *
   * @param p_cardType the type of card to remove
   */
  public void removeCard(CardType p_cardType) {
    for (Iterator<Card> l_iterator = d_cards.iterator(); l_iterator.hasNext(); ) {
      Card l_card = l_iterator.next();
      if (l_card.getType() == p_cardType) {
        l_iterator.remove();
        return;
      }
    }
  }

  /**
   * Issues an order based on the player's behavior.
   *
   * <p>Throws an IllegalStateException if the player is human, as human players cannot issue orders
   * automatically.
   *
   * @return a list of results
   * @throws IllegalStateException if the player is human (d_behavior is null)
   */
  public List<String> performIssueOrder() {
    if (d_behavior == null) {
      throw new IllegalStateException("Human players cannot issue orders automatically.");
    }
    return d_behavior.issueOrder(this);
  }

  /**
   * Resets the current set of countries with a new set.
   *
   * @param countries the new set of countries to be assigned
   */
  public void resetCountries(Set<Country> countries) {
    d_countries = new HashSet<>();
    d_countries.addAll(countries);
  }

  /**
   * Checks whether the player is human.
   *
   * @return true if the player is human (d_behavior is null), false otherwise
   */
  public boolean isHuman() {
    return d_behavior == null;
  }

  /**
   * Override of hashCode, base on Player name ie players with the same name will return the same
   * hashcode
   *
   * @return hash code of the Player object
   */
  @Override
  public int hashCode() {
    return Objects.hash(d_name);
  }
}
