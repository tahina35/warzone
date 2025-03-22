package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.domain.Player;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Provides services to manage game rounds.
 *
 * <p>This singleton service handles ceasefire relationships between players and processes
 * end-of-round logic by expiring active ceasefires.
 */
public class RoundService {

  /** Singleton instance of {@link RoundService} */
  private static final RoundService INSTANCE = new RoundService();

  /** Set to track all ceasefire relationships. */
  private final Set<Ceasefire> d_ceasefires = new HashSet<>();

  /** Private constructor to prevent instantiation */
  private RoundService() {}

  /**
   * Returns the singleton instance of the RoundService.
   *
   * @return the singleton RoundService instance
   */
  public static RoundService getInstance() {
    return INSTANCE;
  }

  /**
   * Registers a ceasefire between two players.
   *
   * @param p_player1 the first player
   * @param p_player2 the second player
   * @throws IllegalArgumentException if either player is null
   */
  public void registerCeasefire(Player p_player1, Player p_player2) {
    if (p_player1 == null || p_player2 == null) {
      throw new IllegalArgumentException("Players cannot be null.");
    }
    d_ceasefires.add(new Ceasefire(p_player1, p_player2));
  }

  /**
   * Checks if a ceasefire exists between two players.
   *
   * @param p_player1 the first player
   * @param p_player2 the second player
   * @return {@code true} if a ceasefire exists between the players, {@code false} otherwise
   * @throws IllegalArgumentException if either player is null
   */
  public boolean existsCeasefire(Player p_player1, Player p_player2) {
    if (p_player1 == null || p_player2 == null) {
      throw new IllegalArgumentException("Players cannot be null.");
    }
    return d_ceasefires.contains(new Ceasefire(p_player1, p_player2));
  }

  /**
   * Handles the end of the round by expiring all active ceasefires.
   *
   * <p>For each ceasefire, a message is generated indicating its expiration. After processing, all
   * ceasefires are cleared.
   *
   * @return a list of messages detailing the expired ceasefires
   */
  public List<String> handleEndOfRound() {
    List<String> l_results = new ArrayList<>();
    for (Ceasefire l_ceasefire : d_ceasefires) {
      l_results.add(
          String.format(
              "The ceasefire between %s and %s has expired.",
              l_ceasefire.getPlayer1().getName(), l_ceasefire.getPlayer2().getName()));
    }
    d_ceasefires.clear();
    return l_results;
  }

  /** Represents a symmetric ceasefire between two players. */
  private static final class Ceasefire {
    private final Player d_player1;
    private final Player d_player2;

    /**
     * Constructs a Ceasefire between two players.
     *
     * <p>The players are stored in canonical order (lexicographical order of names) to ensure
     * symmetry.
     *
     * @param p_player1 the first player
     * @param p_player2 the second player
     * @throws IllegalArgumentException if either player is null
     */
    public Ceasefire(Player p_player1, Player p_player2) {
      if (p_player1 == null || p_player2 == null) {
        throw new IllegalArgumentException("Players cannot be null.");
      }
      // Use lexicographical ordering of player names to impose a canonical order.
      if (p_player1.getName().compareTo(p_player2.getName()) <= 0) {
        this.d_player1 = p_player1;
        this.d_player2 = p_player2;
      } else {
        this.d_player1 = p_player2;
        this.d_player2 = p_player1;
      }
    }

    /**
     * Returns the first player in the ceasefire.
     *
     * @return the first player
     */
    public Player getPlayer1() {
      return d_player1;
    }

    /**
     * Returns the second player in the ceasefire.
     *
     * @return the second player
     */
    public Player getPlayer2() {
      return d_player2;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) return true;
      if (!(o instanceof Ceasefire that)) return false;
      return Objects.equals(d_player1, that.d_player1) && Objects.equals(d_player2, that.d_player2);
    }

    @Override
    public int hashCode() {
      return Objects.hash(d_player1, d_player2);
    }
  }
}
