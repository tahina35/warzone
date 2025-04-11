package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.domain.Card;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayException;
import java.io.Serializable;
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
public class RoundService implements Serializable {

  /** The Gameplay service */
  private final GameplayService d_gameplayService;

  /** Set to track all ceasefire relationships. */
  private final Set<Ceasefire> d_ceasefires = new HashSet<>();

  /**
   * Creates an instance of {@link RoundService}
   *
   * @param p_gameplayService the {@link GameplayService}
   */
  public RoundService(GameplayService p_gameplayService) {
    this.d_gameplayService = p_gameplayService;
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
   */
  public boolean existsCeasefire(Player p_player1, Player p_player2) {
    if (p_player1 == null || p_player2 == null) {
      return false;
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

    // Clear ceasefires
    for (Ceasefire l_ceasefire : d_ceasefires) {
      l_results.add(
          String.format(
              "The ceasefire between %s and %s has expired.",
              l_ceasefire.getPlayer1().getName(), l_ceasefire.getPlayer2().getName()));
    }
    d_ceasefires.clear();

    // Remove defeated players
    for (Player l_player :
        d_gameplayService.getPlayers().stream()
            .filter(l_p -> l_p.getCountries().isEmpty())
            .toList()) {
      try {
        d_gameplayService.removePlayer(l_player.getName());
        l_results.add(
            String.format("%s has been defeated and removed from the game.", l_player.getName()));
      } catch (GameplayException e) {
        throw new RuntimeException(e);
      }
    }

    // Award cards
    for (Player l_player : d_gameplayService.getPlayers()) {
      Card card = l_player.grantCardIfConquered();
      if (card != null)
        l_results.add(
            String.format("%s was awarded a %s card.", l_player.getName(), card.getType()));
    }

    return l_results;
  }

  /**
   * Returns whether the game is over. A game is considered over when fewer than 2 players remain.
   *
   * @return true if the game is over, false otherwise
   */
  public boolean isGameOver() {
    return d_gameplayService.getPlayers().size() < 2;
  }

  /**
   * Returns the game winner if exactly one player remains.
   *
   * @return the remaining player if there's exactly one; otherwise null
   */
  public Player getGameWinner() {
    if (d_gameplayService.getPlayers().size() != 1) {
      return null;
    }

    return d_gameplayService.getPlayers().stream().findFirst().orElse(null);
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
